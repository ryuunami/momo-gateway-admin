import type { RoleItem } from './RoleModel';
import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 机构数据模型 (对应后端 OrganizationVo)
 */
export interface OrganizationItem {
  /** 机构ID */
  orgId?: string;
  /** 机构名称 */
  orgName: string;
  /** 机构代码 */
  orgCode: string;
  /** 机构描述 */
  orgNote?: string;
  /** 机构类型：0-单位，1-部门 */
  orgType: string;
  /** 机构类型，如机关、企业等 */
  orgKind: string;
  /** 树路径，用于快速检索所有子节点 */
  treePath?: string;
  /** 父机构ID */
  parentId: string;
  /** 单位ID */
  parentUnit?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 操作人 */
  operateUser?: string;
  /** 关联角色列表（前端扩展） */
  roleList?: RoleItem[];
}

/**
 * 机构查询条件 (对应后端 OrganizationSearch)
 */
export type OrganizationParams = {
  /** 机构名称 */
  orgName?: string;
  /** 机构代码 */
  orgCode?: string;
  /** 父机构ID */
  parentId?: string;
};

/**
 * 机构分页查询条件 (对应后端 OrganizationPageSearch)
 */
export type OrganizationPageParams = BasicPageParams & OrganizationParams;

/**
 * ID与名称键值对模型
 */
export type IdNameModel = {
  id: string;
  name: string;
};

export type IdNameRep = {
  content: IdNameModel[];
  meta?: any;
};

/**
 * 单个机构返回结构
 */
export type OrganizationContent = {
  content: OrganizationItem;
  meta?: any;
};

/**
 * 机构列表返回结构
 */
export type OrganizationContentList = {
  content: OrganizationItem[];
  meta?: any;
};

/**
 * 机构分页返回结构
 */
export type OrganizationPageListModel = BasicFetchResult<OrganizationItem>;

/**
 * 静态树形数据模型 (对应后端 TreeListVo)
 */
export interface TreeListItem {
  /** 节点ID */
  id: string;
  /** 父节点ID */
  pid?: string;
  /** 节点名称/标签 */
  label: string;
}

export type TreeListVo = TreeListItem;
export type TreeListContent = {
  content: TreeListItem[];
  meta?: any;
};

/**
 * 异步树形数据模型 (对应后端 AsyncTreeVo)
 */
export interface AsyncTreeItem {
  /** 节点ID */
  id: string;
  /** 节点名称/标签 */
  label: string;
  /** 是否叶子节点 */
  isLeaf?: boolean;
  /** 是否包含子节点 */
  children?: boolean;
}

export type AsyncTreeVo = AsyncTreeItem;
export type AsyncTreeContentList = {
  content: AsyncTreeItem[];
  meta?: any;
};

export type OrganizationArrayItem = {
  id: string;
  label: string;
  pid: string;
};

export type OrganizationTreeNode = {
  children?: OrganizationTreeNode[];
  id: string;
  label: string;
  pid: string;
};

export type OrganizationTreeNodeRep = {
  content: OrganizationTreeNode[];
  meta?: any;
};




