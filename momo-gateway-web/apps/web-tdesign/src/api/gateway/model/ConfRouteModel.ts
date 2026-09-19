import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 请求头增加数据模型 (对应后端 ServiceRouteHeaderVo)
 */
export interface ServiceRouteHeaderItem {
  /** 业务系统请求头ID */
  serviceRouteHeaderId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 请求头说明 */
  headerDesc?: string;
  /** 请求头键值 */
  headerKey: string;
  /** 请求头值 */
  headerValue: string;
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
 * 请求路径转换数据模型 (对应后端 ServiceRoutePathVo)
 */
export interface ServiceRoutePathItem {
  /** 请求路径转换表ID */
  serviceRoutePathId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 路径位置 */
  pathPosition?: number;
  /** 转换类型 */
  convertType?: string;
  /** 无关联处理方式 */
  processMethodCode?: string;
  /** 无关联处理固定值 */
  processMethodFixedValue?: string;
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
 * 请求参数转换数据模型 (对应后端 ServiceRouteParamVo)
 */
export interface ServiceRouteParamItem {
  /** 请求参数转换ID */
  serviceRouteParamId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 参数名称 */
  paramName?: string;
  /** 转换类型 */
  convertType?: string;
  /** 无关联处理方式 */
  processMethodCode?: string;
  /** 无关联处理固定值 */
  processMethodFixedValue?: string;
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
 * 请求体转换数据模型 (对应后端 ServiceRouteRequestVo)
 */
export interface ServiceRouteRequestItem {
  /** 请求体转换ID */
  serviceRouteRequestId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 转换路径 */
  convertPath?: string;
  /** 转换类型 */
  convertType?: string;
  /** 无关联处理方式 */
  processMethodCode?: string;
  /** 无关联处理固定值 */
  processMethodFixedValue?: string;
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
 * 响应信息转换数据模型 (对应后端 ServiceRouteResponseVo)
 */
export interface ServiceRouteResponseItem {
  /** 响应体转换ID */
  serviceRouteResponseId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 转换路径 */
  convertPath?: string;
  /** 转换类型 */
  convertType?: string;
  /** 无关联处理方式 */
  processMethodCode?: string;
  /** 无关联处理固定值 */
  processMethodFixedValue?: string;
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
 * 业务系统接口数据过滤数据模型 (对应后端 ServiceRouteFilterVo)
 */
export interface ServiceRouteFilterItem {
  /** 业务系统数据过滤ID */
  serviceRouteFilterId?: string;
  /** 业务系统接口ID */
  serviceRouteId?: string;
  /** 请求头 */
  filterHeader?: string;
  /** 过滤位置 */
  filterPosition?: string;
  /** 过滤类型 */
  filterType?: string;
  /** 过滤路径 */
  filterPath?: string;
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
 * 业务系统服务路由数据模型 (对应后端 ServiceRouteVo)
 */
export interface ServiceRouteItem {
  /** 服务路由ID */
  serviceRouteId?: string;
  /** 服务ID */
  serviceId: string;
  /** 服务名称 */
  serviceName?: string;
  /** 服务路径/基础路径 */
  baseUrl?: string;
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
  /** 请求头转换信息 */
  headers?: ServiceRouteHeaderItem[];
  /** 请求路径转换信息 */
  paths?: ServiceRoutePathItem[];
  /** 请求参数转换信息 */
  params?: ServiceRouteParamItem[];
  /** 请求体转换信息 */
  requests?: ServiceRouteRequestItem[];
  /** 响应体转换信息 */
  responses?: ServiceRouteResponseItem[];
  /** 过滤信息 */
  filters?: ServiceRouteFilterItem[];
}

/**
 * 业务系统服务路由查询条件 (对应后端 ServiceRouteSearch)
 */
export type ServiceRouteParams = {
  /** 服务ID */
  serviceId?: string;
  /** 路由名称 */
  routeName?: string;
};

/**
 * 业务系统服务路由分页查询条件 (对应后端 ServiceRoutePageSearch)
 */
export type ServiceRoutePageParams = BasicPageParams & {
  /** 服务ID */
  serviceId?: string;
  /** 路由名称 */
  routeName?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** 请求路径 */
  requestPath?: string;
};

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

/**
 * 请求头返回结构
 */
export type ServiceRouteHeaderContent = {
  content: ServiceRouteHeaderItem;
  meta?: any;
};

export type ServiceRouteHeaderContentList = {
  content: ServiceRouteHeaderItem[];
  meta?: any;
};

/**
 * 请求路径返回结构
 */
export type ServiceRoutePathContent = {
  content: ServiceRoutePathItem;
  meta?: any;
};

export type ServiceRoutePathContentList = {
  content: ServiceRoutePathItem[];
  meta?: any;
};

/**
 * 请求参数返回结构
 */
export type ServiceRouteParamContent = {
  content: ServiceRouteParamItem;
  meta?: any;
};

export type ServiceRouteParamContentList = {
  content: ServiceRouteParamItem[];
  meta?: any;
};

/**
 * 请求体返回结构
 */
export type ServiceRouteRequestContent = {
  content: ServiceRouteRequestItem;
  meta?: any;
};

export type ServiceRouteRequestContentList = {
  content: ServiceRouteRequestItem[];
  meta?: any;
};

/**
 * 响应体返回结构
 */
export type ServiceRouteResponseContent = {
  content: ServiceRouteResponseItem;
  meta?: any;
};

export type ServiceRouteResponseContentList = {
  content: ServiceRouteResponseItem[];
  meta?: any;
};

/**
 * 过滤信息返回结构
 */
export type ServiceRouteFilterContent = {
  content: ServiceRouteFilterItem;
  meta?: any;
};

export type ServiceRouteFilterContentList = {
  content: ServiceRouteFilterItem[];
  meta?: any;
};
