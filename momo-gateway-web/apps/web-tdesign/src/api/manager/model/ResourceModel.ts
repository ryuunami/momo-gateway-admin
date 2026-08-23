import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 系统资源数据模型
 */
export interface ResourceItem {
  /** 资源ID */
  resourceId?: string;
  /** 资源名称 */
  resourceName: string;
  /** 资源类型：MENU, BUTTON, API */
  resourceType: string;
  /** 资源地址、标识 */
  resourceUri?: string;
  /** 资源描述 */
  resourceNote?: string;
  /** 资源图标 */
  resourceIcon?: string;
  /** 排序号 */
  orderNum?: number;
  /** 父级资源ID */
  parentId?: string;
  /** 客户端ID */
  clientId?: string;
  /** 是否启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作用户 */
  operateUser?: string;
}

/**
 * 资源查询条件
 */
export type ResourceParams = {
  /** 资源名称 */
  resourceName?: string;
  /** 父级资源ID */
  parentId?: number | string;
  /** 客户端ID */
  clientId?: number | string;
};

/**
 * 资源分页查询条件
 */
export type ResourcePageParams = BasicPageParams & ResourceParams;

/**
 * 单个资源返回结构
 */
export type ResourceContent = {
  content: ResourceItem;
  meta?: any;
};

/**
 * 资源列表返回结构
 */
export type ResourceContentList = {
  content: ResourceItem[];
  meta?: any;
};

/**
 * 资源分页返回结构
 */
export type ResourcePageListModel = BasicFetchResult<ResourceItem>;

/**
 * 资源树节点
 */
export type ResourceTreeNode = {
  children?: ResourceTreeNode[];
  id: string;
  label: string;
  pid?: string;
};

/**
 * 资源树返回结构
 */
export type ResourceTreeContent = {
  content: ResourceTreeNode[];
  meta?: any;
};

