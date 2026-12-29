package com.zl.common.security;

import com.zl.model.vo.LoginVo;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 已登录用户主体：作为 Authentication 的 principal 携带用户最小信息
 *
 * 设计要点：
 * 1. 不再在 JWT 中携带 currentUser 大 JSON，仅保留 userId / username / jti / tokenVersion
 * / authorities。
 * 2. 业务层需要完整用户详情时，应通过 {@link com.zl.common.utils.authUtils.UserUtil} 结合缓存 /
 * 数据库按 userId 读取。
 * 3. 保留 getLoginUser() 返回最小 LoginVo（仅 id + username），兼容依赖用户名的旧代码（如操作日志）。
 *
 * @Author GuihaoLv
 */
public class LoginUserPrincipal implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String username;
    private final String jti;
    private final long tokenVersion;
    private final List<SimpleGrantedAuthority> authorities;

    public LoginUserPrincipal(Long userId, String username, String jti, long tokenVersion,
            Collection<String> authorityNames) {
        this.userId = userId;
        this.username = username;
        this.jti = jti;
        this.tokenVersion = tokenVersion;
        this.authorities = authorityNames == null ? List.of()
                : authorityNames.stream()
                        .filter(Objects::nonNull)
                        .distinct()
                        .map(SimpleGrantedAuthority::new)
                        .toList();
    }

    /**
     * 从 JWT 标准声明重建主体（sub=userId、jti、ver、username、authorities）
     */
    public static LoginUserPrincipal fromClaims(Claims claims, Collection<String> authorityNames) {
        String subject = claims.getSubject();
        Long userId = subject == null ? null : Long.valueOf(subject);
        String username = claims.get("username", String.class);
        String jti = claims.getId();
        Number ver = claims.get("ver", Number.class);
        long tokenVersion = ver == null ? 0L : ver.longValue();
        return new LoginUserPrincipal(userId, username, jti, tokenVersion, authorityNames);
    }

    public Long getUserId() {
        return userId;
    }

    public String getJti() {
        return jti;
    }

    public long getTokenVersion() {
        return tokenVersion;
    }

    /**
     * 返回最小用户对象（仅 id + username），用于兼容依赖用户名的旧代码
     */
    public LoginVo getLoginUser() {
        LoginVo vo = new LoginVo();
        vo.setId(userId);
        vo.setUsername(username);
        return vo;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LoginUserPrincipal that)) {
            return false;
        }
        return Objects.equals(userId, that.userId) && Objects.equals(jti, that.jti);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, jti);
    }
}