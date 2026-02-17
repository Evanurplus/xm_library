package com.library.reservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ROOM_AREA")
public class RoomArea {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer floor;
    private String type;
    private String mapConfig;
    private Integer status;
    private LocalDateTime createTime;
}
