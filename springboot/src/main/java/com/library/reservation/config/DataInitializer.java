
package com.library.reservation.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.RoomArea;
import com.library.reservation.entity.SeatResource;
import com.library.reservation.mapper.RoomAreaMapper;
import com.library.reservation.mapper.SeatResourceMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    // Helper method to find area ID by name pattern
    private Long findAreaIdByName(RoomAreaMapper areaMapper, String namePattern) {
        QueryWrapper<RoomArea> query = new QueryWrapper<>();
        query.like("NAME", namePattern);
        RoomArea area = areaMapper.selectOne(query);
        return area != null ? area.getId() : null;
    }


    @Bean
    public CommandLineRunner initData(SeatResourceMapper seatMapper, RoomAreaMapper areaMapper) {
        return args -> {
            // 0. Ensure Room Areas exist (Self-Correction)
            String[] requiredAreas = {
                "社会科学阅览室 (1F)", "1", "OPEN_SEAT",
                "文学艺术阅览室 (2F)", "2", "OPEN_SEAT",
                "静修自习区 (2F)", "2", "OPEN_SEAT",
                "自然科学阅览室 (3F)", "3", "OPEN_SEAT",
                "海森堡研讨间 (301)", "3", "SEMINAR_ROOM",
                "图灵研讨间 (302)", "3", "SEMINAR_ROOM",
                "居里研讨间 (303)", "3", "SEMINAR_ROOM",
                "香农研讨间 (304)", "3", "SEMINAR_ROOM"
            };

            for (int i = 0; i < requiredAreas.length; i += 3) {
                String name = requiredAreas[i];
                int floor = Integer.parseInt(requiredAreas[i+1]);
                String type = requiredAreas[i+2];
                
                if (findAreaIdByName(areaMapper, name) == null) {
                    System.out.println("Restoring missing area: " + name);
                    RoomArea area = new RoomArea();
                    area.setName(name);
                    area.setFloor(floor);
                    area.setType(type);
                    area.setStatus(1);
                    areaMapper.insert(area);
                }
            }

            // 1. Check and fill Literature & Art Reading Room (2F)
            Long area2Id = findAreaIdByName(areaMapper, "文学艺术");
            if (area2Id != null && seatMapper.selectCount(new QueryWrapper<SeatResource>().eq("AREA_ID", area2Id)) == 0) {
                System.out.println("Initializing seats for Area: " + area2Id);
                for (int i = 0; i < 20; i++) {
                    SeatResource seat = new SeatResource();
                    seat.setAreaId(area2Id);
                    seat.setSeatNo("C" + (i + 1));
                    seat.setType("SEAT");
                    seat.setXCoord(i % 5);
                    seat.setYCoord(i / 5);
                    seat.setStatus(1);
                    seatMapper.insert(seat);
                }
            }

            // 2. Check and fill Quiet Study Area (2F)
            Long area3Id = findAreaIdByName(areaMapper, "静修");
            if (area3Id != null && seatMapper.selectCount(new QueryWrapper<SeatResource>().eq("AREA_ID", area3Id)) == 0) {
                System.out.println("Initializing seats for Area: " + area3Id);
                for (int i = 0; i < 15; i++) {
                    SeatResource seat = new SeatResource();
                    seat.setAreaId(area3Id);
                    seat.setSeatNo("D" + (i + 1));
                    seat.setType("SEAT");
                    seat.setXCoord(i % 3);
                    seat.setYCoord(i / 3);
                    seat.setStatus(1);
                    seatMapper.insert(seat);
                }
            }

            // 3. Check and fill Natural Science Reading Room (3F)
            Long area4Id = findAreaIdByName(areaMapper, "自然科学");
            if (area4Id != null && seatMapper.selectCount(new QueryWrapper<SeatResource>().eq("AREA_ID", area4Id)) == 0) {
                System.out.println("Initializing seats for Area: " + area4Id);
                for (int i = 0; i < 30; i++) {
                    SeatResource seat = new SeatResource();
                    seat.setAreaId(area4Id);
                    seat.setSeatNo("E" + (i + 1));
                    seat.setType("SEAT");
                    seat.setXCoord(i % 6);
                    seat.setYCoord(i / 6);
                    seat.setStatus(1);
                    seatMapper.insert(seat);
                }
            }
        };
    }
}
