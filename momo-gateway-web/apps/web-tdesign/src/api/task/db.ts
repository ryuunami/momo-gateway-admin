import type {
  DbContent,
  DbContentList,
  DbItem,
  DbPageListModel,
  DbPageParams,
  DbParams,
} from './model/DbModel';

import { taskRequestClient } from '../request';

enum Api {
  DbAll = '/task/api/db/all',
  DbById = '/task/api/db/{id}',
  DbList = '/task/api/db/list',
  DbPage = '/task/api/db/page',
  DbRoot = '/task/api/db',
}

/**
 * 根据id取得转换用数据库
 */
export async function getDb(id: string) {
  return taskRequestClient.get<DbContent>(Api.DbById.replace('{id}', id));
}

/**
 * 取得转换用数据库精简选项列表（仅含数据库id与展示名称，用于下拉选择）
 */
export async function listDbAll() {
  return taskRequestClient.get<DbContentList>(Api.DbAll);
}

/**
 * 查询转换用数据库列表
 */
export async function listDb(params?: DbParams) {
  return taskRequestClient.get<DbContentList>(Api.DbList, { params });
}

/**
 * 取得转换用数据库分页数据
 */
export async function pageDb(params?: DbPageParams) {
  return taskRequestClient.get<DbPageListModel>(Api.DbPage, { params });
}

/**
 * 新增转换用数据库
 */
export async function addDb(data: DbItem) {
  return taskRequestClient.post<DbContent>(Api.DbRoot, data);
}

/**
 * 更新转换用数据库
 */
export async function updateDb(id: string, data: DbItem) {
  return taskRequestClient.put<void>(Api.DbById.replace('{id}', id), data);
}

/**
 * 删除转换用数据库
 */
export async function deleteDb(id: string) {
  return taskRequestClient.delete<void>(Api.DbById.replace('{id}', id));
}
