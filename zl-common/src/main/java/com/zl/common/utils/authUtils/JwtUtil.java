package com.zl.common.utils.authUtils;

import com.zl.common.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌生成与解析工具
 * 
 * @Author GuihaoLv
 */
public class JwtUtil {

    /** HS256 要求密钥长度不低于 256 bit（32 字节） */
    private static final int MIN_SECRET_BYTES = 32;

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 生成用于 JWT 签名和验证的密钥
     */
    private SecretKey getKey() {
        String secret = jwtProperties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("zl.token.secret 未配置或长度不足 32 字节，拒绝启动不安全的 JWT 配置");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT令牌
     * 
     * @param claims JWT 第二部分负载 payload 中存储的内容
     * @return JWT Token
     */
    public String generateToken(Map<String, Object> claims) {
        long ttlMillis = jwtProperties.getExpireTime();
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ttlMillis))
                .signWith(getKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 生成标准结构的 access token：sub=userId、jti、iss、ver、username、authorities。
     * 不再携带 currentUser 大 JSON，用户详情由业务层按 userId 从缓存 / 数据库读取。
     *
     * @param subject      用户ID（sub）
     * @param username     用户名（供日志 / 旧代码读取）
     * @param jti          令牌唯一标识（用于登出拉黑）
     * @param tokenVersion 用户级版本号（改密 / 注销时 +1，实现即时吊销）
     * @param authorities  权限集合（资源路径 + ROLE_ 角色）
     * @param ttlMillis    有效期（毫秒）
     * @return JWT Token
     */
    public String generateToken(String subject, String username, String jti, long tokenVersion,
            Collection<String> authorities, long ttlMillis) {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .id(jti)
                .issuer(jwtProperties.getIssuer())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMillis))
                .claim("username", username)
                .claim("ver", tokenVersion)
                .claim("authorities", authorities)
                .signWith(getKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析JWT令牌
     * 
     * @param token JWT Token
     * @return 存储在 Token 中的信息
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Invalid JWT token", e);
        }
    }
}