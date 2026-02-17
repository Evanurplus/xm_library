package com.library.reservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("SYS_ANNOUNCEMENT")
public class SysAnnouncement {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String type; // 'notice', 'alert'
    private Integer status; // 1: published, 0: deleted
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
