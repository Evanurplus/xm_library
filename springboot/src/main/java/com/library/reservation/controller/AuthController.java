package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.SysUser;
import com.library.reservation.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        QueryWrapper<SysUser> query = new QueryWrapper<>();
        query.eq("USERNAME", username);
        SysUser user = sysUserMapper.selectOne(query);

        if (user == null || !user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid username or password");
        }

        // Generate a simple token (UUID for demo purposes)
        String token = UUID.randomUUID().toString();

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return response;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody SysUser sysUser) {
        QueryWrapper<SysUser> query = new QueryWrapper<>();
        query.eq("USERNAME", sysUser.getUsername());
        if (sysUserMapper.selectCount(query) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        if (sysUser.getPassword() == null || sysUser.getPassword().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }

        // Set defaults
        sysUser.setRole("student");
        sysUser.setCreditScore(100);
        sysUser.setCreateTime(java.time.LocalDateTime.now());
        if (sysUser.getRealName() == null) sysUser.setRealName(sysUser.getUsername());

        sysUserMapper.insert(sysUser);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "注册成功");
        return response;
    }
}
