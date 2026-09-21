import { gatewayRequestClient } from '../request';

enum Api {
  DeleteServiceToken = '/gateway/cache/service/token/{serviceId}',
  InitConvert = '/gateway/cache/init/convert',
  InitFilter = '/gateway/cache/init/filter',
  ReloadResAuth = '/gateway/cache/reload/res/auth',
}

/**
 * 初始化转换缓存信息
 */
export async function initConvertCache() {
  return gatewayRequestClient.post<void>(
    Api.InitConvert,
  );
}

/**
 * 删除服务令牌缓存
 * @param serviceId 服务ID
 */
export async function deleteServiceTokenCache(serviceId: string) {
  return gatewayRequestClient.delete<void>(
    Api.DeleteServiceToken.replace('{serviceId}', serviceId),
  );
}

// 兼容旧方法名
export const deleteBusinessTokenCache = deleteServiceTokenCache;

/**
 * 初始化 Filter 缓存信息
 */
export async function initFilterCache() {
  return gatewayRequestClient.post<void>(
    Api.InitFilter,
  );
}

/**
 * 更新权限缓存
 */
export async function reloadResAuth() {
  return gatewayRequestClient.get<void>(
    Api.ReloadResAuth,
  );
}
