import type {
  RoleContent,
  RoleContentList,
  RoleItem,
  RolePageListModel,
  RolePageParams,
  RoleParams,
  RoleTidyContentList,
} from './model/RoleModel';

import { authRequestClient } from '../request';

enum Api {
  RoleById = '/oauth/api/role/{id}',
  RoleByUserId = '/oauth/api/role/user/{userId}',
  RoleList = '/oauth/api/role/list',
  RolePage = '/oauth/api/role/page',
  RoleResources = '/oauth/api/role/{id}/resources',
  RoleRoot = '/oauth/api/role',
  RoleTidyList = '/oauth/api/role/tidy/list',
}

/**
 * 根据id查找角色
 */
export async function getRole(id: string) {
  return authRequestClient.get<RoleContent>(Api.RoleById.replace('{id}', id));
}

/**
 * 角色查询分页列表
 */
export async function pageRole(params?: RolePageParams) {
  return authRequestClient.get<RolePageListModel>(Api.RolePage, { params });
}

/**
 * 查询角色列表
 */
export async function listRole(params?: RoleParams) {
  return authRequestClient.get<RoleContentList>(Api.RoleList, { params });
}

/**
 * 查询全部精简角色列表（用于用户分配角色下拉或穿梭框使用）
 */
export async function allRoleTidyList() {
  return authRequestClient.get<RoleTidyContentList>(Api.RoleTidyList);
}

/**
 * 根据用户ID查询角色精简列表
 */
export async function findRolesByUserId(userId: string) {
  return authRequestClient.get<RoleTidyContentList>(
    Api.RoleByUserId.replace('{userId}', userId),
  );
}

/**
 * 增加角色
 */
export async function addRole(role: RoleItem) {
  return authRequestClient.post<RoleContent>(Api.RoleRoot, role);
}

/**
 * 保存/更新角色
 */
export async function updateRole(id: string, role: RoleItem) {
  return authRequestClient.put<void>(Api.RoleById.replace('{id}', id), role);
}

/**
 * 删除角色
 */
export async function deleteRole(id: string) {
  return authRequestClient.delete<void>(Api.RoleById.replace('{id}', id));
}

/**
 * 获取角色已分配的资源ID列表
 */
export async function getRoleResources(id: string) {
  return authRequestClient.get<{ content: string[]; meta?: any }>(
    Api.RoleResources.replace('{id}', id),
  );
}

/**
 * 分配角色资源（全量覆盖保存角色的资源权限列表）
 */
export async function saveRoleResources(id: string, resourceIds: string[]) {
  return authRequestClient.put<void>(
    Api.RoleResources.replace('{id}', id),
    resourceIds,
  );
}

