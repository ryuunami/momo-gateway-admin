import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 业务服务令牌信息数据模型 (对应后端 PermissionTokenVo)
 */
export interface PermissionTokenItem {
  /** 业务系统令牌信息ID */
  permissionTokenId?: string;
  /** 业务系统ID */
  serviceId?: string;
  /** 用户ID(为空沿用原令牌信息) */
  userId?: string;
  /** 登录ID(为空沿用原令牌信息) */
  loginId?: string;
  /** 用户姓名(为空沿用原令牌信息) */
  userName?: string;
  /** 机构ID(为空沿用原令牌信息) */
  orgId?: string;
  /** 机构代码(为空沿用原令牌信息) */
  orgCode?: string;
  /** 机构名称(为空沿用原令牌信息) */
  orgName?: string;
  /** 角色(多个逗号分割，为空沿用原令牌信息) */
  roles?: string;
  /** 客户端ID(为空沿用原令牌信息) */
  clientId?: string;
  /** 访问范围(多个逗号分割，为空沿用原令牌信息) */
  scope?: string;
  /** token有效期，大于10分钟 */
  tokenLiveMinute?: number;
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
 * 业务服务数据模型 (对应后端 ServiceVo)
 */
export interface ServiceItem {
  /** 服务ID */
  serviceId?: string;
  /** 服务名称 */
  serviceName: string;
  /** 基础路径 */
  baseUrl: string;
  /** 权限模式，01远程调用（curl），02固定值，03私钥生产(oauth模块私钥),99或null为不处理 */
  permissionMode?: string;
  /** 权限远程调用（curl） */
  permissionCurl?: string;
  /** 权限固定值，header中，key,value形式 */
  permissionFix?: string;
  /** 是否启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
  /** 业务服务令牌配置 */
  permissionTokenVo?: PermissionTokenItem;
}

/**
 * 业务服务查询条件 (对应后端 ServiceSearch)
 */
export type ServiceParams = {
  /** 服务名称 */
  serviceName?: string;
};

/**
 * 业务服务分页查询条件 (对应后端 ServicePageSearch)
 */
export type ServicePageParams = BasicPageParams & {
  /** 服务名称 */
  serviceName?: string;
  /** 基础路径 */
  baseUrl?: string;
};

/**
 * 单个业务服务返回结构
 */
export type ServiceContent = {
  content: ServiceItem;
  meta?: any;
};

/**
 * 业务服务列表返回结构
 */
export type ServiceContentList = {
  content: ServiceItem[];
  meta?: any;
};

/**
 * 业务服务分页返回结构
 */
export type ServicePageListModel = BasicFetchResult<ServiceItem>;

/**
 * 单个令牌返回结构
 */
export type PermissionTokenContent = {
  content: PermissionTokenItem;
  meta?: any;
};
