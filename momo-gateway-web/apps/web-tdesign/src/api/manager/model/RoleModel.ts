import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 角色数据模型
 */
export interface RoleItem {
  /** 角色ID */
  roleId?: string;
  /** 角色名称 */
  roleName: string;
  /** 角色代码 */
  roleCode: string;
  /** 角色描述 */
  roleNote?: string;
  /** 是否公用，公有角色写入token，私有属于当前登录客户端才写入 */
  isPublic?: string;
  /** 客户端ID */
  clientId?: string;
  /** 是否启用 */
  enable?: string;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
}

/**
 * 精简角色信息模型
 */
export interface RoleTidyItem {
  /** 角色ID */
  roleId: string;
  /** 角色代码 */
  roleCode: string;
  /** 角色名称 */
  roleName: string;
}

export type RoleTidyVo = RoleTidyItem;

/**
 * 角色查询条件
 */
export type RoleParams = {
  /** 角色代码 */
  roleCode?: string;
  /** 角色名称 */
  roleName?: string;
};

/**
 * 角色关联用户查询条件
 */
export type RoleUserParams = {
  /** 登录ID */
  loginId?: string;
  /** 角色ID */
  roleId?: string;
  /** 用户名称 */
  userName?: string;
};

/**
 * 角色分页查询条件
 */
export type RolePageParams = BasicPageParams & RoleParams;

/**
 * 角色用户分页查询条件
 */
export type RoleUserPageParams = BasicPageParams & RoleUserParams;

/**
 * 单个角色返回结构
 */
export type RoleContent = {
  content: RoleItem;
  meta?: any;
};

/**
 * 角色列表返回结构
 */
export type RoleContentList = {
  content: RoleItem[];
  meta?: any;
};

/**
 * 精简角色列表返回结构
 */
export type RoleTidyContentList = {
  content: RoleTidyItem[];
  meta?: any;
};

/**
 * 角色分页返回结构
 */
export type RolePageListModel = BasicFetchResult<RoleItem>;

/**
 * 角色权限分配参数
 */
export interface RoleResourcesParams {
  /** 资源ID列表 */
  resourceIds: string[];
  /** 角色ID */
  roleId: string;
}



