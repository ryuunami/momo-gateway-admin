import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 过滤关联关系数据模型 (对应后端 FilterRelationVo)
 */
export interface FilterRelationItem {
  /** 过滤关联ID */
  filterRelationId?: string;
  /** 过滤ID */
  filterId?: string;
  /** 关联ID */
  relationId: string;
  /** 关联信息描述 */
  relationDesc?: string;
}

/**
 * 过滤配置数据模型 (对应后端 FilterVo)
 */
export interface FilterItem {
  /** 过滤ID */
  filterId?: string;
  /** 机构ID */
  orgId: string;
  /** 过滤类型（code_de_filter_type） */
  filterType: string;
  /** 是否启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
  /** 过滤关联关系列表 */
  relations?: FilterRelationItem[];
}

/**
 * 机构关联信息批量修改参数 (对应后端 FilterRelationOrgVo)
 */
export interface FilterRelationOrgParams {
  /** 机构ID */
  orgId: string;
  /** 过滤类型（code_de_filter_type） */
  filterType: string;
  /** 关联ID列表 */
  relationIds: string[];
}

/**
 * 过滤配置查询条件 (对应后端 FilterPageSearch 基础条件)
 */
export type FilterParams = {
  /** 机构ID */
  orgId?: string;
  /** 过滤类型 */
  filterType?: string;
  /** 是否启用 */
  enable?: string;
};

/**
 * 过滤配置分页查询条件 (对应后端 FilterPageSearch)
 */
export type FilterPageParams = BasicPageParams & FilterParams;

/**
 * 机构关联信息查询条件 (对应后端 FilterRelationPageSearch 基础条件)
 */
export type FilterRelationParams = {
  /** 机构ID */
  orgId?: string;
  /** 过滤类型 */
  filterType?: string;
  /** 关联ID */
  relationId?: string;
  /** 关联信息描述 */
  relationDesc?: string;
};

/**
 * 机构关联信息分页查询条件 (对应后端 FilterRelationPageSearch)
 */
export type FilterRelationPageParams = BasicPageParams & FilterRelationParams;

/**
 * 单个过滤配置返回结构
 */
export type FilterContent = {
  content: FilterItem;
  meta?: any;
};

/**
 * 过滤配置列表返回结构
 */
export type FilterContentList = {
  content: FilterItem[];
  meta?: any;
};

/**
 * 过滤配置分页返回结构
 */
export type FilterPageListModel = BasicFetchResult<FilterItem>;

/**
 * 过滤关联关系分页返回结构
 */
export type FilterRelationPageListModel = BasicFetchResult<FilterRelationItem>;

/**
 * 关联信息单个返回结构
 */
export type FilterRelationContent = {
  content: FilterRelationItem;
  meta?: any;
};

/**
 * 关联信息列表返回结构
 */
export type FilterRelationContentList = {
  content: FilterRelationItem[];
  meta?: any;
};

