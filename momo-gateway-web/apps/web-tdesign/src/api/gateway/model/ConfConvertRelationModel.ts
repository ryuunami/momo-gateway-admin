import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 转换关联数据模型 (对应后端 ConvertRelationVo)
 */
export interface ConvertRelationItem {
  /** 转换关联ID */
  convertRelationId?: string;
  /** 原ID */
  sourceId: string;
  /** 原名称 */
  sourceName?: string;
  /** 目标ID */
  targetId: string;
  /** 目标名称 */
  targetName?: string;
  /** 转换类型 */
  convertType: string;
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
 * 转换关联查询参数 (对应后端 ConvertRelationPageSearch 基础条件)
 */
export type ConvertRelationParams = {
  /** 转换类型 */
  convertType?: string;
  /** 原ID */
  sourceId?: string;
  /** 原名称 */
  sourceName?: string;
  /** 目标ID */
  targetId?: string;
  /** 目标名称 */
  targetName?: string;
  /** 是否启用 */
  enable?: string;
};

/**
 * 转换关联分页查询参数 (对应后端 ConvertRelationPageSearch)
 */
export type ConvertRelationPageParams = BasicPageParams & ConvertRelationParams;

/**
 * 单个转换关联返回结构
 */
export type ConvertRelationContent = {
  content: ConvertRelationItem;
  meta?: any;
};

/**
 * 转换关联列表返回结构
 */
export type ConvertRelationContentList = {
  content: ConvertRelationItem[];
  meta?: any;
};

/**
 * 转换关联分页返回结构
 */
export type ConvertRelationPageListModel = BasicFetchResult<ConvertRelationItem>;
