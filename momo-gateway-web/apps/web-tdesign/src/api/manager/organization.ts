import type {
  AsyncTreeContentList,
  OrganizationContent,
  OrganizationContentList,
  OrganizationItem,
  OrganizationPageListModel,
  OrganizationPageParams,
  OrganizationParams,
  TreeListContent,
} from './model/OrganizationModel';

import { authRequestClient } from '../request';

enum Api {
  OrgAsyncTree = '/oauth/api/org/async/tree/{id}',
  OrgById = '/oauth/api/org/{id}',
  OrgList = '/oauth/api/org/list',
  OrgPage = '/oauth/api/org/page',
  OrgRoot = '/oauth/api/org',
  OrgTree = '/oauth/api/org/tree',
}

/**
 * 根据id查找机构
 */
export async function getOrganization(id: string) {
  return authRequestClient.get<OrganizationContent>(Api.OrgById.replace('{id}', id));
}

/**
 * 机构查询分页列表
 */
export async function pageOrganization(params?: OrganizationPageParams) {
  return authRequestClient.get<OrganizationPageListModel>(Api.OrgPage, { params });
}

/**
 * 查询机构列表
 */
export async function listOrganization(params?: OrganizationParams) {
  return authRequestClient.get<OrganizationContentList>(Api.OrgList, { params });
}

/**
 * 机构查询树（静态树）
 */
export async function organizationTree() {
  return authRequestClient.get<TreeListContent>(Api.OrgTree);
}

/**
 * 机构查询异步树（根节点传 0）
 */
export async function asyncOrganizationTree(id: string = '0') {
  return authRequestClient.get<AsyncTreeContentList>(
    Api.OrgAsyncTree.replace('{id}', id),
  );
}

/**
 * 增加机构
 */
export async function addOrganization(org: OrganizationItem) {
  return authRequestClient.post<OrganizationContent>(Api.OrgRoot, org);
}

/**
 * 保存/更新机构
 */
export async function updateOrganization(id: string, org: OrganizationItem) {
  return authRequestClient.put<void>(Api.OrgById.replace('{id}', id), org);
}

/**
 * 删除机构
 */
export async function deleteOrganization(id: string) {
  return authRequestClient.delete<void>(Api.OrgById.replace('{id}', id));
}


