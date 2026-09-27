CREATE DATABASE IF NOT EXISTS momo_log;
USE momo_log;

-- 1. 访问日志表
CREATE TABLE IF NOT EXISTS log_access
(
    access_log_id   String                         DEFAULT generateUUIDv4() COMMENT '日志ID',
    data_time       DateTime64(3, 'Asia/Shanghai')                          COMMENT '请求时间',
    user_id         String                         DEFAULT ''               COMMENT '用户ID',
    user_name       String                         DEFAULT ''               COMMENT '用户姓名',
    login_id        String                         DEFAULT ''               COMMENT '登录ID',
    org_id          String                         DEFAULT ''               COMMENT '机构ID',
    org_code        String                         DEFAULT ''               COMMENT '机构代码',
    org_name        String                         DEFAULT ''               COMMENT '机构名称',
    roles           String                         DEFAULT ''               COMMENT '角色',
    client_id       String                         DEFAULT ''               COMMENT '客户端ID',
    server_address  String                         DEFAULT ''               COMMENT '服务地址',
    path            String                         DEFAULT ''               COMMENT '访问路径',
    method          LowCardinality(String)         DEFAULT ''               COMMENT '请求方法',
    ip              String                         DEFAULT ''               COMMENT '请求IP',
    user_agent      String                         DEFAULT ''               COMMENT '客户浏览器',
    token           String                         DEFAULT ''               COMMENT '令牌信息',
    code            UInt16                         DEFAULT 0                COMMENT '响应代码',
    time            UInt32                         DEFAULT 0                COMMENT '响应时长(ms)',
    params          String                         DEFAULT ''               COMMENT '请求参数',
    rtn_length      UInt32                         DEFAULT 0                COMMENT '响应体长度',
    rtn_body        String                         DEFAULT ''               COMMENT '响应体',
    body            String                         DEFAULT ''               COMMENT '请求体',
    token_replace   String                         DEFAULT ''               COMMENT '转换令牌',
    header_modify   String                         DEFAULT ''               COMMENT '请求头修改信息',
    path_modify     String                         DEFAULT ''               COMMENT '请求路径修改',
    param_modify    String                         DEFAULT ''               COMMENT '请求参数修改',
    body_modify     String                         DEFAULT ''               COMMENT '请求体修改',
    receive_time    DateTime64(3, 'Asia/Shanghai') DEFAULT now64(3)         COMMENT '接收时间'
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(data_time)
ORDER BY (org_code, client_id, path, login_id, method, data_time, access_log_id)
TTL data_time + INTERVAL 60 DAY;

-- 2. 登录日志表
CREATE TABLE IF NOT EXISTS log_login
(
    login_log_id    String                         DEFAULT generateUUIDv4() COMMENT '日志ID',
    data_time       DateTime64(3, 'Asia/Shanghai')                          COMMENT '请求时间',
    user_id         String                         DEFAULT ''               COMMENT '用户ID',
    user_name       String                         DEFAULT ''               COMMENT '用户姓名',
    login_id        String                         DEFAULT ''               COMMENT '登录ID',
    org_id          String                         DEFAULT ''               COMMENT '机构ID',
    org_code        String                         DEFAULT ''               COMMENT '机构代码',
    org_name        String                         DEFAULT ''               COMMENT '机构名称',
    roles           String                         DEFAULT ''               COMMENT '角色',
    client_id       String                         DEFAULT ''               COMMENT '客户端ID',
    server_address  String                         DEFAULT ''               COMMENT '服务地址',
    path            String                         DEFAULT ''               COMMENT '访问路径',
    method          LowCardinality(String)         DEFAULT ''               COMMENT '请求方法',
    ip              String                         DEFAULT ''               COMMENT '请求IP',
    user_agent      String                         DEFAULT ''               COMMENT '客户浏览器/设备',
    token           String                         DEFAULT ''               COMMENT '令牌信息',
    code            UInt16                         DEFAULT 0                COMMENT '响应代码',
    time            UInt32                         DEFAULT 0                COMMENT '响应时长(ms)',
    receive_time    DateTime64(3, 'Asia/Shanghai') DEFAULT now64(3)         COMMENT '接收时间'
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(data_time)
ORDER BY (org_code, client_id, login_id, data_time, login_log_id)
TTL data_time + INTERVAL 60 DAY;