package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.reservation.common.Result;
import com.library.reservation.entity.SysAnnouncement;
import com.library.reservation.service.SysAnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping({"/api/announcement", "/announcement"})
@CrossOrigin(origins = "*")
public class SysAnnouncementController {

    @Autowired
    private SysAnnouncementService announcementService;

    // 分页获取公告列表
    @GetMapping("/page")
    public Result<Page<SysAnnouncement>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        Page<SysAnnouncement> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SysAnnouncement> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysAnnouncement::getTitle, keyword)
                   .or()
                   .like(SysAnnouncement::getContent, keyword);
        }
        
        // 按创建时间倒序排列
        wrapper.orderByDesc(SysAnnouncement::getCreateTime);
        
        return Result.success(announcementService.page(pageInfo, wrapper));
    }

    // 获取发布的公告（用户端使用）
    @GetMapping("/published")
    public Result<Page<SysAnnouncement>> getPublished(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size) {
        Page<SysAnnouncement> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SysAnnouncement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAnnouncement::getStatus, 1) // 1: Published
               .orderByDesc(SysAnnouncement::getCreateTime);
        return Result.success(announcementService.page(pageInfo, wrapper));
    }

    // 新增公告
    @PostMapping
    public Result<Boolean> save(@RequestBody SysAnnouncement announcement) {
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        if (announcement.getStatus() == null) {
            announcement.setStatus(1); // Default to published
        }
        return Result.success(announcementService.save(announcement));
    }

    // 修改公告
    @PutMapping
    public Result<Boolean> update(@RequestBody SysAnnouncement announcement) {
        announcement.setUpdateTime(LocalDateTime.now());
        return Result.success(announcementService.updateById(announcement));
    }

    // 删除公告
    @DeleteMapping("/{id}")
    public Result<Boolean> remove(@PathVariable Long id) {
        return Result.success(announcementService.removeById(id));
    }
}
