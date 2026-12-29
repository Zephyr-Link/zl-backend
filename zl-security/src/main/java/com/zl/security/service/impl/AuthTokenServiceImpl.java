package com.zl.security.service.impl;

import com.zl.common.constant.UserConstant;
import com.zl.common.properties.JwtProperties;
import com.zl.security.service.AuthTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 令牌生命周期服务实现（基于 Redis）
 *
 * @Author GuihaoLv
 */
public class AuthTokenServiceImpl implements AuthTokenService {

    /** 已消费 refresh token 的值前缀，用于复用检测 */
    private static final String USED_PREFIX = "USED:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public long currentVersion(Long userId) {
        String version = stringRedisTemplate.opsForValue().get(UserConstant.AUTH_TOKEN_VERSION + userId);
        return StringUtils.hasText(version) ? Long.parseLong(version) : 0L;
    }

    @Override
    public long incrementVersion(Long userId) {
        Long version = stringRedisTemplate.opsForValue().increment(UserConstant.AUTH_TOKEN_VERSION + userId);
        return version == null ? 0L : version;
    }

    @Override
    public String issueRefreshToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        long ttl = jwtProperties.getRefreshExpireTime();
        stringRedisTemplate.opsForValue().set(
                UserConstant.AUTH_REFRESH_TOKEN + token, String.valueOf(userId), ttl, TimeUnit.MILLISECONDS);
        // 维护 userId -> 刷新令牌 索引，便于登出时批量撤销
        stringRedisTemplate.opsForSet().add(UserConstant.AUTH_REFRESH_USER + userId, token);
        stringRedisTemplate.expire(UserConstant.AUTH_REFRESH_USER + userId, ttl, TimeUnit.MILLISECONDS);
        return token;
    }

    @Override
    public Long consumeRefreshToken(String refreshToken) {
        String key = UserConstant.AUTH_REFRESH_TOKEN + refreshToken;
        String value = stringRedisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(value)) {
            // 不存在 = 已过期
            return null;
        }
        Long userId;
        if (value.startsWith(USED_PREFIX)) {
            // 复用检测：该 token 已被消费过，判定为泄露，吊销该用户全部会话
            userId = Long.valueOf(value.substring(USED_PREFIX.length()));
            revokeUserRefreshTokens(userId);
            incrementVersion(userId);
            return null;
        }
        userId = Long.valueOf(value);
        // 标记为已消费（保留与原有效期一致的窗口用于复用检测），而非直接删除
        stringRedisTemplate.opsForValue().set(
                key, USED_PREFIX + userId, jwtProperties.getRefreshExpireTime(), TimeUnit.MILLISECONDS);
        stringRedisTemplate.opsForSet().remove(UserConstant.AUTH_REFRESH_USER + userId, refreshToken);
        return userId;
    }

    @Override
    public void revokeUserRefreshTokens(Long userId) {
        String indexKey = UserConstant.AUTH_REFRESH_USER + userId;
        Set<String> tokens = stringRedisTemplate.opsForSet().members(indexKey);
        if (tokens != null) {
            for (String token : tokens) {
                stringRedisTemplate.delete(UserConstant.AUTH_REFRESH_TOKEN + token);
            }
        }
        stringRedisTemplate.delete(indexKey);
    }

    @Override
    public void blacklistJti(String jti, long ttlMillis) {
        stringRedisTemplate.opsForValue().set(
                UserConstant.AUTH_JTI_BLACKLIST + jti, "1", ttlMillis, TimeUnit.MILLISECONDS);
    }

    @Override
    public boolean isJtiBlacklisted(String jti) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(UserConstant.AUTH_JTI_BLACKLIST + jti));
    }
}