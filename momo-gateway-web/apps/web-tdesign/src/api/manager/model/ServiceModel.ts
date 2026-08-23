import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 业务系统服务数据模型
 */
export interface ServiceItem {
  /** 服务ID */
  serviceId?: string;
  /** 服务名称 */
  serviceName: string;
  /** 基础路径 */
  baseUrl: string;
  /** 权限模式：01-远程调用，02-固定值，03-私钥生产，99或null为不处理 */
  permissionMode?: string;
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
 * 业务系统服务查询条件
 */
export type ServiceParams = {
  /** 服务名称 */
  serviceName?: string;
};

/**
 * 业务系统服务分页查询条件
 */
export type ServicePageParams = BasicPageParams & ServiceParams;

/**
 * 单个服务返回结构
 */
export type ServiceContent = {
  content: ServiceItem;
  meta?: any;
};

/**
 * 服务列表返回结构
 */
export type ServiceContentList = {
  content: ServiceItem[];
  meta?: any;
};

/**
 * 服务分页返回结构
 */
export type ServicePageListModel = BasicFetchResult<ServiceItem>;