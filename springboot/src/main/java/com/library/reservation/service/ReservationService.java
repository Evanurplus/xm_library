package com.library.reservation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.Reservation;
import com.library.reservation.entity.SeatResource;
import com.library.reservation.entity.SysUser;
import com.library.reservation.mapper.ReservationMapper;
import com.library.reservation.mapper.SeatResourceMapper;
import com.library.reservation.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatResourceMapper seatResourceMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private CreditService creditService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final List<String> ACTIVE_STATUSES = List.of("PENDING", "PENDING_REVIEW", "CHECKED_IN");

    @Transactional
    public Reservation reserve(Long userId, Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        // 1. Check user exists and credit
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        if (user.getCreditScore() < 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "信用分不足(<60)，无法预约");
        }

        // 2. Check Seat Availability
        SeatResource seat = seatResourceMapper.selectById(seatId);
        if (seat == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "座位不存在");
        }
        if (seat.getStatus() != null && seat.getStatus() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "座位维修中，无法预约");
        }
        // status 2 means reserved/occupied
        if (seat.getStatus() != null && seat.getStatus() == 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "座位已被占用");
        }

        // 3. Check Time Conflicts (Simple overlap check)
        // Existing reservation for same seat overlapping with requested time
        QueryWrapper<Reservation> query = new QueryWrapper<>();
        query.eq("SEAT_ID", seatId)
             .in("STATUS", "PENDING", "CHECKED_IN", "PENDING_REVIEW")
             .and(wrapper -> wrapper
                 .lt("START_TIME", endTime)
                 .gt("END_TIME", startTime)
             );
        
        // Redis Lock for Concurrency
        String lockKey = "seat_lock:" + seatId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED", 10, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new RuntimeException("Seat is being reserved by others. Please try again.");
        }

        try {
            if (reservationMapper.selectCount(query) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "该时间段已被预约");
            }

            // 4. Create Reservation
            Reservation reservation = new Reservation();
            reservation.setUserId(userId);
            reservation.setSeatId(seatId);
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            reservation.setStatus("PENDING_REVIEW"); // Default status waiting for admin
            reservation.setCreateTime(LocalDateTime.now());
            
            reservationMapper.insert(reservation);
            // Mark seat as reserved/occupied immediately
            markSeatReserved(seatId);
            return reservation;
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Transactional
    public void approveReservation(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("Reservation not found");
        }
        
        if (!"PENDING_REVIEW".equals(reservation.getStatus())) {
            throw new RuntimeException("Reservation is not in pending review state");
        }
        
        // APPROVED means user can see it as active and start using it
        // Changing to PENDING so it enters the flow for Check-In
        reservation.setStatus("PENDING");
        reservationMapper.updateById(reservation);
    }

    @Transactional
    public void checkIn(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "预约不存在");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "当前状态不允许签到");
        }

        // Check time window (e.g., 15 mins before start to 15 mins after start)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime earliest = reservation.getStartTime().minusMinutes(15);
        // 给出较宽的容错窗口，防止时区/时间偏差导致无法签到
        LocalDateTime latest = reservation.getEndTime().plusHours(6);
        if (now.isBefore(earliest)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "未到签到时间，请稍后再试");
        }
        if (now.isAfter(latest)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "当前不在可签到时间窗口（开始前15分钟至结束后6小时），请联系管理员处理");
        }

        reservation.setStatus("CHECKED_IN");
        reservationMapper.updateById(reservation);
        markSeatReserved(reservation.getSeatId());
        
        // Award credit for successful check-in
        creditService.recoverScore(reservation.getUserId(), 1, "Check-in for reservation " + reservationId);
    }

    @Transactional
    public void cancel(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Reservation not found");
        }

        String status = reservation.getStatus() == null ? "" : reservation.getStatus().toUpperCase();
        // Allow cancel while pending review or pending check-in
        if ("PENDING".equals(status) || "PENDING_REVIEW".equals(status)) {
            reservation.setStatus("CANCELLED");
            reservationMapper.updateById(reservation);
            refreshSeatAvailability(reservation.getSeatId());
        } else {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "当前状态不允许取消");
        }
    }

    public void deleteRecord(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Reservation not found");
        }
        String status = reservation.getStatus() == null ? "" : reservation.getStatus().toUpperCase();
        // Allow deletion for finished states or cancelled/violation
        if ("CANCELLED".equals(status) || "VIOLATION".equals(status) || "COMPLETED".equals(status)) {
            reservationMapper.deleteById(reservationId);
            refreshSeatAvailability(reservation.getSeatId());
        } else {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "当前状态不允许删除");
        }
    }
    
    // Scheduled task logic can be called from here or a separate task class
    @Transactional
    public void handleViolations() {
        // Find PENDING reservations that started more than 30 mins ago
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);
        QueryWrapper<Reservation> query = new QueryWrapper<>();
        query.eq("STATUS", "PENDING")
             .lt("START_TIME", threshold);
        
        List<Reservation> violations = reservationMapper.selectList(query);
        for (Reservation r : violations) {
            r.setStatus("VIOLATION");
            reservationMapper.updateById(r);
            creditService.deductScore(r.getUserId(), 10, "No show for reservation " + r.getId());
            refreshSeatAvailability(r.getSeatId());
        }
    }

    /**
     * Mark seat as reserved (status=2) so subsequent fetches consider it occupied even before start.
     */
    private void markSeatReserved(Long seatId) {
        SeatResource seat = seatResourceMapper.selectById(seatId);
        if (seat != null) {
            seat.setStatus(2); // 2 = reserved/occupied
            seatResourceMapper.updateById(seat);
        }
    }

    /**
     * Reset seat availability if no active reservations remain; otherwise keep it reserved.
     */
    private void refreshSeatAvailability(Long seatId) {
        QueryWrapper<Reservation> q = new QueryWrapper<>();
        q.eq("SEAT_ID", seatId).in("STATUS", ACTIVE_STATUSES);
        long activeCount = reservationMapper.selectCount(q);

        SeatResource seat = seatResourceMapper.selectById(seatId);
        if (seat != null) {
            if (activeCount > 0) {
                seat.setStatus(2);
            } else {
                seat.setStatus(1);
            }
            seatResourceMapper.updateById(seat);
        }
    }
}
