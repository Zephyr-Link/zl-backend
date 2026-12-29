package com.zl.framework.filter;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.core.util.ObjectUtil;
import com.zl.common.constant.UserConstant;
import com.zl.common.properties.JwtProperties;
import com.zl.common.properties.SecurityConfigProperties;
import com.zl.common.utils.authUtils.JwtUtil;
import com.zl.common.security.LoginUserPrincipal;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT认证过滤器
 * 直接解析 Authorization 头中的 JWT（不再通过 uuid 到 Redis 换取），
 * 并完成 iss / ver（版本号吊销）/ jti（黑名单）校验后设置认证信息到 SecurityContext。
 *
 * 安全约定（fail-closed）：
 * 1. 解析不出有效凭证时不设置任何 Authentication，请求以匿名身份进入授权环节，
 *    受保护接口由 SecurityFilterChain 返回 401，而不是被"匿名已认证"对象放行。
 * 2. 只在本过滤器解析一次 Token；业务代码统一通过 SecurityContext 获取当前用户。
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String TOKEN_PREFIX = "Bearer ";
    /** JWT 中携带权限的 claim 名 */
    private static final String CLAIM_AUTHORITIES = "authorities";

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtUtil jwtUtil;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Autowired
    private SecurityConfigProperties securityConfigProperties;

    @Autowired
    private JwtProperties jwtProperties;

    public JwtAuthenticationFilter(StringRedisTemplate stringRedisTemplate, JwtUtil jwtUtil) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 白名单路径不经过本过滤器（登录、公开接口、文档等）
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        for (String ignoreUrl : securityConfigProperties.getIgnoreUrl()) {
            if (pathMatcher.match(ignoreUrl, requestURI)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = null;
        try {
            String jwtToken = extractToken(request);
            if (jwtToken != null) {
                Claims claims = jwtUtil.parseToken(jwtToken);
                if (isTokenActive(claims)) {
                    authentication = createAuthentication(claims, request);
                    if (authentication != null) {
                        log.debug("JWT认证成功，用户ID: {}", claims.getSubject());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("JWT认证失败: {}", e.getMessage());
        }

        if (authentication == null) {
            // fail-closed：不设置认证信息，保持匿名，由授权环节决定是否拒绝
            filterChain.doFilter(request, response);
            return;
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    /**
     * 提取 Authorization 头中的 JWT
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(jwtProperties.getHeader());
        if (ObjectUtil.isEmpty(authHeader) || !authHeader.startsWith(TOKEN_PREFIX)) {
            return null;
        }
        String token = authHeader.substring(TOKEN_PREFIX.length()).trim();
        return ObjectUtil.isEmpty(token) ? null : token;
    }

    /**
     * 令牌活性校验：iss 匹配 + 版本号未过期 + jti 未被拉黑
     */
    private boolean isTokenActive(Claims claims) {
        // 签发方校验，防止令牌被挪用到其它系统
        String issuer = claims.getIssuer();
        if (!jwtProperties.getIssuer().equals(issuer)) {
            log.debug("JWT签发方不匹配: {}", issuer);
            return false;
        }
        String subject = claims.getSubject();
        if (ObjectUtil.isEmpty(subject)) {
            return false;
        }
        // 版本号吊销：tokenVer < 当前版本 => 该令牌已因改密/注销而失效
        String versionKey = UserConstant.AUTH_TOKEN_VERSION + subject;
        String currentVersionStr = stringRedisTemplate.opsForValue().get(versionKey);
        long currentVersion = currentVersionStr == null ? 0L : Long.parseLong(currentVersionStr);
        Number ver = claims.get("ver", Number.class);
        long tokenVersion = ver == null ? 0L : ver.longValue();
        if (tokenVersion < currentVersion) {
            log.debug("JWT版本号已失效: tokenVer={}, currentVer={}", tokenVersion, currentVersion);
            return false;
        }
        // jti 黑名单校验（登出拉黑，双保险）
        String jti = claims.getId();
        if (jti != null && Boolean.TRUE.equals(stringRedisTemplate.hasKey(UserConstant.AUTH_JTI_BLACKLIST + jti))) {
            log.debug("JWT已在黑名单中: jti={}", jti);
            return false;
        }
        return true;
    }

    /**
     * 根据JWT声明创建已认证的Authentication，缺少userId时返回null
     */
    private Authentication createAuthentication(Claims claims, HttpServletRequest request) {
        List<String> authorityNames = extractAuthoritiesFromClaims(claims);
        LoginUserPrincipal principal = LoginUserPrincipal.fromClaims(claims, authorityNames);
        if (principal.getUserId() == null) {
            log.warn("JWT中未包含有效的用户ID");
            return null;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authentication;
    }

    /**
     * 从JWT声明中提取权限信息
     */
    @SuppressWarnings("unchecked")
    private List<String> extractAuthoritiesFromClaims(Claims claims) {
        Object authoritiesObj = claims.get(CLAIM_AUTHORITIES);
        if (authoritiesObj instanceof List<?>) {
            return (List<String>) authoritiesObj;
        }
        return new ArrayList<>();
    }
}