package com.zl.security.config;

import cn.hutool.core.util.RandomUtil;
import com.zl.model.entity.security.Role;
import com.zl.model.entity.security.User;
import com.zl.security.mapper.RoleMapper;
import com.zl.security.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;

/**
 * 默认管理员初始化器
 *
 * 首次启动（sys_user 为空）时创建默认管理员 admin：
 * 1. 优先使用环境变量 ZL_ADMIN_INIT_PASSWORD（或 zl.security.admin-init-password）作为初始口令；
 * 2. 未提供时随机生成强口令，并仅在本次启动日志中打印一次；
 * 3. 口令使用 BCrypt 加密后入库，绝不落盘明文；
 * 4. 创建默认 ADMIN 角色并绑定，确保管理员具备角色权限，避免 authorities 为空。
 *
 * @Author GuihaoLv
 */
@Slf4j
public class DefaultAdminInitializer implements ApplicationRunner {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_ROLE = "ADMIN";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${ZL_ADMIN_INIT_PASSWORD:${zl.security.admin-init-password:}}")
    private String adminInitPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (userMapper.countUsers() > 0) {
            return;
        }

        String password = StringUtils.hasText(adminInitPassword)
                ? adminInitPassword
                : RandomUtil.randomString(16);
        boolean generated = !StringUtils.hasText(adminInitPassword);

        User admin = User.builder()
                .username(DEFAULT_ADMIN_USERNAME)
                .password(passwordEncoder.encode(password))
                .build();
        userMapper.insert(admin);

        // 创建默认 ADMIN 角色并绑定，保证管理员拥有角色权限
        Role adminRole = roleMapper.getByLabel(DEFAULT_ADMIN_ROLE);
        if (adminRole == null) {
            roleMapper.insert(Role.builder()
                    .roleName(DEFAULT_ADMIN_ROLE)
                    .label(DEFAULT_ADMIN_ROLE)
                    .sortNo(0)
                    .build());
            adminRole = roleMapper.getByLabel(DEFAULT_ADMIN_ROLE);
        }
        Long adminId = userMapper.selectIdByUsername(DEFAULT_ADMIN_USERNAME);
        if (adminRole != null && adminId != null) {
            roleMapper.insertRoleUser(adminRole.getId(), adminId);
        }

        log.warn("===========================================================");
        log.warn("已创建默认管理员账号：{}", DEFAULT_ADMIN_USERNAME);
        log.warn("初始口令：{}（{}）", password, generated ? "系统随机生成" : "来自环境变量");
        log.warn("请登录后立即修改密码！");
        log.warn("===========================================================");
    }
}