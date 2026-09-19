import { gatewayRequestClient } from '../request';

enum Api {
  DeleteBusinessToken = '/gateway/cache/business/token/{businessId}',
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
 * 删除业务系统令牌缓存
 * @param businessId 业务系统ID
 */
export async function deleteBusinessTokenCache(businessId: string) {
  return gatewayRequestClient.delete<void>(
    Api.DeleteBusinessToken.replace('{businessId}', businessId),
  );
}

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
