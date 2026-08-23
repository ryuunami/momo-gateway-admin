import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 业务系统服务路由数据模型
 */
export interface ServiceRouteItem {
  /** 服务路由ID */
  serviceRouteId?: string;
  /** 服务ID */
  serviceId: string;
  /** 路由名称 */
  routeName: string;
  /** 路由说明 */
  routeNote?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** 请求地址 */
  requestHost?: string;
  /** 请求路径 */
  requestPath?: string;
  /** 请求头 */
  requestHeader?: string;
  /** 允许无权限访问 */
  allowUnauthorized?: string;
  /** 去除前缀 */
  stripPrefix?: number;
  /** 重写地址，格式/red/?(?<segment>.*), /${segment} */
  rewriteUrl?: string;
  /** 限流解析器 */
  limiterResolver?: string;
  /** 每秒补充令牌数 */
  limiterReplenishRate?: number;
  /** 令牌桶大小 */
  limiterBurstCapacity?: number;
  /** 每次访问消耗令牌数 */
  limiterRequestedTokens?: number;
  /** 限流客户端，只有针对客户端限流时使用 */
  limiterClients?: string;
  /** 序号 */
  orderNum?: number;
  /** 是否启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
}

/**
 * 业务系统服务路由查询条件
 */
export type ServiceRouteParams = {
  /** 服务ID */
  serviceId?: string;
  /** 路由名称 */
  routeName?: string;
};

/**
 * 业务系统服务路由分页查询条件
 */
export type ServiceRoutePageParams = BasicPageParams & ServiceRouteParams;

/**
 * 单个服务路由返回结构
 */
export type ServiceRouteContent = {
  content: ServiceRouteItem;
  meta?: any;
};

/**
 * 服务路由列表返回结构
 */
export type ServiceRouteContentList = {
  content: ServiceRouteItem[];
  meta?: any;
};

/**
 * 服务路由分页返回结构
 */
export type ServiceRoutePageListModel = BasicFetchResult<ServiceRouteItem>;