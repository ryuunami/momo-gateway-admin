import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 数据 ETL 用数据库数据模型 (对应后端 ScheduledEtlDbVo)
 */
export interface DbItem {
  /** 数据库ID */
  convertDbId?: string;
  /** 数据库描述 */
  dbDescribe?: string;
  /** 数据库类型 (如 mysql、pgsql) */
  dbType: string;
  /** 数据库IP地址 */
  dbIp?: string;
  /** 数据库端口 */
  dbPort?: number;
  /** 数据库名称 */
  dbName?: string;
  /** 数据库驱动 */
  dbDriver?: string;
  /** 数据库连接串 */
  dbUrl?: string;
  /** 数据库登录名 */
  dbUser?: string;
  /** 数据库密码 */
  dbPassword?: string;
  /** 创建时间 (yyyy-MM-dd HH:mm:ss) */
  createTime?: string;
  /** 更新时间 (yyyy-MM-dd HH:mm:ss) */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
}

/** 别名兼容后端类名 */
export type ScheduledEtlDbVo = DbItem;

/**
 * 数据 ETL 用数据库查询条件 (对应后端 ScheduledEtlDbSearch)
 */
export interface DbParams {
  /** 数据库ID */
  convertDbId?: string;
  /** 数据库描述 */
  dbDescribe?: string;
  /** 数据库类型 */
  dbType?: string;
  /** 数据库名称 */
  dbName?: string;
}

/** 别名兼容后端类名 */
export type ScheduledEtlDbSearch = DbParams;

/**
 * 数据 ETL 用数据库分页查询条件 (对应后端 ScheduledEtlDbPageSearch)
 */
export type DbPageParams = BasicPageParams & DbParams;

/** 别名兼容后端类名 */
export type ScheduledEtlDbPageSearch = DbPageParams;

/**
 * 单个数据库配置返回结构
 */
export type DbContent = {
  content: DbItem;
  meta?: any;
};

/**
 * 数据库配置列表返回结构
 */
export type DbContentList = {
  content: DbItem[];
  meta?: any;
};

/**
 * 数据库配置分页返回结构
 */
export type DbPageListModel = BasicFetchResult<DbItem>;
