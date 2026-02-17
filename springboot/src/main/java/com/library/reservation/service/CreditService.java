package com.library.reservation.service;

import com.library.reservation.entity.CreditLog;
import com.library.reservation.entity.SysUser;
import com.library.reservation.mapper.CreditLogMapper;
import com.library.reservation.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CreditService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private CreditLogMapper creditLogMapper;

    @Transactional
    public void deductScore(Long userId, int score, String reason) {
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            user.setCreditScore(Math.max(0, user.getCreditScore() - score));
            userMapper.updateById(user);

            CreditLog log = new CreditLog();
            log.setUserId(userId);
            log.setType("DEDUCT");
            log.setScoreChange(-score);
            log.setReason(reason);
            log.setCreateTime(LocalDateTime.now());
            creditLogMapper.insert(log);
        }
    }

    @Transactional
    public void recoverScore(Long userId, int score, String reason) {
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            user.setCreditScore(Math.min(100, user.getCreditScore() + score));
            userMapper.updateById(user);

            CreditLog log = new CreditLog();
            log.setUserId(userId);
            log.setType("RECOVER");
            log.setScoreChange(score);
            log.setReason(reason);
            log.setCreateTime(LocalDateTime.now());
            creditLogMapper.insert(log);
        }
    }
}
