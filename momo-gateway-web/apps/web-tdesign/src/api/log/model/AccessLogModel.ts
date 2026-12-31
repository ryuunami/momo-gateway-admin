import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 网关访问日志数据模型 (对应后端 AccessLogVo)
 */
export interface AccessLogItem {
  /** 请求日志ID */
  accessLogId?: string;
  /** 请求时间 (yyyy-MM-dd HH:mm:ss) */
  dataTime?: string;
  /** 用户ID */
  userId?: string;
  /** 用户姓名 */
  userName?: string;
  /** 登录ID / 账号 */
  loginId?: string;
  /** 机构ID */
  orgId?: string;
  /** 机构代码 */
  orgCode?: string;
  /** 机构名称 */
  orgName?: string;
  /** 角色 (多个逗号分割) */
  roles?: string;
  /** 客户端ID */
  clientId?: string;
  /** 服务地址 */
  serverAddress?: string;
  /** 访问路径 */
  path?: string;
  /** 请求方法 (GET, POST, PUT, DELETE等) */
  method?: string;
  /** 请求IP */
  ip?: string;
  /** 浏览器 / User-Agent */
  userAgent?: string;
  /** 令牌信息 */
  token?: string;
  /** 响应状态码 */
  code?: number;
  /** 响应时长 (毫秒) */
  time?: number;
  /** 请求参数 */
  params?: string;
  /** 响应体长度 */
  rtnLength?: number;
  /** 响应体内容 */
  rtnBody?: string;
  /** 请求体 */
  body?: string;
  /** 转换令牌 */
  tokenReplace?: string;
  /** 请求头修改信息 */
  headerModify?: string;
  /** 请求路径修改 */
  pathModify?: string;
  /** 请求参数修改 */
  paramModify?: string;
  /** 请求体修改 */
  bodyModify?: string;
  /** 请求日志接收时间 (yyyy-MM-dd HH:mm:ss) */
  receiveTime?: string;
}

/** 别名兼容后端类名 */
export type AccessLogVo = AccessLogItem;

/**
 * 访问日志查询条件 (对应后端 AccessLogSearch)
 */
export interface AccessLogSearchParams {
  /** 客户端ID */
  clientId?: string;
  /** 访问路径 */
  path?: string;
  /** 登录账号 / 名称 */
  loginId?: string;
  /** 机构代码 */
  orgCode?: string;
  /** 请求方式 (GET, POST等) */
  method?: string;
  /** 开始时间，yyyy-MM-dd HH:mm:ss形式 */
  start?: string;
  /** 结束时间，yyyy-MM-dd HH:mm:ss形式 */
  end?: string;
}

/**
 * 访问日志分页查询参数
 */
export type AccessLogPageParams = BasicPageParams &
  AccessLogSearchParams & {
    /** 页编号，从1开始 (兼容后端 PageParameter.number) */
    number?: number;
    /** 页大小 (兼容后端 PageParameter.size) */
    size?: number;
  };

/** 别名兼容后端类名 */
export type AccessLogSearch = AccessLogPageParams;

/**
 * 访问日志分页返回结构
 */
export type AccessLogPageListModel = BasicFetchResult<AccessLogItem>;
