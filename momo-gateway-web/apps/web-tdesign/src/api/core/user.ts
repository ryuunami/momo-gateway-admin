import type { UserInfo } from '@vben/types';

import { authRequestClient } from '#/api/request';

/**
 * 组织机构信息
 */
export interface UserOrgInfo {
  orgCode: string;
  orgId: string;
  orgKind: string;
  orgName: string;
}

/**
 * 用户角色信息
 */
export interface UserRoleInfo {
  roleCode: string;
  roleName: string;
}

/**
 * 用户菜单项
 */
export interface UserMenuItem {
  menuIcon: string;
  menuId: string;
  menuName: string;
  menuUrl: string;
  orderNum: number;
  parentId: string;
}

/**
 * OAuth 2.1 /auth/userinfo 接口返回数据结构
 */
export interface OauthUserInfoResult {
  loginId: string;
  menu: UserMenuItem[];
  org: UserOrgInfo;
  role: UserRoleInfo[];
  userId: string;
  userName: string;
}

/**
 * 获取用户信息 (OAuth 2.1 UserInfo 端点)
 */
export async function getUserInfoApi() {
  const res = await authRequestClient.get<OauthUserInfoResult>('/oauth/userinfo');

  // 提取角色代码列表
  const roleCodes = res.role?.map((item) => item.roleCode) ?? [];

  const userInfo: UserInfo = {
    avatar: '',
    desc: '',
    homePath: '',
    userId: res.userId,
    username: res.loginId,
    realName: res.userName,
    roles: roleCodes,
    // 额外扩展属性
    org: res.org,
    organ: res.org, // 兼容历史命名
    role: res.role,
    menu: res.menu,
    auth: roleCodes,
  };

  return userInfo;
}

