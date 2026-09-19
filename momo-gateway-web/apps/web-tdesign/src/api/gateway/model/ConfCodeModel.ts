/**
 * 代码表数据模型 (对应后端 ConfCodeVo)
 */
export interface ConfCodeItem {
  /** 代码 */
  value: string;
  /** 名称 */
  label: string;
}

/**
 * 转换类型码表数据模型 (对应后端 CodeConvertTypeVo)
 */
export interface CodeConvertTypeItem {
  /** 转换类型代码 */
  convertTypeCode?: string;
  /** 转换类型名称 */
  convertTypeName?: string;
  /** 是否启用 */
  enable?: string;
}

/**
 * 机构对应类型代码表数据模型 (对应后端 CodeFilterTypeVo)
 */
export interface CodeFilterTypeItem {
  /** 过滤类型代码 */
  filterTypeCode?: string;
  /** 过滤类型名称 */
  filterTypeName?: string;
  /** 是否启用 */
  enable?: string;
}

/**
 * 代码表-无关联处理方式数据模型 (对应后端 CodeProcessMethodVo)
 */
export interface CodeProcessMethodItem {
  /** 处理方法代码 */
  processMethodCode?: string;
  /** 处理方法名称 */
  processMethodName?: string;
  /** 是否启用 */
  enable?: string;
}

/**
 * 代码表类型枚举 (对应后端 CodeType)
 */
export enum CodeTypeEnum {
  FILTER_TYPE = 'filterType',
  CONVERT_TYPE = 'ConvertType',
  PROCESS_METHOD = 'ProcessMethod',
}

/**
 * 码表列表返回结构
 */
export type ConfCodeListResult = ConfCodeItem[];
