import type {
  SqlContent,
  SqlContentList,
  SqlItem,
  SqlPageListModel,
  SqlPageParams,
  SqlParams,
} from './model/SqlModel';

import { taskRequestClient } from '../request';

enum Api {
  SqlById = '/task/api/sql/{id}',
  SqlList = '/task/api/sql/list',
  SqlPage = '/task/api/sql/page',
  SqlRoot = '/task/api/sql',
}

/**
 * 根据id取得转换SQL配置
 */
export async function getSql(id: string) {
  return taskRequestClient.get<SqlContent>(Api.SqlById.replace('{id}', id));
}

/**
 * 查询转换SQL配置列表
 */
export async function listSql(params?: SqlParams) {
  return taskRequestClient.get<SqlContentList>(Api.SqlList, { params });
}

/**
 * 取得转换SQL配置分页数据
 */
export async function pageSql(params?: SqlPageParams) {
  return taskRequestClient.get<SqlPageListModel>(Api.SqlPage, { params });
}

/**
 * 新增转换SQL配置
 */
export async function addSql(data: SqlItem) {
  return taskRequestClient.post<SqlContent>(Api.SqlRoot, data);
}

/**
 * 更新转换SQL配置
 */
export async function updateSql(id: string, data: SqlItem) {
  return taskRequestClient.put<void>(Api.SqlById.replace('{id}', id), data);
}

/**
 * 删除转换SQL配置
 */
export async function deleteSql(id: string) {
  return taskRequestClient.delete<void>(Api.SqlById.replace('{id}', id));
}
