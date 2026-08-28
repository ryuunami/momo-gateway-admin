import type {
  ResourceContent,
  ResourceContentList,
  ResourceItem,
  ResourcePageListModel,
  ResourcePageParams,
  ResourceParams,
} from './model/ResourceModel';
import type { TreeListContent } from './model/TreeModel';

import { authRequestClient } from '../request';

enum Api {
  ResourceById = '/oauth/api/resource/{id}',
  ResourceList = '/oauth/api/resource/list',
  ResourcePage = '/oauth/api/resource/page',
  ResourceRoot = '/oauth/api/resource',
  ResourceTree = '/oauth/api/resource/tree',
}

/**
 * 根据id查找资源
 */
export async function getResource(id: string) {
  return authRequestClient.get<ResourceContent>(Api.ResourceById.replace('{id}', id));
}

/**
 * 资源查询分页列表
 */
export async function pageResource(params?: ResourcePageParams) {
  return authRequestClient.get<ResourcePageListModel>(Api.ResourcePage, { params });
}

/**
 * 查询资源列表
 */
export async function listResource(params?: ResourceParams) {
  return authRequestClient.get<ResourceContentList>(Api.ResourceList, { params });
}

/**
 * 查询资源树（根据客户端ID查询资源树形结构）
 */
export async function resourceTree(clientId?: string) {
  return authRequestClient.get<TreeListContent>(Api.ResourceTree, {
    params: clientId ? { clientId } : undefined,
  });
}

/**
 * 增加资源
 */
export async function addResource(resource: ResourceItem) {
  return authRequestClient.post<ResourceContent>(Api.ResourceRoot, resource);
}

/**
 * 保存/更新资源
 */
export async function updateResource(id: string, resource: ResourceItem) {
  return authRequestClient.put<void>(Api.ResourceById.replace('{id}', id), resource);
}

/**
 * 删除资源
 */
export async function deleteResource(id: string) {
  return authRequestClient.delete<void>(Api.ResourceById.replace('{id}', id));
}


