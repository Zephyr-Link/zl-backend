package com.zl.framework.interceptor;

import com.zl.common.context.UserThreadLocal;
import com.zl.common.security.LoginUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 将已认证用户信息透传到 ThreadLocal 的拦截器
 *
 * 说明：
 * 1. 身份识别已在 {@link com.zl.framework.filter.JwtAuthenticationFilter} 完成，本拦截器不再查 Redis、不再解析 JWT。
 * 2. 仅负责把 SecurityContext 中的用户名同步到 UserThreadLocal，供 UserUtil 等旧代码读取。
 * 3. 请求结束后清理 ThreadLocal，避免线程池复用导致用户信息串号。
 *
 * @Auther: GuihaoLv
 */
@Slf4j
public class UserTokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof LoginUserPrincipal principal) {
            UserThreadLocal.setSubject(authentication.getName());
            UserThreadLocal.set(principal.getUserId());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserThreadLocal.remove();
    }
}