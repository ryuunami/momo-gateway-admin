import type {
  ClientManageContent,
  ClientManageContentList,
  ClientManageItem,
  ClientManagePageListModel,
  ClientManagePageParams,
  ClientManageParams,
} from './model/ClientManageModel';

import { authRequestClient } from '../request';

enum Api {
  ClientManageById = '/oauth/api/client/{id}',
  ClientManageList = '/oauth/api/client/list',
  ClientManagePage = '/oauth/api/client/page',
  ClientManageRoot = '/oauth/api/client',
}

/**
 * 根据id查找客户端
 */
export async function getClientManage(id: string) {
  return authRequestClient.get<ClientManageContent>(
    Api.ClientManageById.replace('{id}', id),
  );
}

/**
 * 客户端查询分页列表
 */
export async function pageClientManage(params?: ClientManagePageParams) {
  return authRequestClient.get<ClientManagePageListModel>(
    Api.ClientManagePage,
    { params },
  );
}

/**
 * 查询客户端列表
 */
export async function listClientManage(params?: ClientManageParams) {
  return authRequestClient.get<ClientManageContentList>(
    Api.ClientManageList,
    { params },
  );
}

/**
 * 增加客户端
 */
export async function addClientManage(client: ClientManageItem) {
  return authRequestClient.post<ClientManageContent>(
    Api.ClientManageRoot,
    client,
  );
}

/**
 * 保存/更新客户端
 */
export async function updateClientManage(id: string, client: ClientManageItem) {
  return authRequestClient.put<void>(
    Api.ClientManageById.replace('{id}', id),
    client,
  );
}

/**
 * 删除客户端
 */
export async function deleteClientManage(id: string) {
  return authRequestClient.delete<void>(
    Api.ClientManageById.replace('{id}', id),
  );
}

