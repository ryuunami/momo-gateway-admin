import type {
  ServiceRouteContent,
  ServiceRouteContentList,
  ServiceRouteFilterContent,
  ServiceRouteFilterContentList,
  ServiceRouteFilterItem,
  ServiceRouteHeaderContent,
  ServiceRouteHeaderContentList,
  ServiceRouteHeaderItem,
  ServiceRouteItem,
  ServiceRoutePageListModel,
  ServiceRoutePageParams,
  ServiceRouteParamContent,
  ServiceRouteParamContentList,
  ServiceRouteParamItem,
  ServiceRoutePathContent,
  ServiceRoutePathContentList,
  ServiceRoutePathItem,
  ServiceRouteRequestContent,
  ServiceRouteRequestContentList,
  ServiceRouteRequestItem,
  ServiceRouteResponseContent,
  ServiceRouteResponseContentList,
  ServiceRouteResponseItem,
} from './model/ConfRouteModel';

import { gatewayRequestClient } from '../request';

enum Api {
  // 路由主体
  RouteAdd = '/gateway/conf/route/add',
  RouteByBusinessId = '/gateway/conf/route/business/{businessId}',
  RouteById = '/gateway/conf/route/{id}',
  RouteByIdAddBusiness = '/gateway/conf/route/{id}/business',
  RouteEnable = '/gateway/conf/route/{id}/{enable}',
  RoutePages = '/gateway/conf/route/pages',

  // 请求头
  HeaderAdd = '/gateway/conf/route/header/add',
  HeaderById = '/gateway/conf/route/header/{id}',
  HeaderByRouteId = '/gateway/conf/route/header/interface/{businessRouteId}',

  // 请求路径
  PathAdd = '/gateway/conf/route/path/add',
  PathById = '/gateway/conf/route/path/{id}',
  PathByRouteId = '/gateway/conf/route/path/interface/{businessRouteId}',

  // 请求参数
  ParamAdd = '/gateway/conf/route/param/add',
  ParamById = '/gateway/conf/route/param/{id}',
  ParamByRouteId = '/gateway/conf/route/param/interface/{businessRouteId}',

  // 请求体
  RequestAdd = '/gateway/conf/route/request/add',
  RequestById = '/gateway/conf/route/request/{id}',
  RequestByRouteId = '/gateway/conf/route/request/interface/{businessRouteId}',

  // 响应体
  ResponseAdd = '/gateway/conf/route/response/add',
  ResponseById = '/gateway/conf/route/response/{id}',
  ResponseByRouteId = '/gateway/conf/route/response/interface/{businessRouteId}',

  // 接口过滤
  FilterAdd = '/gateway/conf/route/filter/add',
  FilterById = '/gateway/conf/route/filter/{id}',
  FilterByRouteId = '/gateway/conf/route/filter/interface/{businessRouteId}',
}

/* ==================== 1. 路由主体接口 ==================== */

/**
 * 根据id取得接口信息
 */
export async function getServiceRoute(id: string) {
  return gatewayRequestClient.get<ServiceRouteContent>(
    Api.RouteById.replace('{id}', id),
  );
}

/**
 * 根据id取得接口信息，增加业务系统信息
 */
export async function getServiceRouteWithBusiness(id: string) {
  return gatewayRequestClient.get<ServiceRouteContent>(
    Api.RouteByIdAddBusiness.replace('{id}', id),
  );
}

/**
 * 接口分页列表查询
 */
export async function pageServiceRoute(params?: ServiceRoutePageParams) {
  return gatewayRequestClient.get<ServiceRoutePageListModel>(
    Api.RoutePages,
    { params },
  );
}

/**
 * 根据业务系统ID查询接口列表
 */
export async function listServiceRouteByBusinessId(businessId: string) {
  return gatewayRequestClient.get<ServiceRouteContentList>(
    Api.RouteByBusinessId.replace('{businessId}', businessId),
  );
}

/**
 * 新增接口
 */
export async function addServiceRoute(data: ServiceRouteItem) {
  return gatewayRequestClient.post<ServiceRouteContent>(
    Api.RouteAdd,
    data,
  );
}

/**
 * 保存/更新接口
 */
export async function updateServiceRoute(id: string, data: ServiceRouteItem) {
  return gatewayRequestClient.put<void>(
    Api.RouteById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口
 */
export async function deleteServiceRoute(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.RouteById.replace('{id}', id),
  );
}

/**
 * 修改业务系统接口状态
 * @param id 接口ID
 * @param enable 是否启用（0：禁用，1：启用）
 */
export async function changeServiceRouteEnable(id: string, enable: string) {
  return gatewayRequestClient.put<void>(
    Api.RouteEnable.replace('{id}', id).replace('{enable}', enable),
  );
}

/* ==================== 2. 请求头转换接口 ==================== */

/**
 * 根据id取得接口请求头信息
 */
export async function getServiceRouteHeader(id: string) {
  return gatewayRequestClient.get<ServiceRouteHeaderContent>(
    Api.HeaderById.replace('{id}', id),
  );
}

/**
 * 查询接口请求头列表
 */
export async function listServiceRouteHeaders(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRouteHeaderContentList>(
    Api.HeaderByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口请求头信息
 */
export async function addServiceRouteHeader(data: ServiceRouteHeaderItem) {
  return gatewayRequestClient.post<ServiceRouteHeaderContent>(
    Api.HeaderAdd,
    data,
  );
}

/**
 * 保存/更新接口请求头信息
 */
export async function updateServiceRouteHeader(id: string, data: ServiceRouteHeaderItem) {
  return gatewayRequestClient.put<void>(
    Api.HeaderById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口请求头信息
 */
export async function deleteServiceRouteHeader(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.HeaderById.replace('{id}', id),
  );
}

/* ==================== 3. 请求路径转换接口 ==================== */

/**
 * 根据id取得接口请求路径信息
 */
export async function getServiceRoutePath(id: string) {
  return gatewayRequestClient.get<ServiceRoutePathContent>(
    Api.PathById.replace('{id}', id),
  );
}

/**
 * 查询接口请求路径列表
 */
export async function listServiceRoutePaths(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRoutePathContentList>(
    Api.PathByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口请求路径信息
 */
export async function addServiceRoutePath(data: ServiceRoutePathItem) {
  return gatewayRequestClient.post<ServiceRoutePathContent>(
    Api.PathAdd,
    data,
  );
}

/**
 * 保存/更新接口请求路径信息
 */
export async function updateServiceRoutePath(id: string, data: ServiceRoutePathItem) {
  return gatewayRequestClient.put<void>(
    Api.PathById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口请求路径信息
 */
export async function deleteServiceRoutePath(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.PathById.replace('{id}', id),
  );
}

/* ==================== 4. 请求参数转换接口 ==================== */

/**
 * 根据id取得接口请求参数信息
 */
export async function getServiceRouteParam(id: string) {
  return gatewayRequestClient.get<ServiceRouteParamContent>(
    Api.ParamById.replace('{id}', id),
  );
}

/**
 * 查询接口请求参数列表
 */
export async function listServiceRouteParams(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRouteParamContentList>(
    Api.ParamByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口请求参数信息
 */
export async function addServiceRouteParam(data: ServiceRouteParamItem) {
  return gatewayRequestClient.post<ServiceRouteParamContent>(
    Api.ParamAdd,
    data,
  );
}

/**
 * 保存/更新接口请求参数信息
 */
export async function updateServiceRouteParam(id: string, data: ServiceRouteParamItem) {
  return gatewayRequestClient.put<void>(
    Api.ParamById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口请求参数信息
 */
export async function deleteServiceRouteParam(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.ParamById.replace('{id}', id),
  );
}

/* ==================== 5. 请求体转换接口 ==================== */

/**
 * 根据id取得接口请求体信息
 */
export async function getServiceRouteRequest(id: string) {
  return gatewayRequestClient.get<ServiceRouteRequestContent>(
    Api.RequestById.replace('{id}', id),
  );
}

/**
 * 查询接口请求体列表
 */
export async function listServiceRouteRequests(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRouteRequestContentList>(
    Api.RequestByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口请求体信息
 */
export async function addServiceRouteRequest(data: ServiceRouteRequestItem) {
  return gatewayRequestClient.post<ServiceRouteRequestContent>(
    Api.RequestAdd,
    data,
  );
}

/**
 * 保存/更新接口请求体信息
 */
export async function updateServiceRouteRequest(id: string, data: ServiceRouteRequestItem) {
  return gatewayRequestClient.put<void>(
    Api.RequestById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口请求体信息
 */
export async function deleteServiceRouteRequest(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.RequestById.replace('{id}', id),
  );
}

/* ==================== 6. 响应体转换接口 ==================== */

/**
 * 根据id取得接口响应体信息
 */
export async function getServiceRouteResponse(id: string) {
  return gatewayRequestClient.get<ServiceRouteResponseContent>(
    Api.ResponseById.replace('{id}', id),
  );
}

/**
 * 查询接口响应体列表
 */
export async function listServiceRouteResponses(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRouteResponseContentList>(
    Api.ResponseByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口响应体信息
 */
export async function addServiceRouteResponse(data: ServiceRouteResponseItem) {
  return gatewayRequestClient.post<ServiceRouteResponseContent>(
    Api.ResponseAdd,
    data,
  );
}

/**
 * 保存/更新接口响应体信息
 */
export async function updateServiceRouteResponse(id: string, data: ServiceRouteResponseItem) {
  return gatewayRequestClient.put<void>(
    Api.ResponseById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口响应体信息
 */
export async function deleteServiceRouteResponse(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.ResponseById.replace('{id}', id),
  );
}

/* ==================== 7. 接口数据过滤配置接口 ==================== */

/**
 * 根据id取得接口过滤信息
 */
export async function getServiceRouteFilter(id: string) {
  return gatewayRequestClient.get<ServiceRouteFilterContent>(
    Api.FilterById.replace('{id}', id),
  );
}

/**
 * 查询接口过滤信息列表
 */
export async function listServiceRouteFilters(businessRouteId: string) {
  return gatewayRequestClient.get<ServiceRouteFilterContentList>(
    Api.FilterByRouteId.replace('{businessRouteId}', businessRouteId),
  );
}

/**
 * 新增接口过滤信息
 */
export async function addServiceRouteFilter(data: ServiceRouteFilterItem) {
  return gatewayRequestClient.post<ServiceRouteFilterContent>(
    Api.FilterAdd,
    data,
  );
}

/**
 * 保存/更新接口过滤信息
 */
export async function updateServiceRouteFilter(id: string, data: ServiceRouteFilterItem) {
  return gatewayRequestClient.put<void>(
    Api.FilterById.replace('{id}', id),
    data,
  );
}

/**
 * 删除接口过滤信息
 */
export async function deleteServiceRouteFilter(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.FilterById.replace('{id}', id),
  );
}
