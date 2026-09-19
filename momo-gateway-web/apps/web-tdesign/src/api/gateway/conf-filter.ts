import type {
  FilterContent,
  FilterItem,
  FilterPageListModel,
  FilterPageParams,
  FilterRelationOrgParams,
} from './model/ConfFilterModel';

import { gatewayRequestClient } from '../request';

enum Api {
  FilterAdd = '/gateway/conf/filter/add',
  FilterById = '/gateway/conf/filter/{id}',
  FilterEnable = '/gateway/conf/filter/{id}/{enable}',
  FilterOrgan = '/gateway/conf/filter/organ',
  FilterPages = '/gateway/conf/filter/pages',
}

/**
 * 根据id取得过滤配置信息（包含关联列表）
 */
export async function getFilter(id: string) {
  return gatewayRequestClient.get<FilterContent>(
    Api.FilterById.replace('{id}', id),
  );
}

/**
 * 过滤配置信息分页列表查询
 */
export async function pageFilter(params?: FilterPageParams) {
  return gatewayRequestClient.get<FilterPageListModel>(
    Api.FilterPages,
    { params },
  );
}

/**
 * 新增过滤配置信息（包含关联列表）
 */
export async function addFilter(data: FilterItem) {
  return gatewayRequestClient.post<FilterContent>(
    Api.FilterAdd,
    data,
  );
}

/**
 * 组织机构过滤关联信息（根据机构批量组织过滤关联信息）
 */
export async function organFilterRelation(data: FilterRelationOrgParams) {
  return gatewayRequestClient.post<void>(
    Api.FilterOrgan,
    data,
  );
}

/**
 * 保存/更新过滤配置信息（包含关联列表）
 */
export async function updateFilter(id: string, data: FilterItem) {
  return gatewayRequestClient.put<void>(
    Api.FilterById.replace('{id}', id),
    data,
  );
}

/**
 * 删除过滤配置信息（级联删除关联列表）
 */
export async function deleteFilter(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.FilterById.replace('{id}', id),
  );
}

/**
 * 修改过滤配置启用状态
 * @param id 过滤配置ID
 * @param enable 是否启用（0：禁用，1：启用）
 */
export async function changeFilterEnable(id: string, enable: string) {
  return gatewayRequestClient.put<void>(
    Api.FilterEnable.replace('{id}', id).replace('{enable}', enable),
  );
}
