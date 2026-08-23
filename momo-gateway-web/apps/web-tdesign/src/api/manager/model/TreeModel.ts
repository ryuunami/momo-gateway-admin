/**
 * 静态树形数据模型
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

/**
 * 静态树列表返回结构
 */
export type TreeListContent = {
  content: TreeListItem[];
  meta?: any;
};

/**
 * 异步树形数据模型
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

/**
 * 异步树列表返回结构
 */
export type AsyncTreeContentList = {
  content: AsyncTreeItem[];
  meta?: any;
};