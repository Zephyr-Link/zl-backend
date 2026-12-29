-- =====================================================================
-- V1__init.sql
-- 脚手架核心业务表结构（首次迁移）
--
-- 说明：
--   1. 统一 utf8mb4 / utf8mb4_0900_ai_ci 字符集与排序规则；
--   2. 审计字段统一：create_time / update_time / create_by(bigint) / update_by(bigint) / remark；
--   3. 业务表均带 deleted（逻辑删除）列，默认 0；
--   4. 外键关联列均建唯一约束与索引，保证并发下数据一致性。
--   本脚本仅建表，不插入任何默认账号或真实数据（安全起见由运维按需创建）。
-- =====================================================================

-- ---------------------------------------------------------------------
-- 用户表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_user` (
  `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username`     varchar(50)  NOT NULL COMMENT '用户名',
  `password`     varchar(100) NOT NULL COMMENT '密码',
  `phone_number` varchar(20)  DEFAULT '' COMMENT '手机号',
  `email`        varchar(100) DEFAULT '' COMMENT '邮箱',
  `avatar`       varchar(300) DEFAULT NULL COMMENT '头像',
  `status`       tinyint      NOT NULL DEFAULT '0' COMMENT '状态（0-正常，1-禁用）',
  `deleted`      tinyint      NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_by`    bigint       DEFAULT NULL COMMENT '创建人',
  `update_by`    bigint       DEFAULT NULL COMMENT '更新人',
  `remark`       varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户信息表';

-- ---------------------------------------------------------------------
-- 角色表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_role` (
  `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name`   varchar(30)  NOT NULL COMMENT '角色名称',
  `label`       varchar(100) DEFAULT NULL COMMENT '权限标识',
  `sort_no`     int          DEFAULT NULL COMMENT '排序',
  `status`      tinyint      NOT NULL DEFAULT '0' COMMENT '数据状态（0正常 1停用）',
  `deleted`     tinyint      NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`   bigint       DEFAULT NULL COMMENT '创建者',
  `update_by`   bigint       DEFAULT NULL COMMENT '更新者',
  `remark`      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

-- ---------------------------------------------------------------------
-- 权限资源表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_resource` (
  `id`                 bigint       NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `resource_no`        varchar(20)  NOT NULL DEFAULT '0' COMMENT '资源编号',
  `parent_resource_no` varchar(20)  NOT NULL DEFAULT '0' COMMENT '父资源编号',
  `resource_name`      varchar(50)  NOT NULL COMMENT '资源名称',
  `resource_type`      varchar(5)   NOT NULL DEFAULT '' COMMENT '资源类型：s平台 c目录 m菜单 r按钮',
  `request_path`       varchar(200) NOT NULL DEFAULT '' COMMENT '请求地址',
  `label`              varchar(100) DEFAULT NULL COMMENT '权限标识',
  `sort_no`            int          DEFAULT '0' COMMENT '排序',
  `icon`               varchar(100) DEFAULT '#' COMMENT '图标',
  `status`             tinyint      NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `deleted`            tinyint      NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`        datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`          bigint       DEFAULT NULL COMMENT '创建者',
  `update_by`          bigint       DEFAULT NULL COMMENT '更新者',
  `remark`             varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource_no` (`resource_no`),
  UNIQUE KEY `uk_label` (`label`),
  KEY `idx_parent_resource_no` (`parent_resource_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限资源表';

-- ---------------------------------------------------------------------
-- 用户-角色关联表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_user_role` (
  `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '用户角色关联Id',
  `user_id`     bigint       NOT NULL COMMENT '用户ID',
  `role_id`     bigint       NOT NULL COMMENT '角色ID',
  `status`      tinyint      NOT NULL DEFAULT '0' COMMENT '数据状态（0正常 1停用）',
  `deleted`     tinyint      NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`   bigint       DEFAULT NULL COMMENT '创建者',
  `update_by`   bigint       DEFAULT NULL COMMENT '更新者',
  `remark`      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';

-- ---------------------------------------------------------------------
-- 角色-资源关联表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_role_resource` (
  `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '角色资源Id',
  `role_id`     bigint      NOT NULL COMMENT '角色ID',
  `resource_no` varchar(20) NOT NULL DEFAULT '0' COMMENT '资源编号',
  `status`      tinyint     NOT NULL DEFAULT '0' COMMENT '数据状态（0正常 1停用）',
  `deleted`     tinyint     NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`   bigint      DEFAULT NULL COMMENT '创建者',
  `update_by`   bigint      DEFAULT NULL COMMENT '更新者',
  `remark`      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_resource` (`role_id`, `resource_no`),
  KEY `idx_resource_no` (`resource_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色资源关联表';

-- ---------------------------------------------------------------------
-- 操作日志记录表（追加型，不含逻辑删除）
-- ---------------------------------------------------------------------
CREATE TABLE `sys_oper_log` (
  `oper_id`        bigint        NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title`          varchar(50)   DEFAULT '' COMMENT '模块标题',
  `business_type`  int           DEFAULT '0' COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method`         varchar(100)  DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10)   DEFAULT '' COMMENT '请求方式',
  `operator_type`  int           DEFAULT '0' COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name`      varchar(50)   DEFAULT '' COMMENT '操作人员',
  `dept_name`      varchar(50)   DEFAULT '' COMMENT '部门名称',
  `oper_url`       varchar(255)  DEFAULT '' COMMENT '请求URL',
  `oper_ip`        varchar(128)  DEFAULT '' COMMENT '主机地址',
  `oper_location`  varchar(255)  DEFAULT '' COMMENT '操作地点',
  `oper_param`     varchar(2000) DEFAULT '' COMMENT '请求参数',
  `json_result`    varchar(2000) DEFAULT '' COMMENT '返回参数',
  `status`         int           DEFAULT '0' COMMENT '操作状态（0正常 1异常）',
  `error_msg`      varchar(2000) DEFAULT '' COMMENT '错误消息',
  `oper_time`      datetime      DEFAULT (now()) COMMENT '操作时间',
  `cost_time`      bigint        DEFAULT '0' COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`),
  KEY `idx_oper_log_business_type` (`business_type`),
  KEY `idx_oper_log_oper_time` (`oper_time`),
  KEY `idx_oper_log_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志记录';

-- ---------------------------------------------------------------------
-- 部门树表
-- ---------------------------------------------------------------------
CREATE TABLE `sys_department` (
  `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `parent_id`   bigint       DEFAULT '0' COMMENT '父部门ID（0表示根节点）',
  `dept_name`   varchar(100) NOT NULL COMMENT '部门名称',
  `dept_code`   varchar(50)  DEFAULT NULL COMMENT '部门编码',
  `leader`      varchar(50)  DEFAULT NULL COMMENT '负责人',
  `phone`       varchar(20)  DEFAULT NULL COMMENT '联系电话',
  `email`       varchar(100) DEFAULT NULL COMMENT '邮箱',
  `sort_no`     int          DEFAULT '0' COMMENT '显示顺序',
  `status`      int          DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `deleted`     tinyint      NOT NULL DEFAULT '0' COMMENT '逻辑删除（0正常 1删除）',
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`   bigint       DEFAULT NULL COMMENT '创建人',
  `update_by`   bigint       DEFAULT NULL COMMENT '更新人',
  `remark`      varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_sort_no` (`sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门树表';