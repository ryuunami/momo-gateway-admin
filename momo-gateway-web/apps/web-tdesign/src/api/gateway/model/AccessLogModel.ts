import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 网关访问日志数据模型 (对应后端 AccessLogVo)
 */
export interface AccessLogItem {
  /** 请求时间戳 */
  dataTime?: number;
  /** 用户ID */
  userId?: string;
  /** 用户姓名 */
  userName?: string;
  /** 登录ID */
  loginId?: string;
  /** 机构ID */
  orgId?: string;
  /** 机构代码 */
  orgCode?: string;
  /** 机构名称 */
  orgName?: string;
  /** 角色 */
  roles?: string;
  /** 日志来源ID */
  resourceId?: string;
  /** 客户端ID */
  clientId?: string;
  /** 服务地址 */
  serverAddress?: string;
  /** 原服务地址 */
  serverAddressOrigin?: string;
  /** 访问路径 */
  path?: string;
  /** 请求方法 */
  method?: string;
  /** 请求IP */
  ip?: string;
  /** 客户浏览器 */
  userAgent?: string;
  /** 令牌信息 */
  token?: string;
  /** 响应代码 */
  code?: number;
  /** 响应时长 */
  time?: number;
  /** 请求参数 */
  params?: string;
  /** 响应体长度 */
  rtnLength?: number;
  /** 响应体内容，只有POST/PUT/PATCH时记录 */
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
  /** 是否登录日志 */
  isLogin?: boolean;
}

/**
 * 访问日志查询条件
 */
export type AccessLogParams = {
  userId?: string;
  userName?: string;
  path?: string;
  method?: string;
  code?: number;
};

/**
 * 访问日志分页查询条件
 */
export type AccessLogPageParams = BasicPageParams & AccessLogParams;

/**
 * 单个访问日志返回结构
 */
export type AccessLogContent = {
  content: AccessLogItem;
  meta?: any;
};

/**
 * 访问日志分页返回结构
 */
export type AccessLogPageListModel = BasicFetchResult<AccessLogItem>;
