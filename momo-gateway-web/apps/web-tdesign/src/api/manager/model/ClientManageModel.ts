import type { BasicFetchResult, BasicPageParams } from '#/api/model/baseModel';

/**
 * 客户端管理数据模型 (对应后端 ClientManageVo)
 */
export interface ClientManageItem {
  /** 客户端管理ID */
  clientManageId?: string;
  /** 客户端ID */
  clientId: string;
  /** 客户端名称 */
  clientName: string;
  /** 客户端密钥明文或密文 */
  clientSecret?: string;
  /** 系统联系人姓名 */
  contactName?: string;
  /** 所属公司名称 */
  companyName?: string;
  /** 联系人电话 */
  contactPhone?: string;
  /** 业务系统描述/接入用途说明 */
  description?: string;
  /** 重定向跳转地址，多个使用英文逗号分隔 */
  redirectUris?: string;
  /** 登出重定向跳转地址，多个使用英文逗号分隔 */
  postLogoutRedirectUris?: string;
  /** 授权范围权限，多个使用英文逗号分隔 */
  scopes?: string;
  /** 允许的授权模式，多个使用英文逗号分隔 */
  authorizationGrantTypes?: string;
  /** 客户端认证方式，多个使用英文逗号分隔 */
  clientAuthenticationMethods?: string;
  /** 是否需要用户手动授权确认(仅对authorization_code模式生效) */
  requireAuthorizationConsent?: string;
  /** 访问令牌(Access Token)有效期，单位：秒(默认2小时) */
  accessTokenValidity?: number;
  /** 刷新令牌(Refresh Token)有效期，单位：秒(默认3天) */
  refreshTokenValidity?: number;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** 是否已经发布 */
  publish?: boolean
}

/**
 * 客户端管理数据模型 (对应后端 ClientManageVo)
 */
export interface ClientTidyItem {
  /** 客户端ID */
  clientId: string;
  /** 客户端名称 */
  clientName: string;

}

/**
 * 客户端管理查询条件 (对应后端 ClientManageSearch)
 */
export type ClientManageParams = {
  /** 客户端ID */
  clientId?: string;
  /** 客户端名称 */
  clientName?: string;
};

/**
 * 客户端管理分页查询条件 (对应后端 ClientManagePageSearch)
 */
export type ClientManagePageParams = BasicPageParams & ClientManageParams;

/**
 * 单个客户端返回结构
 */
export type ClientManageContent = {
  content: ClientManageItem;
  meta?: any;
};

/**
 * 客户端列表返回结构
 */
export type ClientManageContentList = {
  content: ClientManageItem[];
  meta?: any;
};

/**
 * 客户端列表返回结构
 */
export type ClientManageChoose = {
  content: ClientTidyItem[];
  meta?: any;
};

/**
 * 客户端分页返回结构
 */
export type ClientManagePageListModel = BasicFetchResult<ClientManageItem>;


