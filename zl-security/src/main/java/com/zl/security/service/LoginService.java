package com.zl.security.service;

import com.zl.model.dto.LoginDto;
import com.zl.model.vo.LoginVo;

public interface LoginService {
    /**
     * 用户登录
     * 
     * @param loginDto
     * @return
     */
    LoginVo login(LoginDto loginDto);

    /**
     * 用户退出
     * 
     * @param
     * @return
     */
    Boolean logout();

    /**
     * 刷新令牌：校验并轮换 refresh token，签发新的 access token
     * 
     * @param refreshToken 刷新令牌
     * @return 新的登录信息（含 access token 与新 refresh token）
     */
    LoginVo refresh(String refreshToken);
}