import type {
  UserContent,
  UserContentList,
  UserItem,
  UserPageListModel,
  UserPageParams,
  UserParams,
  UserPasswordChangeParams,
  UserPasswordResetParams,
} from './model/UserModel';

import { authRequestClient } from '../request';

enum Api {
  PasswordChange = '/oauth/api/user/password/change',
  PasswordReset = '/oauth/api/user/{id}/password/reset',
  UserById = '/oauth/api/user/{id}',
  UserList = '/oauth/api/user/list',
  UserPage = '/oauth/api/user/page',
  UserRoles = '/oauth/api/user/{id}/roles',
  UserRoot = '/oauth/api/user',
  EnableUser = '/oauth/api/user/{id}/enable'
}

/**
 * 根据id查找用户
 */
export async function getUser(id: string) {
  return authRequestClient.get<UserContent>(Api.UserById.replace('{id}', id));
}

/**
 * 用户查询分页列表
 */
export async function pageUser(params?: UserPageParams) {
  return authRequestClient.get<UserPageListModel>(Api.UserPage, { params });
}

/**
 * 查询用户列表
 */
export async function listUser(params?: UserParams) {
  return authRequestClient.get<UserContentList>(Api.UserList, { params });
}

/**
 * 增加用户
 */
export async function addUser(user: UserItem) {
  return authRequestClient.post<UserContent>(Api.UserRoot, user);
}

/**
 * 保存/更新用户
 */
export async function updateUser(id: string, user: UserItem) {
  return authRequestClient.put<void>(Api.UserById.replace('{id}', id), user);
}

/**
 * 删除用户
 */
export async function deleteUser(id: string) {
  return authRequestClient.delete<void>(Api.UserById.replace('{id}', id));
}

/**
 * 用户自主修改密码（需校验原密码）
 */
export async function changePassword(params: UserPasswordChangeParams) {
  return authRequestClient.put<void>(Api.PasswordChange, params);
}

/**
 * 管理员重置指定用户密码
 */
export async function resetPassword(id: string, params: UserPasswordResetParams) {
  return authRequestClient.put<void>(
    Api.PasswordReset.replace('{id}', id),
    params,
  );
}

/**
 * 获取用户已分配的角色ID列表
 */
export async function getUserRoles(id: string) {
  return authRequestClient.get<{ content: string[]; meta?: any }>(
    Api.UserRoles.replace('{id}', id),
  );
}

/**
 * 分配用户角色（全量覆盖）
 */
export async function saveUserRoles(id: string, roleIds: string[]) {
  return authRequestClient.put<void>(
    Api.UserRoles.replace('{id}', id),
    roleIds,
  );
}

/**
 * 启用停用用户
 * param: id userId
 * param: enable（1: 启用，0: 停用
 */
export async function changeUserEnable(id: string, enable: number) {
  return authRequestClient.put<void>(
    Api.EnableUser.replace('{id}', id) + '?enable=' + enable,
  );
}

