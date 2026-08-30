import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 用户数据模型
 */
export interface UserItem {
  /** 用户ID */
  userId?: string;
  /** 用户名称 */
  userName: string;
  /** 登录ID */
  loginId: string;
  /** 登录密码 */
  password?: string;
  /** 机构ID */
  orgId: string;
  /** 机构名称 */
  orgName?: string;
  /** 单位ID */
  parentUnit?: string;
  /** 单位名称 */
  parentUnitName?: string;
  /** 排序号 */
  orderNum?: number;
  /** 手机号 */
  mobile?: string;
  /** 邮箱 */
  email?: string;
  /** 电话 */
  phone?: string;
  /** 头像 */
  avatar?: string;
  /** 密码修改时间 */
  passwordModifyTime?: string;
  /** 是否启用：0-禁用，1-启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
}

/**
 * 用户列表查询条件
 */
export type UserParams = {
  /** 用户名称 */
  userName?: string;
  /** 登录ID */
  loginId?: string;
  /** 机构ID */
  orgId?: string;
  /** 手机号 */
  mobile?: string;
};

/**
 * 用户分页查询条件
 */
export type UserPageParams = BasicPageParams & UserParams;

/**
 * 用户修改密码参数
 */
export interface UserPasswordChangeParams {
  /** 用户ID */
  userId: string;
  /** 原密码 */
  oldPassword: string;
  /** 新密码 */
  newPassword: string;
}

/**
 * 用户重置密码参数
 */
export interface UserPasswordResetParams {
  /** 用户ID（路径传参时可不传） */
  userId?: string;
  /** 新密码 */
  newPassword: string;
}

/**
 * 用户分配角色参数
 */
export type UserRoles = {
  /** 角色ID列表 */
  roleIds: string[];
  /** 用户ID */
  userId: string;
};

/**
 * 单个用户返回结构
 */
export type UserContent = {
  content: UserItem;
  meta?: any;
};

/**
 * 用户列表返回结构
 */
export type UserContentList = {
  content: UserItem[];
  meta?: any;
};

/**
 * 用户分页返回结构
 */
export type UserPageListModel = BasicFetchResult<UserItem>;

