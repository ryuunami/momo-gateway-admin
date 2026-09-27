-- 创建数据库（若需要可手动执行）
-- CREATE DATABASE momo_log;

-- ----------------------------
-- 1. 访问日志表 (log_access)
-- ----------------------------
DROP TABLE IF EXISTS log_access;
CREATE TABLE log_access (
    access_log_id   VARCHAR(64) NOT NULL,
    data_time       TIMESTAMP(3) NOT NULL,
    user_id         VARCHAR(64) DEFAULT '',
    user_name       VARCHAR(100) DEFAULT '',
    login_id        VARCHAR(100) DEFAULT '',
    org_id          VARCHAR(64) DEFAULT '',
    org_code        VARCHAR(100) DEFAULT '',
    org_name        VARCHAR(200) DEFAULT '',
    roles           VARCHAR(1000) DEFAULT '',
    client_id       VARCHAR(100) DEFAULT '',
    server_address  VARCHAR(200) DEFAULT '',
    path            VARCHAR(500) DEFAULT '',
    method          VARCHAR(10) DEFAULT '',
    ip              VARCHAR(100) DEFAULT '',
    user_agent      VARCHAR(1000) DEFAULT '',
    token           TEXT DEFAULT '',
    code            INT DEFAULT 0,
    time            BIGINT DEFAULT 0,
    params          TEXT DEFAULT '',
    rtn_length      INT DEFAULT 0,
    rtn_body        TEXT DEFAULT '',
    body            TEXT DEFAULT '',
    token_replace   TEXT DEFAULT '',
    header_modify   TEXT DEFAULT '',
    path_modify     VARCHAR(500) DEFAULT '',
    param_modify    TEXT DEFAULT '',
    body_modify     TEXT DEFAULT '',
    receive_time    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (access_log_id)
);

COMMENT ON TABLE log_access IS '网关访问日志表';
COMMENT ON COLUMN log_access.access_log_id IS '日志ID';
COMMENT ON COLUMN log_access.data_time IS '请求时间';
COMMENT ON COLUMN log_access.user_id IS '用户ID';
COMMENT ON COLUMN log_access.user_name IS '用户姓名';
COMMENT ON COLUMN log_access.login_id IS '登录ID';
COMMENT ON COLUMN log_access.org_id IS '机构ID';
COMMENT ON COLUMN log_access.org_code IS '机构代码';
COMMENT ON COLUMN log_access.org_name IS '机构名称';
COMMENT ON COLUMN log_access.roles IS '角色';
COMMENT ON COLUMN log_access.client_id IS '客户端ID';
COMMENT ON COLUMN log_access.server_address IS '服务地址';
COMMENT ON COLUMN log_access.path IS '访问路径';
COMMENT ON COLUMN log_access.method IS '请求方法';
COMMENT ON COLUMN log_access.ip IS '请求IP';
COMMENT ON COLUMN log_access.user_agent IS '客户浏览器';
COMMENT ON COLUMN log_access.token IS '令牌信息';
COMMENT ON COLUMN log_access.code IS '响应代码';
COMMENT ON COLUMN log_access.time IS '响应时长(ms)';
COMMENT ON COLUMN log_access.params IS '请求参数';
COMMENT ON COLUMN log_access.rtn_length IS '响应体长度';
COMMENT ON COLUMN log_access.rtn_body IS '响应体';
COMMENT ON COLUMN log_access.body IS '请求体';
COMMENT ON COLUMN log_access.token_replace IS '转换令牌';
COMMENT ON COLUMN log_access.header_modify IS '请求头修改信息';
COMMENT ON COLUMN log_access.path_modify IS '请求路径修改';
COMMENT ON COLUMN log_access.param_modify IS '请求参数修改';
COMMENT ON COLUMN log_access.body_modify IS '请求体修改';
COMMENT ON COLUMN log_access.receive_time IS '接收时间';

CREATE INDEX IF NOT EXISTS idx_log_access_data_time ON log_access (data_time);
CREATE INDEX IF NOT EXISTS idx_log_access_org_client_time ON log_access (org_code, client_id, data_time);
CREATE INDEX IF NOT EXISTS idx_log_access_login_id_time ON log_access (login_id, data_time);
CREATE INDEX IF NOT EXISTS idx_log_access_path ON log_access (path);

-- ----------------------------
-- 2. 登录日志表 (log_login)
-- ----------------------------
DROP TABLE IF EXISTS log_login;
CREATE TABLE log_login (
    login_log_id    VARCHAR(64) NOT NULL,
    data_time       TIMESTAMP(3) NOT NULL,
    user_id         VARCHAR(64) DEFAULT '',
    user_name       VARCHAR(100) DEFAULT '',
    login_id        VARCHAR(100) DEFAULT '',
    org_id          VARCHAR(64) DEFAULT '',
    org_code        VARCHAR(100) DEFAULT '',
    org_name        VARCHAR(200) DEFAULT '',
    roles           VARCHAR(1000) DEFAULT '',
    client_id       VARCHAR(100) DEFAULT '',
    server_address  VARCHAR(200) DEFAULT '',
    path            VARCHAR(500) DEFAULT '',
    method          VARCHAR(10) DEFAULT '',
    ip              VARCHAR(100) DEFAULT '',
    user_agent      VARCHAR(1000) DEFAULT '',
    token           TEXT DEFAULT '',
    code            INT DEFAULT 0,
    time            BIGINT DEFAULT 0,
    receive_time    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (login_log_id)
);

COMMENT ON TABLE log_login IS '网关登录日志表';
COMMENT ON COLUMN log_login.login_log_id IS '日志ID';
COMMENT ON COLUMN log_login.data_time IS '请求时间';
COMMENT ON COLUMN log_login.user_id IS '用户ID';
COMMENT ON COLUMN log_login.user_name IS '用户姓名';
COMMENT ON COLUMN log_login.login_id IS '登录ID';
COMMENT ON COLUMN log_login.org_id IS '机构ID';
COMMENT ON COLUMN log_login.org_code IS '机构代码';
COMMENT ON COLUMN log_login.org_name IS '机构名称';
COMMENT ON COLUMN log_login.roles IS '角色';
COMMENT ON COLUMN log_login.client_id IS '客户端ID';
COMMENT ON COLUMN log_login.server_address IS '服务地址';
COMMENT ON COLUMN log_login.path IS '访问路径';
COMMENT ON COLUMN log_login.method IS '请求方法';
COMMENT ON COLUMN log_login.ip IS '请求IP';
COMMENT ON COLUMN log_login.user_agent IS '客户浏览器/设备';
COMMENT ON COLUMN log_login.token IS '令牌信息';
COMMENT ON COLUMN log_login.code IS '响应代码';
COMMENT ON COLUMN log_login.time IS '响应时长(ms)';
COMMENT ON COLUMN log_login.receive_time IS '接收时间';

CREATE INDEX IF NOT EXISTS idx_log_login_data_time ON log_login (data_time);
CREATE INDEX IF NOT EXISTS idx_log_login_org_client_time ON log_login (org_code, client_id, data_time);
CREATE INDEX IF NOT EXISTS idx_log_login_login_id_time ON log_login (login_id, data_time);
