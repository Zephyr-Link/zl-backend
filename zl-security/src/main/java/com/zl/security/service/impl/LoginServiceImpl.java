package com.zl.security.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.zl.common.properties.JwtProperties;
import com.zl.common.security.LoginUserPrincipal;
import com.zl.common.utils.authUtils.JwtUtil;
import com.zl.common.utils.authUtils.UserUtil;
import com.zl.framework.exception.base.ErrorCode;
import com.zl.framework.exception.service.AuthException;
import com.zl.model.dto.LoginDto;
import com.zl.model.entity.security.Resource;
import com.zl.model.entity.security.Role;
import com.zl.model.entity.security.User;
import com.zl.model.vo.LoginVo;
import com.zl.security.entity.UserAuth;
import com.zl.security.mapper.UserMapper;
import com.zl.security.service.AuthTokenService;
import com.zl.security.service.LoginAttemptService;
import com.zl.security.service.LoginService;
import com.zl.security.service.ResourceService;
import com.zl.security.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class LoginServiceImpl implements LoginService {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RoleService roleService;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private AuthTokenService authTokenService;
    @Autowired
    private LoginAttemptService loginAttemptService;
    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录：认证成功后直发标准 JWT access token + refresh token
     *
     * @param loginDto 登录入参
     * @return 登录信息（含 access token 与 refresh token）
     */
    public LoginVo login(LoginDto loginDto) {
        String username = loginDto.getUsername();
        // 登录失败锁定校验
        loginAttemptService.checkNotLocked(username);

        // 认证用户
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                username, loginDto.getPassword());
        Authentication authenticate;
        try {
            authenticate = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailure(username);
            throw new AuthException(ErrorCode.LOGIN_FAILED);
        }
        if (!authenticate.isAuthenticated()) {
            throw new AuthException(ErrorCode.LOGIN_FAILED);
        }
        // 认证成功清零失败计数
        loginAttemptService.clearFailure(username);

        // 获取用户信息
        UserAuth userAuth = (UserAuth) authenticate.getPrincipal();
        LoginVo userLoginVo = BeanUtil.copyProperties(userAuth, LoginVo.class);
        // 根据用户id获取角色列表
        List<Role> roleList = roleService.getRoleListByUserId(userAuth.getId());
        Set<String> roleLabelsSet = roleList.stream().map(Role::getLabel).collect(Collectors.toSet());
        userLoginVo.setRoleLabels(roleLabelsSet);
        // 获取资源列表 (请求的路径，只有类型为r才是真正的请求按钮，也就是访问路径)
        List<Resource> resourceList = resourceService.getResourceListByUserId(userAuth.getId());
        Set<String> resourceLabelSet = resourceList.stream()
                .filter(resource -> "r".equals(resource.getResourceType()))
                .map(Resource::getRequestPath)
                .collect(Collectors.toSet());
        userLoginVo.setResourcePaths(resourceLabelSet);
        // 密码设置为空，不返回给前端
        userLoginVo.setPassword("");

        // 签发 access token（sub=userId + jti + ver + authorities），不再携带 currentUser 大 JSON
        Long userId = userAuth.getId();
        List<String> authorities = buildAuthorities(roleLabelsSet, resourceLabelSet);
        long tokenVersion = authTokenService.currentVersion(userId);
        String jti = UUID.randomUUID().toString();
        String accessToken = jwtUtil.generateToken(
                String.valueOf(userId), username, jti, tokenVersion, authorities, jwtProperties.getExpireTime());

        // 签发 refresh token
        String refreshToken = authTokenService.issueRefreshToken(userId);

        userLoginVo.setToken(accessToken);
        userLoginVo.setRefreshToken(refreshToken);
        return userLoginVo;
    }

    /**
     * 用户退出：递增 tokenVersion 使所有 access token 失效，撤销全部 refresh token，
     * 并拉黑当前 jti 作为双保险。
     *
     * @return 是否成功
     */
    public Boolean logout() {
        LoginUserPrincipal principal = UserUtil.getPrincipal();
        if (principal == null) {
            throw new AuthException(ErrorCode.UNAUTHORIZED);
        }
        authTokenService.incrementVersion(principal.getUserId());
        authTokenService.revokeUserRefreshTokens(principal.getUserId());
        if (principal.getJti() != null) {
            authTokenService.blacklistJti(principal.getJti(), jwtProperties.getExpireTime());
        }
        return true;
    }

    /**
     * 刷新令牌：校验并轮换 refresh token，签发新的 access token + refresh token
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录信息
     */
    public LoginVo refresh(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new AuthException(ErrorCode.TOKEN_INVALID);
        }
        Long userId = authTokenService.consumeRefreshToken(refreshToken);
        if (userId == null) {
            throw new AuthException(ErrorCode.TOKEN_INVALID);
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new AuthException(ErrorCode.USER_NOT_FOUND);
        }

        // 重新加载角色与资源，签发新的 access token
        List<Role> roleList = roleService.getRoleListByUserId(userId);
        Set<String> roleLabelsSet = roleList.stream().map(Role::getLabel).collect(Collectors.toSet());
        List<Resource> resourceList = resourceService.getResourceListByUserId(userId);
        Set<String> resourceLabelSet = resourceList.stream()
                .filter(resource -> "r".equals(resource.getResourceType()))
                .map(Resource::getRequestPath)
                .collect(Collectors.toSet());

        List<String> authorities = buildAuthorities(roleLabelsSet, resourceLabelSet);
        long tokenVersion = authTokenService.currentVersion(userId);
        String jti = UUID.randomUUID().toString();
        String accessToken = jwtUtil.generateToken(
                String.valueOf(userId), user.getUsername(), jti, tokenVersion, authorities,
                jwtProperties.getExpireTime());

        // 轮换：签发新的 refresh token
        String newRefreshToken = authTokenService.issueRefreshToken(userId);

        LoginVo loginVo = BeanUtil.copyProperties(user, LoginVo.class);
        loginVo.setPassword("");
        loginVo.setRoleLabels(roleLabelsSet);
        loginVo.setResourcePaths(resourceLabelSet);
        loginVo.setToken(accessToken);
        loginVo.setRefreshToken(newRefreshToken);
        return loginVo;
    }

    /**
     * 组装权限集合：资源路径 + ROLE_ 角色
     */
    private List<String> buildAuthorities(Set<String> roleLabelsSet, Set<String> resourceLabelSet) {
        List<String> authorities = new ArrayList<>(resourceLabelSet);
        authorities.addAll(roleLabelsSet.stream().map(r -> "ROLE_" + r).collect(Collectors.toList()));
        return authorities;
    }

}