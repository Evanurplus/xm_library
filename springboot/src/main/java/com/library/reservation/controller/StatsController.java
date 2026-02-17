package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.Reservation;
import com.library.reservation.mapper.ReservationMapper;
import com.library.reservation.mapper.SeatResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatResourceMapper seatResourceMapper;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        
        // Today's reservations
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        QueryWrapper<Reservation> todayQuery = new QueryWrapper<>();
        todayQuery.ge("START_TIME", startOfDay);
        Long todayCount = reservationMapper.selectCount(todayQuery);
        
        // Violations today
        QueryWrapper<Reservation> violationQuery = new QueryWrapper<>();
        violationQuery.ge("START_TIME", startOfDay).eq("STATUS", "VIOLATION");
        Long violationCount = reservationMapper.selectCount(violationQuery);

        // Calculate Occupancy
        // Total seats
        Long totalSeats = seatResourceMapper.selectCount(null);

        // Currently occupied (Active reservations at this moment)
        QueryWrapper<Reservation> activeQuery = new QueryWrapper<>();
        activeQuery.in("STATUS", "PENDING", "CHECKED_IN")
                   .le("START_TIME", now)
                   .ge("END_TIME", now);
        Long currentOccupied = reservationMapper.selectCount(activeQuery);

        long availableSeats = totalSeats - currentOccupied;
        // Format as percentage string or number depending on frontend expectation. 
        // Frontend Dashboard.vue displays it directly: {{ stats.occupancyRate }}
        // And "入座率 78%" is hardcoded in the label, but the value is displayed below.
        // Let's return a formatted string like "12%" or just the number.
        // Looking at Dashboard.vue: <h3 ...>{{ stats.occupancyRate }}</h3>
        // If I return "12%", it will show "12%".
        
        double occupancyRate = totalSeats > 0 ? ((double) currentOccupied / totalSeats) * 100 : 0;
        String occupancyRateStr = String.format("%.0f%%", occupancyRate);

        stats.put("todayReservations", todayCount);
        stats.put("todayViolations", violationCount);
        stats.put("occupancyRate", occupancyRateStr); 
        stats.put("availableSeats", availableSeats);
        
        return stats;
    }
}
