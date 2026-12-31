import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 写入模式类型
 */
export type SqlWriteMode = 'append' | 'delete_upset' | 'overwrite' | 'upset';

/**
 * 数据 ETL 用 SQL 数据模型 (对应后端 ScheduledEtlSqlVo)
 */
export interface SqlItem {
  /** SQL转换ID */
  convertSqlId?: string;
  /** SQL转换名称 */
  convertSqlName: string;
  /** 源数据库ID */
  sourceDb?: string;
  /** 源数据库SQL */
  sourceSql?: string;
  /** 目标数据库ID */
  targetDb?: string;
  /** 目标表 */
  targetTable?: string;
  /** 主键字段，多个逗号分隔 */
  keyColumns: string;
  /** 写入字段，多个逗号分隔 */
  targetColumns?: string;
  /** 写入前执行的SQL */
  preSql?: string;
  /** 写入后执行的SQL */
  postSql?: string;
  /** 写入模式: append(附加写入)/overwrite(全覆盖)/upset(更新写入)/delete_upset(删除不存在的，再更新写入) */
  writeMode?: SqlWriteMode | string;
  /** 分组，大于等于1的整数，用于分组调度 */
  groupId?: number;
  /** 创建时间 (yyyy-MM-dd HH:mm:ss) */
  createTime?: string;
  /** 更新时间 (yyyy-MM-dd HH:mm:ss) */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
}

/** 别名兼容后端类名 */
export type ScheduledEtlSqlVo = SqlItem;

/**
 * 数据 ETL 用 SQL 查询条件 (对应后端 ScheduledEtlSqlSearch)
 */
export interface SqlParams {
  /** SQL转换ID */
  convertSqlId?: string;
  /** SQL转换名称 */
  convertSqlName?: string;
  /** 源数据库ID */
  sourceDb?: string;
  /** 目标数据库ID */
  targetDb?: string;
  /** 目标表 */
  targetTable?: string;
  /** 分组 */
  groupId?: number;
}

/** 别名兼容后端类名 */
export type ScheduledEtlSqlSearch = SqlParams;

/**
 * 数据 ETL 用 SQL 分页查询条件 (对应后端 ScheduledEtlSqlPageSearch)
 */
export type SqlPageParams = BasicPageParams & SqlParams;

/** 别名兼容后端类名 */
export type ScheduledEtlSqlPageSearch = SqlPageParams;

/**
 * 单个 SQL 配置返回结构
 */
export type SqlContent = {
  content: SqlItem;
  meta?: any;
};

/**
 * SQL 配置列表返回结构
 */
export type SqlContentList = {
  content: SqlItem[];
  meta?: any;
};

/**
 * SQL 配置分页返回结构
 */
export type SqlPageListModel = BasicFetchResult<SqlItem>;
