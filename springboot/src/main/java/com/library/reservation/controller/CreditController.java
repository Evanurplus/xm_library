package com.library.reservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.reservation.entity.CreditLog;
import com.library.reservation.mapper.CreditLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/credit")
@CrossOrigin(origins = "*")
public class CreditController {

    @Autowired
    private CreditLogMapper creditLogMapper;

    @GetMapping("/logs")
    public List<Map<String, Object>> getLogs(@RequestParam Long userId) {
        QueryWrapper<CreditLog> query = new QueryWrapper<>();
        query.eq("USER_ID", userId).orderByDesc("CREATE_TIME");
        List<CreditLog> logs = creditLogMapper.selectList(query);

        return logs.stream().map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("date", log.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            map.put("action", log.getReason());
            map.put("change", log.getScoreChange() > 0 ? "+" + log.getScoreChange() : String.valueOf(log.getScoreChange()));
            return map;
        }).collect(Collectors.toList());
    }
}
