package com.zl.security.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.zl.common.utils.authUtils.UserUtil;
import com.zl.framework.exception.base.ErrorCode;
import com.zl.framework.exception.service.ServiceException;
import com.zl.model.dto.ResetPasswordDto;
import com.zl.model.entity.security.User;
import com.zl.model.vo.LoginVo;
import com.zl.model.vo.UserNavVo;

import com.zl.security.mapper.UserMapper;
import com.zl.security.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /** 密码重置验证码 key 前缀（命名空间 + 用途） */
    private static final String EMAIL_CODE_PREFIX = "zl:auth:email-code:reset:";
    /** 密码重置验证码尝试次数 key 前缀 */
    private static final String EMAIL_ATTEMPT_PREFIX = "zl:auth:email-attempt:reset:";

    /**
     * 原子校验并消费验证码：GET + DEL，成功返回 OK，防止验证码重复使用
     */
    private static final DefaultRedisScript<String> VERIFY_AND_DELETE_SCRIPT = new DefaultRedisScript<>(
            "local code = redis.call('GET', KEYS[1]) " +
                    "if code == false then return 'MISSING' end " +
                    "if code ~= ARGV[1] then return 'MISMATCH' end " +
                    "redis.call('DEL', KEYS[1]) " +
                    "redis.call('DEL', KEYS[2]) " +
                    "return 'OK'",
            String.class);

    /***
     * 查询用户构建对象（支持用户名或邮箱登录）
     * 
     * @param account 用户名或邮箱
     * @return
     */
    public LoginVo findUserVoForLogin(String account) {
        // 先尝试用用户名查询，如果不存在再用邮箱查询
        User user = userMapper.findUserVoForLogin(account);
        if (ObjectUtil.isEmpty(user)) {
            user = userMapper.findUserByEmail(account);
        }
        if (!ObjectUtil.isEmpty(user)) {
            return BeanUtil.toBean(user, LoginVo.class);
        }
        throw new ServiceException(ErrorCode.LOGIN_FAILED.getMessage(), ErrorCode.LOGIN_FAILED.getCode());
    }

    /**
     * 获取用户中心信息
     * 
     * @return
     */
    public UserNavVo getUserNavInfo() {
        Long id = UserUtil.getUserId();
        UserNavVo userNavVo = userMapper.getUserNavInfo(id);
        if (userNavVo == null) {
            throw new ServiceException(ErrorCode.USER_NOT_FOUND.getMessage(), ErrorCode.USER_NOT_FOUND.getCode());
        }
        userNavVo.setUserId(id);
        return userNavVo;
    }

    /**
     * 重置密码
     * 
     * @param resetPasswordDto 重置密码入参（包含邮箱、验证码、新密码）
     * @return 重置是否成功
     * @throws ServiceException 参数不合法或认证失败时抛出
     */
    public Boolean resetPassword(ResetPasswordDto resetPasswordDto) {
        // ========== 1. 入参非空校验 ==========
        if (resetPasswordDto == null) {
            throw new ServiceException(ErrorCode.PARAM_ERROR.getMessage(), ErrorCode.PARAM_ERROR.getCode());
        }
        String email = resetPasswordDto.getEmail();
        String newPassword = resetPasswordDto.getNewPassword();
        String verifyCode = resetPasswordDto.getVerifyCode();

        // 校验邮箱、新密码、验证码非空
        if (!StringUtils.hasText(email)) {
            throw new ServiceException(ErrorCode.PARAM_MISSING.getMessage(), ErrorCode.PARAM_MISSING.getCode());
        }
        if (!StringUtils.hasText(newPassword)) {
            throw new ServiceException(ErrorCode.PARAM_MISSING.getMessage(), ErrorCode.PARAM_MISSING.getCode());
        }
        if (!StringUtils.hasText(verifyCode)) {
            throw new ServiceException(ErrorCode.PARAM_MISSING.getMessage(), ErrorCode.PARAM_MISSING.getCode());
        }

        // ========== 2. 查询用户ID并校验用户是否存在（先查用户，避免对未注册邮箱泄露验证码校验细节） ==========
        Long userId = userMapper.getUserIdByEmail(email);
        if (userId == null || userId <= 0) {
            throw new ServiceException(ErrorCode.USER_NOT_FOUND.getMessage(), ErrorCode.USER_NOT_FOUND.getCode());
        }

        // ========== 3. 邮箱验证码原子校验并消费（核心安全逻辑） ==========
        String codeKey = EMAIL_CODE_PREFIX + email;
        String attemptKey = EMAIL_ATTEMPT_PREFIX + email;
        String result = stringRedisTemplate.execute(
                VERIFY_AND_DELETE_SCRIPT, List.of(codeKey, attemptKey), verifyCode);
        if ("MISSING".equals(result)) {
            throw new ServiceException(ErrorCode.USER_CAPTCHA_EXPIRE.getMessage(),
                    ErrorCode.USER_CAPTCHA_EXPIRE.getCode());
        }
        if ("MISMATCH".equals(result)) {
            throw new ServiceException(ErrorCode.USER_CAPTCHA_ERROR.getMessage(),
                    ErrorCode.USER_CAPTCHA_ERROR.getCode());
        }

        // ========== 4. 加密新密码 ==========
        String encodedPassword = passwordEncoder.encode(newPassword);

        return userMapper.updatePasswordByUsername(userId, encodedPassword);
    }

    /**
     * 更新用户信息
     * 
     * @param userNavVo
     * @return
     */
    public Boolean updateUserInfo(UserNavVo userNavVo) {
        Long userId = UserUtil.getUserId();
        User user = User.builder()
                .username(userNavVo.getUsername())
                .avatar(userNavVo.getAvatar())
                .phoneNumber(userNavVo.getPhoneNumber())
                .email(userNavVo.getEmail())
                .build();
        user.setId(userId);
        Boolean flag = userMapper.updateUserInfo(user);
        return flag;
    }

}