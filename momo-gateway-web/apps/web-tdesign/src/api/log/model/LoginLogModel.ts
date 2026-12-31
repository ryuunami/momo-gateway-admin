import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 网关登录日志数据模型 (对应后端 LoginLogVo)
 */
export interface LoginLogItem {
  /** 登录日志ID */
  loginLogId?: string;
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
  /** 请求方法 (GET, POST等) */
  method?: string;
  /** 请求IP */
  ip?: string;
  /** 客户浏览器/设备 User-Agent */
  userAgent?: string;
  /** 令牌信息 */
  token?: string;
  /** 响应代码 */
  code?: number;
  /** 响应时长 (毫秒) */
  time?: number;
  /** 请求日志接收时间 (yyyy-MM-dd HH:mm:ss) */
  receiveTime?: string;
}

/** 别名兼容后端类名 */
export type LoginLogVo = LoginLogItem;

/**
 * 登录日志查询条件 (对应后端 LoginLogSearch)
 */
export interface LoginLogSearchParams {
  /** 客户端ID */
  clientId?: string;
  /** 登录账号 / 名称 */
  loginId?: string;
  /** 机构代码 */
  orgCode?: string;
  /** 开始时间，yyyy-MM-dd HH:mm:ss形式 */
  start?: string;
  /** 结束时间，yyyy-MM-dd HH:mm:ss形式 */
  end?: string;
}

/**
 * 登录日志分页查询参数
 */
export type LoginLogPageParams = BasicPageParams &
  LoginLogSearchParams & {
    /** 页编号，从1开始 (兼容后端 PageParameter.number) */
    number?: number;
    /** 页大小 (兼容后端 PageParameter.size) */
    size?: number;
  };

/** 别名兼容后端类名 */
export type LoginLogSearch = LoginLogPageParams;

/**
 * 登录日志分页返回结构
 */
export type LoginLogPageListModel = BasicFetchResult<LoginLogItem>;
