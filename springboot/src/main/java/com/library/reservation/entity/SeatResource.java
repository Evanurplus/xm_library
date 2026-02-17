package com.library.reservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SEAT_RESOURCE")
public class SeatResource {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long areaId;
    private String seatNo;
    private String type;
    private Integer xCoord;
    private Integer yCoord;
    private Integer status;
    private Integer capacity;
    private String facilities;
    private String image;
    private String nextAvailable;
}
