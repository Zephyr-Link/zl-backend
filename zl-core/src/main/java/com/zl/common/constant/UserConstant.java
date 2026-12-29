package com.zl.common.constant;

 /**
 * 用户相关常量
 * @Auther GuihaoLv
 */
public class UserConstant {

    /** 用户级 tokenVersion：改密 / 注销 / 管理员踢人时 +1，使该用户所有旧 access token 立即失效 */
    public static final String AUTH_TOKEN_VERSION = "zl:auth:ver:";

    /** 刷新令牌（不透明随机串 -> userId），轮换 + 复用检测 */
    public static final String AUTH_REFRESH_TOKEN = "zl:auth:refresh:";

    /** 刷新令牌用户索引（userId -> Set<refreshToken>），用于登出时批量撤销 */
    public static final String AUTH_REFRESH_USER = "zl:auth:refresh:user:";

    /** access token jti 黑名单（登出后到自然过期前不可再用，双保险） */
    public static final String AUTH_JTI_BLACKLIST = "zl:auth:jti:";

    /** 登录失败计数（用户名维度，用于登录锁定） */
    public static final String AUTH_LOGIN_FAIL = "zl:auth:fail:";

    /** 登录锁定标记（用户名维度） */
    public static final String AUTH_LOGIN_LOCK = "zl:auth:lock:";

}