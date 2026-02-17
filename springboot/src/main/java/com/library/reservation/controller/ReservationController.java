package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.Reservation;
import com.library.reservation.entity.RoomArea;
import com.library.reservation.entity.SeatResource;
import com.library.reservation.entity.SysUser;
import com.library.reservation.mapper.ReservationMapper;
import com.library.reservation.mapper.RoomAreaMapper;
import com.library.reservation.mapper.SeatResourceMapper;
import com.library.reservation.mapper.SysUserMapper;
import com.library.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatResourceMapper seatResourceMapper;

    @Autowired
    private RoomAreaMapper roomAreaMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping
    public Reservation createReservation(@RequestBody Map<String, Object> payload) {
        try {
            if (payload.get("userId") == null || payload.get("seatId") == null
                    || payload.get("startTime") == null || payload.get("endTime") == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少必要参数");
            }

            Long userId = Long.valueOf(payload.get("userId").toString());
            Long seatId = Long.valueOf(payload.get("seatId").toString());
            // Handle ISO string "2023-10-27T10:00:00.000Z" or similar
            String startStr = payload.get("startTime").toString();
            if (startStr.endsWith("Z")) startStr = startStr.substring(0, startStr.length() - 1);
            
            String endStr = payload.get("endTime").toString();
            if (endStr.endsWith("Z")) endStr = endStr.substring(0, endStr.length() - 1);
            
            LocalDateTime startTime = LocalDateTime.parse(startStr);
            LocalDateTime endTime = LocalDateTime.parse(endStr);

            return reservationService.reserve(userId, seatId, startTime, endTime);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            String msg = ex.getMessage();
            if (msg == null || msg.isBlank()) {
                msg = ex.getClass().getSimpleName();
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msg, ex);
        }
    }

    @GetMapping("/my")
    public List<Map<String, Object>> getMyReservations(@RequestParam Long userId) {
        QueryWrapper<Reservation> query = new QueryWrapper<>();
        query.eq("USER_ID", userId).orderByDesc("CREATE_TIME");
        List<Reservation> list = reservationMapper.selectList(query);

        return list.stream().map(res -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", res.getId());
            map.put("startTime", res.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            map.put("endTime", res.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            map.put("date", res.getStartTime().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")));
            
            // Map status to frontend expected values
            String status = res.getStatus();
            if ("PENDING".equals(status)) map.put("status", "active");
            else if ("CHECKED_IN".equals(status)) {
                map.put("status", "active");
                map.put("isCheckedIn", true);
            }
            else if ("COMPLETED".equals(status)) map.put("status", "completed");
            else if ("CANCELLED".equals(status)) map.put("status", "cancelled");
            else if ("VIOLATION".equals(status)) map.put("status", "violation");
            else map.put("status", status.toLowerCase());

            // Get Seat Info
            SeatResource seat = seatResourceMapper.selectById(res.getSeatId());
            if (seat != null) {
                map.put("seatLabel", seat.getSeatNo());
                map.put("type", "seat"); 
                RoomArea area = roomAreaMapper.selectById(seat.getAreaId());
                if (area != null) {
                    map.put("zoneName", area.getName());
                }
            }
            return map;
        }).collect(Collectors.toList());
    }

    @PostMapping("/{id}/checkin")
    public void checkIn(@PathVariable Long id) {
        reservationService.checkIn(id);
    }

    @PostMapping("/{id}/approve")
    public void approveReservation(@PathVariable Long id) {
        reservationService.approveReservation(id);
    }

    @GetMapping("/pending")
    public List<Map<String, Object>> getPendingReservations() {
        QueryWrapper<Reservation> query = new QueryWrapper<>();
        query.eq("STATUS", "PENDING_REVIEW").orderByAsc("CREATE_TIME");
        List<Reservation> list = reservationMapper.selectList(query);

        return list.stream().map(res -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", res.getId());
            map.put("startTime", res.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            map.put("endTime", res.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            map.put("date", res.getStartTime().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")));
            map.put("status", res.getStatus());
            map.put("studentId", "Unknown");
            map.put("userRealName", "Unknown");

            // Attach user info
            SysUser user = sysUserMapper.selectById(res.getUserId());
            if (user != null) {
                map.put("studentId", user.getStudentId() == null ? user.getUsername() : user.getStudentId());
                map.put("userRealName", user.getRealName() == null ? user.getUsername() : user.getRealName());
            }

            // User Info
            // Start reading user info
            // In a real app we might join or cache this
            // We need to inject UserMapper here or just ignore for now if strict architecture
            // But let's assume we can get it via a service or just minimal info.
            // For now, let's keep it simple.
            
            // Get Seat Info
            SeatResource seat = seatResourceMapper.selectById(res.getSeatId());
            if (seat != null) {
                map.put("seatLabel", seat.getSeatNo());
                RoomArea area = roomAreaMapper.selectById(seat.getAreaId());
                if (area != null) {
                    map.put("zoneName", area.getName());
                }
            }
            return map;
        }).collect(Collectors.toList());
    }
    
    @PostMapping("/{id}/cancel")
    public void cancel(@PathVariable Long id) {
        reservationService.cancel(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        reservationService.deleteRecord(id);
    }
}
