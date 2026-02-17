package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.SysUser;
import com.library.reservation.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class SysUserController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @GetMapping
    public List<SysUser> getUsers(@RequestParam(required = false) String role) {
        QueryWrapper<SysUser> query = new QueryWrapper<>();
        if (role != null && !role.isEmpty()) {
            query.eq("ROLE", role.toUpperCase());
        }
        return sysUserMapper.selectList(query);
    }

    @GetMapping("/{id}")
    public SysUser getUserById(@PathVariable Long id) {
        return sysUserMapper.selectById(id);
    }

    @PutMapping("/{id}")
    public void updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        // Prevent changing username/role if not allowed, but simplified here
        if (user.getPassword() != null && user.getPassword().isEmpty()) {
            user.setPassword(null); // Don't update password if empty string sent
        }
        sysUserMapper.updateById(user);
    }

    @PostMapping("/{id}/reset-credit")
    public void resetCredit(@PathVariable Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setCreditScore(100);
            sysUserMapper.updateById(user);
        }
    }
}
