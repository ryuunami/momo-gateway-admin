import type { RouteMessageContent } from './model/RouteModel';

import { gatewayRequestClient } from '../request';

enum Api {
  ReloadRoute = '/exchange/route/reload',
  ReloadSingleRoute = '/exchange/route/reload/{businessId}/{businessInterfaceId}',
  RemoveLoadRoute = '/exchange/route/remove/load',
}

/**
 * 重新加载路由
 * 从关系库重新加载到 Redis 中，会判定 MD5 值是否有变化，有变化才重新加载
 */
export async function reloadRoute() {
  return gatewayRequestClient.get<RouteMessageContent>(
    Api.ReloadRoute,
  );
}

/**
 * 全部删除后加载路由
 * 从关系库重新加载全部路由到 Redis 中，会先删除所有路由再全部重新加入，用于路由组织逻辑变更
 */
export async function removeLoadRoute() {
  return gatewayRequestClient.get<RouteMessageContent>(
    Api.RemoveLoadRoute,
  );
}

/**
 * 重载单个路由
 * 重新加载单个路由，从数据库读取单个路由到 Redis，然后再进行路由刷新，同时通知其他节点刷新路由
 * @param businessId 业务系统ID
 * @param businessInterfaceId 业务接口ID
 */
export async function reloadSingleRoute(businessId: string, businessInterfaceId: string) {
  return gatewayRequestClient.get<RouteMessageContent>(
    Api.ReloadSingleRoute.replace('{businessId}', businessId).replace('{businessInterfaceId}', businessInterfaceId),
  );
}
