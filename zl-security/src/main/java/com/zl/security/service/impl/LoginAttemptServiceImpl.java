package com.zl.security.service.impl;

import com.zl.common.constant.UserConstant;
import com.zl.framework.exception.base.ErrorCode;
import com.zl.framework.exception.service.AuthException;
import com.zl.security.service.LoginAttemptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 登录失败锁定实现（基于 Redis）
 * 连续失败 {@value #MAX_FAIL_ATTEMPTS} 次锁定 {@value #LOCK_SECONDS} 秒，成功登录后清零。
 *
 * @Author GuihaoLv
 */
public class LoginAttemptServiceImpl implements LoginAttemptService {

    /** 最大连续失败次数 */
    private static final int MAX_FAIL_ATTEMPTS = 5;
    /** 锁定时长（秒） */
    private static final long LOCK_SECONDS = 15 * 60;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void checkNotLocked(String username) {
        String lockKey = UserConstant.AUTH_LOGIN_LOCK + username;
        String locked = stringRedisTemplate.opsForValue().get(lockKey);
        if (StringUtils.hasText(locked)) {
            Long remain = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            long seconds = remain == null ? LOCK_SECONDS : remain;
            throw new AuthException(ErrorCode.USER_LOCKED,
                    "账号已锁定，请" + seconds + "秒后重试");
        }
    }

    @Override
    public void recordFailure(String username) {
        String failKey = UserConstant.AUTH_LOGIN_FAIL + username;
        Long attempts = stringRedisTemplate.opsForValue().increment(failKey);
        long count = attempts == null ? 1L : attempts;
        // 首次失败设置窗口过期时间
        if (count == 1) {
            stringRedisTemplate.expire(failKey, LOCK_SECONDS, TimeUnit.SECONDS);
        }
        if (count >= MAX_FAIL_ATTEMPTS) {
            // 达到阈值：锁定并清空计数
            stringRedisTemplate.opsForValue().set(
                    UserConstant.AUTH_LOGIN_LOCK + username, "1", LOCK_SECONDS, TimeUnit.SECONDS);
            stringRedisTemplate.delete(failKey);
        }
    }

    @Override
    public void clearFailure(String username) {
        stringRedisTemplate.delete(UserConstant.AUTH_LOGIN_FAIL + username);
    }
}