package com.zl.security.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.zl.framework.exception.base.ErrorCode;
import com.zl.framework.exception.service.ServiceException;
import com.zl.model.dto.EmailRegisterDto;
import com.zl.model.dto.SendCodeDto;
import com.zl.model.entity.security.User;
import com.zl.security.mapper.UserMapper;
import com.zl.security.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 邮件服务实现
 *
 * 安全约定：
 * 1. 验证码 key 按用途（register/reset）隔离，避免注册码被用于重置密码；
 * 2. 消费验证码使用 Lua 原子 GET+DEL，避免一次验证码被重复使用；
 * 3. 同一邮箱验证码最多尝试 5 次，超限即作废；
 * 4. 发送频率限制 60 秒一次。
 *
 * @Author GuihaoLv
 */
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /** 验证码 Redis key 前缀（命名空间 + 用途） */
    private static final String EMAIL_CODE_KEY_PREFIX = "zl:auth:email-code:";
    /** 验证码尝试次数 key 前缀 */
    private static final String EMAIL_ATTEMPT_KEY_PREFIX = "zl:auth:email-attempt:";
    /** 发送频率限制 key 前缀 */
    private static final String EMAIL_LIMIT_KEY_PREFIX = "zl:auth:email-limit:";

    /** 验证码有效期（秒） */
    private static final long CODE_EXPIRE_SECONDS = 5 * 60;
    /** 发送频率限制（秒） */
    private static final long SEND_LIMIT_SECONDS = 60;
    /** 验证码最大尝试次数 */
    private static final int MAX_VERIFY_ATTEMPTS = 5;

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

    /**
     * 发送注册验证码
     */
    @Override
    public void sendRegisterCode(SendCodeDto sendCodeDto) {
        String email = sendCodeDto.getEmail();
        // 注册场景：邮箱必须未被占用
        if (userMapper.findUserByEmail(email) != null) {
            throw new ServiceException(ErrorCode.DATA_ALREADY_EXISTS.getMessage(),
                    ErrorCode.DATA_ALREADY_EXISTS.getCode());
        }
        sendCode(email, "register", "注册验证码");
    }

    /**
     * 发送密码重置验证码
     */
    @Override
    public void sendResetPwCode(SendCodeDto sendCodeDto) {
        String email = sendCodeDto.getEmail();
        // 重置场景：邮箱必须已注册，否则泄露账号是否存在
        if (userMapper.findUserByEmail(email) == null) {
            throw new ServiceException(ErrorCode.USER_NOT_FOUND.getMessage(), ErrorCode.USER_NOT_FOUND.getCode());
        }
        sendCode(email, "reset", "密码重置验证码");
    }

    /**
     * 发送验证码（带频率限制）
     */
    private void sendCode(String email, String purpose, String subject) {
        String limitKey = EMAIL_LIMIT_KEY_PREFIX + purpose + ":" + email;
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(limitKey))) {
            Long ttl = stringRedisTemplate.getExpire(limitKey, TimeUnit.SECONDS);
            throw new ServiceException("发送过于频繁，请" + ttl + "秒后重试");
        }

        String code = RandomUtil.randomNumbers(6);
        String codeKey = EMAIL_CODE_KEY_PREFIX + purpose + ":" + email;
        String attemptKey = EMAIL_ATTEMPT_KEY_PREFIX + purpose + ":" + email;

        stringRedisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_SECONDS, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(attemptKey, "0", CODE_EXPIRE_SECONDS, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(limitKey, "1", SEND_LIMIT_SECONDS, TimeUnit.SECONDS);

        try {
            sendEmail(email, subject, "您的验证码是：<strong>" + code + "</strong>，5分钟内有效。");
            log.info("验证码发送成功，用途：{}，邮箱：{}", purpose, email);
        } catch (Exception e) {
            stringRedisTemplate.delete(codeKey);
            stringRedisTemplate.delete(attemptKey);
            stringRedisTemplate.delete(limitKey);
            log.error("邮件发送失败：{}", e.getMessage());
            throw new ServiceException("邮件发送失败，请稍后重试");
        }
    }

    /**
     * 邮箱注册
     */
    @Override
    @Transactional
    public Boolean registerWithEmail(EmailRegisterDto registerDto) {
        String email = registerDto.getEmail();
        String username = registerDto.getUsername();
        String password = registerDto.getPassword();
        String verifyCode = registerDto.getVerifyCode();

        String codeKey = EMAIL_CODE_KEY_PREFIX + "register:" + email;
        String attemptKey = EMAIL_ATTEMPT_KEY_PREFIX + "register:" + email;

        // 尝试次数超限则作废验证码
        String attempts = stringRedisTemplate.opsForValue().get(attemptKey);
        if (attempts != null && Integer.parseInt(attempts) >= MAX_VERIFY_ATTEMPTS) {
            stringRedisTemplate.delete(codeKey);
            stringRedisTemplate.delete(attemptKey);
            throw new ServiceException("验证码错误次数过多，请重新获取");
        }

        // 原子校验并消费验证码
        String result = stringRedisTemplate.execute(
                VERIFY_AND_DELETE_SCRIPT, List.of(codeKey, attemptKey), verifyCode);
        if ("MISSING".equals(result)) {
            throw new ServiceException("验证码已过期或不存在");
        }
        if ("MISMATCH".equals(result)) {
            Long newAttempts = stringRedisTemplate.opsForValue().increment(attemptKey);
            stringRedisTemplate.expire(attemptKey, CODE_EXPIRE_SECONDS, TimeUnit.SECONDS);
            throw new ServiceException("验证码错误，剩余尝试次数：" + Math.max(0, MAX_VERIFY_ATTEMPTS - newAttempts));
        }

        // 校验用户名与邮箱唯一性
        if (userMapper.findUserVoForLogin(username) != null) {
            throw new ServiceException("用户名已存在");
        }
        if (userMapper.findUserByEmail(email) != null) {
            throw new ServiceException("该邮箱已被注册");
        }

        User newUser = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .build();

        int count = userMapper.insert(newUser);
        log.info("用户注册成功，用户名：{}，邮箱：{}", username, email);
        return count != 0;
    }

    /**
     * 发送 HTML 邮件
     */
    private void sendEmail(String to, String subject, String content) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText("<html><body>" + content + "</body></html>", true);
        mailSender.send(message);
    }
}