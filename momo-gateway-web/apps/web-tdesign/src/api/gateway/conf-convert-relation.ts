import type {
  ConvertRelationContent,
  ConvertRelationItem,
  ConvertRelationPageListModel,
  ConvertRelationPageParams,
} from './model/ConfConvertRelationModel';

import { gatewayRequestClient } from '../request';

enum Api {
  ConvertRelationAdd = '/gateway/conf/convert/relation/add',
  ConvertRelationById = '/gateway/conf/convert/relation/{id}',
  ConvertRelationEnable = '/gateway/conf/convert/relation/{id}/{enable}',
  ConvertRelationPages = '/gateway/conf/convert/relation/pages',
}

/**
 * 根据id取得转换关联信息
 */
export async function getConvertRelation(id: string) {
  return gatewayRequestClient.get<ConvertRelationContent>(
    Api.ConvertRelationById.replace('{id}', id),
  );
}

/**
 * 转换关联信息分页列表查询
 */
export async function pageConvertRelation(params?: ConvertRelationPageParams) {
  return gatewayRequestClient.get<ConvertRelationPageListModel>(
    Api.ConvertRelationPages,
    { params },
  );
}

/**
 * 新增转换关联信息
 */
export async function addConvertRelation(data: ConvertRelationItem) {
  return gatewayRequestClient.post<ConvertRelationContent>(
    Api.ConvertRelationAdd,
    data,
  );
}

/**
 * 保存/更新转换关联信息
 */
export async function updateConvertRelation(id: string, data: ConvertRelationItem) {
  return gatewayRequestClient.put<void>(
    Api.ConvertRelationById.replace('{id}', id),
    data,
  );
}

/**
 * 删除转换关联信息
 */
export async function deleteConvertRelation(id: string) {
  return gatewayRequestClient.delete<void>(
    Api.ConvertRelationById.replace('{id}', id),
  );
}

/**
 * 修改转换关联状态
 * @param id 转换关联信息ID
 * @param enable 是否启用（0：禁用，1：启用）
 */
export async function changeConvertRelationEnable(id: string, enable: string) {
  return gatewayRequestClient.put<void>(
    Api.ConvertRelationEnable.replace('{id}', id).replace('{enable}', enable),
  );
}
