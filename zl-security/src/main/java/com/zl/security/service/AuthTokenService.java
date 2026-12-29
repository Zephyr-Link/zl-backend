package com.zl.security.service;

/**
 * 令牌生命周期服务：负责 tokenVersion 版本号吊销、refresh token 轮换与 access token jti 黑名单。
 *
 * @Author GuihaoLv
 */
public interface AuthTokenService {

    /**
     * 查询用户当前 tokenVersion（不存在时为 0）
     */
    long currentVersion(Long userId);

    /**
     * 递增用户 tokenVersion（改密 / 注销 / 踢人时调用），使旧 access token 全部失效
     */
    long incrementVersion(Long userId);

    /**
     * 为用户签发一个不透明 refresh token 并写入 Redis
     */
    String issueRefreshToken(Long userId);

    /**
     * 校验并消费 refresh token（轮换）：成功返回 userId，无效 / 过期返回 null。
     * 消费后旧 token 立即失效，调用方应随即签发新 token 完成轮换。
     */
    Long consumeRefreshToken(String refreshToken);

    /**
     * 撤销用户所有 refresh token（登出时调用）
     */
    void revokeUserRefreshTokens(Long userId);

    /**
     * 将 access token 的 jti 拉黑，直到其自然过期
     */
    void blacklistJti(String jti, long ttlMillis);

    /**
     * 判断 jti 是否已被拉黑
     */
    boolean isJtiBlacklisted(String jti);
}