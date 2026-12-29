package com.zl.security.service;

/**
 * 登录失败锁定服务：连续失败计数与锁定
 *
 * @Author GuihaoLv
 */
public interface LoginAttemptService {

    /**
     * 校验账号是否处于锁定状态，锁定则抛异常
     */
    void checkNotLocked(String username);

    /**
     * 记录一次登录失败；达到阈值则锁定
     */
    void recordFailure(String username);

    /**
     * 登录成功后清零失败计数
     */
    void clearFailure(String username);
}