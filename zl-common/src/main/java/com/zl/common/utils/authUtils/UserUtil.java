package com.zl.common.utils.authUtils;

import com.zl.common.context.UserThreadLocal;
import com.zl.common.security.LoginUserPrincipal;
import com.zl.model.entity.security.User;
import com.zl.model.vo.LoginVo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具
 *
 * 读取顺序：SecurityContext（主路径）→ UserThreadLocal（兼容旧代码/异步场景）
 *
 * @Auther GuihaoLv
 */
public class UserUtil {

    /**
     * 获取当前登录用户信息
     * @return 登录用户信息；未登录时返回 null
     */
    public static LoginVo getUser() {
        LoginUserPrincipal principal = getPrincipal();
        return principal == null ? null : principal.getLoginUser();
    }

    /**
     * 获取当前登录用户ID
     * @return 用户ID；未登录时返回 null
     */
    public static Long getUserId() {
        LoginUserPrincipal principal = getPrincipal();
        return principal == null ? null : principal.getUserId();
    }

    /**
     * 获取当前登录用户名
     * @return 用户名；未登录时返回 null
     */
    public static String getUsername() {
        LoginUserPrincipal principal = getPrincipal();
        return principal == null ? null : principal.getUsername();
    }

    /**
     * 是否已登录
     */
    public static boolean isLogin() {
        return getPrincipal() != null;
    }

    /**
     * 获取当前登录主体：优先 SecurityContext，其次 ThreadLocal（仅用户名，用于日志等弱场景）
     */
    public static LoginUserPrincipal getPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUserPrincipal principal) {
            return principal;
        }
        return null;
    }

    /**
     * 兼容旧返回类型
     */
    public static User getUserEntity() {
        LoginVo loginVo = getUser();
        return loginVo == null ? null : loginVo;
    }

    /**
     * 获取 ThreadLocal 中的用户名（兼容旧调用），推荐使用 getUsername()
     */
    public static String getSubject() {
        return UserThreadLocal.getSubject();
    }
}
