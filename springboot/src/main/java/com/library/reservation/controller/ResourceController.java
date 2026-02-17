package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.Reservation;
import com.library.reservation.entity.RoomArea;
import com.library.reservation.entity.SeatResource;
import com.library.reservation.mapper.ReservationMapper;
import com.library.reservation.mapper.RoomAreaMapper;
import com.library.reservation.mapper.SeatResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins = "*")
public class ResourceController {

    @Autowired
    private RoomAreaMapper roomAreaMapper;

    @Autowired
    private SeatResourceMapper seatResourceMapper;


    @Autowired
    private ReservationMapper reservationMapper;

    @PutMapping("/seats/{id}/status")
    public void updateSeatStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String statusStr = body.get("status");
        if (statusStr != null) {
            SeatResource seat = seatResourceMapper.selectById(id);
            if (seat != null) {
                // Map frontend status string to backend integer status
                // Frontend: AVAILABLE, MAINTENANCE, VIOLATION
                // Backend: 1=Normal(AVAILABLE), 0=Broken/Violation?
                // Let's standardize: 1=AVAILABLE, 0=MAINTENANCE/BROKEN, 2=VIOLATION?
                // init_dm.sql: 1=Normal, 0=Broken.
                
                int status = 1;
                if ("MAINTENANCE".equals(statusStr) || "VIOLATION".equals(statusStr)) {
                    status = 0;
                }
                
                seat.setStatus(status);
                seatResourceMapper.updateById(seat);
            }
        }
    }

    @GetMapping("/zones")
    public List<Map<String, Object>> getZones(@RequestParam(value = "userId", required = false) Long userId) {
        List<RoomArea> areas = roomAreaMapper.selectList(null);
        LocalDateTime now = LocalDateTime.now();

        return areas.stream().map(area -> {
            QueryWrapper<SeatResource> seatQuery = new QueryWrapper<>();
            seatQuery.eq("AREA_ID", area.getId());
            List<SeatResource> seats = seatResourceMapper.selectList(seatQuery);
            
            List<Map<String, Object>> seatDtos = seats.stream().map(seat -> {
                Map<String, Object> dto = new HashMap<>();
                String type = seat.getType() == null ? "seat" : seat.getType();

                dto.put("id", seat.getId());
                dto.put("label", seat.getSeatNo());
                dto.put("name", seat.getSeatNo());
                dto.put("x", seat.getXCoord());
                dto.put("y", seat.getYCoord());
                dto.put("type", type);
                dto.put("hasPower", false); // Default

                if ("room".equalsIgnoreCase(type)) {
                    dto.put("capacity", seat.getCapacity() == null ? 6 : seat.getCapacity());
                    if (seat.getFacilities() != null && !seat.getFacilities().isEmpty()) {
                        List<String> facilities = Arrays.stream(seat.getFacilities().split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .collect(Collectors.toList());
                        dto.put("facilities", facilities);
                    } else {
                        dto.put("facilities", Arrays.asList("显示屏", "白板", "Wi-Fi"));
                    }
                    dto.put("image", seat.getImage() != null && !seat.getImage().isEmpty()
                            ? seat.getImage()
                            : "https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&q=80&w=1200");
                    dto.put("nextAvailable", seat.getNextAvailable() != null && !seat.getNextAvailable().isEmpty()
                            ? seat.getNextAvailable()
                            : "立即");
                }
                
                // Determine status
                Integer rawStatus = seat.getStatus();
                if (rawStatus != null && rawStatus == 0) {
                    dto.put("status", "MAINTENANCE");
                } else {
                    // Check reservations overlapping now
                    QueryWrapper<Reservation> resQuery = new QueryWrapper<>();
                    // Treat seats as occupied if there is any pending/approved reservation that ends in the future
                    resQuery.eq("SEAT_ID", seat.getId())
                            .in("STATUS", "PENDING", "PENDING_REVIEW", "CHECKED_IN")
                            .ge("END_TIME", now);

                    boolean hasActive = reservationMapper.selectCount(resQuery) > 0;

                    boolean isMine = false;
                    if (userId != null) {
                        QueryWrapper<Reservation> mineQuery = new QueryWrapper<>();
                        mineQuery.eq("SEAT_ID", seat.getId())
                                .eq("USER_ID", userId)
                                .in("STATUS", "PENDING", "PENDING_REVIEW", "CHECKED_IN")
                                .ge("END_TIME", now);
                        isMine = reservationMapper.selectCount(mineQuery) > 0;
                    }

                    if (isMine) {
                        dto.put("status", "RESERVED"); // Your reservation
                    } else if (hasActive || (rawStatus != null && rawStatus == 2)) {
                        dto.put("status", "OCCUPIED");
                    } else {
                        dto.put("status", "AVAILABLE");
                    }
                }
                return dto;
            }).collect(Collectors.toList());

            return Map.of(
                "id", area.getId(),
                "name", area.getName(),
                "floor", area.getFloor(),
                "seats", seatDtos
            );
        }).collect(Collectors.toList());
    }
}
