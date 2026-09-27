CREATE DATABASE IF NOT EXISTS `momo_log` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `momo_log`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 访问日志表 (log_access)
-- ----------------------------
DROP TABLE IF EXISTS `log_access`;
CREATE TABLE `log_access` (
  `access_log_id` varchar(64) NOT NULL COMMENT '日志ID',
  `data_time` datetime(3) NOT NULL COMMENT '请求时间',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(100) DEFAULT '' COMMENT '用户姓名',
  `login_id` varchar(100) DEFAULT '' COMMENT '登录ID',
  `org_id` varchar(64) DEFAULT '' COMMENT '机构ID',
  `org_code` varchar(100) DEFAULT '' COMMENT '机构代码',
  `org_name` varchar(200) DEFAULT '' COMMENT '机构名称',
  `roles` varchar(1000) DEFAULT '' COMMENT '角色',
  `client_id` varchar(100) DEFAULT '' COMMENT '客户端ID',
  `server_address` varchar(200) DEFAULT '' COMMENT '服务地址',
  `path` varchar(500) DEFAULT '' COMMENT '访问路径',
  `method` varchar(10) DEFAULT '' COMMENT '请求方法',
  `ip` varchar(100) DEFAULT '' COMMENT '请求IP',
  `user_agent` varchar(1000) DEFAULT '' COMMENT '客户浏览器',
  `token` text COMMENT '令牌信息',
  `code` int unsigned DEFAULT 0 COMMENT '响应代码',
  `time` bigint unsigned DEFAULT 0 COMMENT '响应时长(ms)',
  `params` text COMMENT '请求参数',
  `rtn_length` int unsigned DEFAULT 0 COMMENT '响应体长度',
  `rtn_body` mediumtext COMMENT '响应体',
  `body` mediumtext COMMENT '请求体',
  `token_replace` text COMMENT '转换令牌',
  `header_modify` text COMMENT '请求头修改信息',
  `path_modify` varchar(500) DEFAULT '' COMMENT '请求路径修改',
  `param_modify` text COMMENT '请求参数修改',
  `body_modify` mediumtext COMMENT '请求体修改',
  `receive_time` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '接收时间',
  PRIMARY KEY (`access_log_id`),
  KEY `idx_data_time` (`data_time`),
  KEY `idx_org_client_time` (`org_code`, `client_id`, `data_time`),
  KEY `idx_login_id_time` (`login_id`, `data_time`),
  KEY `idx_path` (`path`(191))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '网关访问日志表';

-- ----------------------------
-- 2. 登录日志表 (log_login)
-- ----------------------------
DROP TABLE IF EXISTS `log_login`;
CREATE TABLE `log_login` (
  `login_log_id` varchar(64) NOT NULL COMMENT '日志ID',
  `data_time` datetime(3) NOT NULL COMMENT '请求时间',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(100) DEFAULT '' COMMENT '用户姓名',
  `login_id` varchar(100) DEFAULT '' COMMENT '登录ID',
  `org_id` varchar(64) DEFAULT '' COMMENT '机构ID',
  `org_code` varchar(100) DEFAULT '' COMMENT '机构代码',
  `org_name` varchar(200) DEFAULT '' COMMENT '机构名称',
  `roles` varchar(1000) DEFAULT '' COMMENT '角色',
  `client_id` varchar(100) DEFAULT '' COMMENT '客户端ID',
  `server_address` varchar(200) DEFAULT '' COMMENT '服务地址',
  `path` varchar(500) DEFAULT '' COMMENT '访问路径',
  `method` varchar(10) DEFAULT '' COMMENT '请求方法',
  `ip` varchar(100) DEFAULT '' COMMENT '请求IP',
  `user_agent` varchar(1000) DEFAULT '' COMMENT '客户浏览器/设备',
  `token` text COMMENT '令牌信息',
  `code` int unsigned DEFAULT 0 COMMENT '响应代码',
  `time` bigint unsigned DEFAULT 0 COMMENT '响应时长(ms)',
  `receive_time` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '接收时间',
  PRIMARY KEY (`login_log_id`),
  KEY `idx_data_time` (`data_time`),
  KEY `idx_org_client_time` (`org_code`, `client_id`, `data_time`),
  KEY `idx_login_id_time` (`login_id`, `data_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '网关登录日志表';
