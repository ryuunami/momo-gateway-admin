import type {
  PermissionTokenContent,
  PermissionTokenItem,
  ServiceContent,
  ServiceContentList,
  ServiceItem,
  ServicePageListModel,
  ServicePageParams,
} from './model/ConfServiceModel';

import { gatewayRequestClient } from '../request';

enum Api {
  // 服务接口
  ServiceAdd = '/gateway/conf/service/add',
  ServiceById = '/gateway/conf/service/{id}',
  ServiceEnable = '/gateway/conf/service/{id}/{enable}',
  ServiceList = '/gateway/conf/service/list',
  ServicePages = '/gateway/conf/service/pages',

  // 令牌接口
  TokenAdd = '/gateway/conf/service/token/add',
  TokenByBusinessId = '/gateway/conf/service/token/bs/{businessId}',
  TokenById = '/gateway/conf/service/token/{id}',
}

/* ==================== 1. 业务服务基础接口 ==================== */

/**
 * 根据id取得业务服务
 */
export async function getService(id: string) {
  return gatewayRequestClient.get<ServiceContent>(
    Api.ServiceById.replace('{id}', id),
  );
}

/**
 * 业务服务分页列表查询
 */
export async function pageService(params?: ServicePageParams) {
  return gatewayRequestClient.get<ServicePageListModel>(
    Api.ServicePages,
    { params },
  );
}

/**
 * 业务服务列表查询（全部启用服务）
 */
export async function listServiceAll() {
  return gatewayRequestClient.get<ServiceContentList>(
    Api.ServiceList,
  );
}

/**
 * 新增业务服务
 */
export async function addService(data: ServiceItem) {
  return gatewayRequestClient.post<ServiceContent>(
    Api.ServiceAdd,
    data,
  );
}

/**
 * 保存/更新业务服务
 */
export async function updateService(id: string, data: ServiceItem) {
  return gatewayRequestClient.put<void>(
    Api.ServiceById.replace('{id}', id),
    data,
  );
}

/**
 * 删除业务服务
 */
export async function deleteService(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.ServiceById.replace('{id}', id),
  );
}

/**
 * 修改业务服务状态
 * @param id 业务服务ID
 * @param enable 是否启用（0：禁用，1：启用）
 */
export async function changeServiceEnable(id: string, enable: string) {
  return gatewayRequestClient.put<void>(
    Api.ServiceEnable.replace('{id}', id).replace('{enable}', enable),
  );
}

/* ==================== 2. 业务服务令牌接口 ==================== */

/**
 * 根据业务服务ID查询令牌信息
 */
export async function getTokenByServiceId(businessId: string) {
  return gatewayRequestClient.get<PermissionTokenContent>(
    Api.TokenByBusinessId.replace('{businessId}', businessId),
  );
}

/**
 * 根据令牌ID查询令牌信息
 */
export async function getTokenById(id: string) {
  return gatewayRequestClient.get<PermissionTokenContent>(
    Api.TokenById.replace('{id}', id),
  );
}

/**
 * 新增业务服务令牌信息
 */
export async function addExchangeToken(data: PermissionTokenItem) {
  return gatewayRequestClient.post<PermissionTokenContent>(
    Api.TokenAdd,
    data,
  );
}

/**
 * 保存/更新业务服务令牌信息
 */
export async function updateExchangeToken(id: string, data: PermissionTokenItem) {
  return gatewayRequestClient.put<void>(
    Api.TokenById.replace('{id}', id),
    data,
  );
}

/**
 * 删除业务服务令牌信息
 */
export async function deleteExchangeToken(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.TokenById.replace('{id}', id),
  );
}
