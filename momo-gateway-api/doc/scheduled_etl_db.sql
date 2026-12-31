/*
 Navicat Premium Dump SQL

 Source Server         : 8.140.231.75
 Source Server Type    : MySQL
 Source Server Version : 80405 (8.4.5)
 Source Host           : 8.140.231.75:53666
 Source Schema         : momo_gateway

 Target Server Type    : MySQL
 Target Server Version : 80405 (8.4.5)
 File Encoding         : 65001

 Date: 18/10/2026 22:43:14
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for scheduled_etl_db
-- ----------------------------
DROP TABLE IF EXISTS `scheduled_etl_db`;
CREATE TABLE `scheduled_etl_db`  (
  `convert_db_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '数据库id',
  `db_describe` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库描述',
  `db_type` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库类型',
  `db_ip` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库IP地址',
  `db_port` int NULL DEFAULT NULL COMMENT '数据库端口',
  `db_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库名称',
  `db_driver` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库驱动',
  `db_url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库连接串',
  `db_user` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库登录名',
  `db_password` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据库密码',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `operate_user` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人',
  PRIMARY KEY (`convert_db_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '数据etl用数据库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for scheduled_etl_sql
-- ----------------------------
DROP TABLE IF EXISTS `scheduled_etl_sql`;
CREATE TABLE `scheduled_etl_sql`  (
  `convert_sql_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT 'sql转换ID',
  `convert_sql_name` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT 'sql转换名称',
  `source_db` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '源数据库',
  `source_sql` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '源数据库sql',
  `target_db` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '目标数据库',
  `target_table` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '目标表',
  `key_columns` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '主键字段，多个逗号分隔',
  `target_columns` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '写入字段，多个逗号分隔',
  `pre_sql` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '写入前执行的sql',
  `post_sql` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '写入后执行的sql',
  `write_mode` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT 'append(附加写入)/overwrite(全覆盖)/upset(更新写入，key冲突不会报错)/delete_upset(删除不存在的，在更新写入)',
  `group_id` int NULL DEFAULT NULL COMMENT '分组，大于等于1的数组，用于分组调度',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `operate_user` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人',
  PRIMARY KEY (`convert_sql_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '数据etl用sql' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for scheduled_task_code
-- ----------------------------
DROP TABLE IF EXISTS `scheduled_task_code`;
CREATE TABLE `scheduled_task_code`  (
  `scheduled_task_code` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '任务代码',
  `scheduled_task_name` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '任务名称',
  `enable` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '是否启用',
  PRIMARY KEY (`scheduled_task_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '任务代码表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for scheduled_tasks
-- ----------------------------
DROP TABLE IF EXISTS `scheduled_tasks`;
CREATE TABLE `scheduled_tasks`  (
  `task_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `task_instance` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `task_data` blob NULL,
  `execution_time` datetime(6) NOT NULL,
  `picked` tinyint(1) NOT NULL,
  `picked_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `last_success` datetime(6) NULL DEFAULT NULL,
  `last_failure` datetime(6) NULL DEFAULT NULL,
  `consecutive_failures` int NULL DEFAULT NULL,
  `last_heartbeat` datetime(6) NULL DEFAULT NULL,
  `version` bigint NOT NULL,
  `priority` smallint NULL DEFAULT NULL,
  PRIMARY KEY (`task_name`, `task_instance`) USING BTREE,
  INDEX `execution_time_idx`(`execution_time` ASC) USING BTREE,
  INDEX `last_heartbeat_idx`(`last_heartbeat` ASC) USING BTREE,
  INDEX `priority_execution_time_idx`(`priority` DESC, `execution_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '任务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for scheduled_tasks_log
-- ----------------------------
DROP TABLE IF EXISTS `scheduled_tasks_log`;
CREATE TABLE `scheduled_tasks_log`  (
  `log_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '日志流水号 (推荐 UUID 或 BIGINT AUTO_INCREMENT)',
  `task_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务名称',
  `task_instance` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '实例 ID (对应项目的 groupId)',
  `task_instance_name` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '实例名称',
  `job_param` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '本次运行的任务执行参数 (Spark 命令行参数)',
  `execution_time` datetime NOT NULL COMMENT '预计触发时间',
  `start_time` datetime NOT NULL COMMENT '实际开始时间',
  `end_time` datetime NOT NULL COMMENT '实际结束时间',
  `duration_ms` bigint NOT NULL COMMENT '执行耗时(毫秒)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '状态 (SUCCESS, FAILED)',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '失败时的异常堆栈信息',
  `created_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_task_log_name`(`task_name` ASC) USING BTREE,
  INDEX `idx_task_log_created`(`created_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'db-scheduler 定时任务执行日志表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
