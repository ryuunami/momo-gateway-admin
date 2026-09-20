import type { ConfCodeItem } from './model/ConfCodeModel';
import { gatewayRequestClient } from '../request';
import { CodeTypeEnum } from './model/ConfCodeModel';

export { CodeTypeEnum };
export * from './model/ConfCodeModel';

enum Api {
  ConfCodeByType = '/gateway/conf/code/{type}',
}

/**
 * 根据代码表标识查询码表数据
 * @param type 代码表标识，参照 CodeTypeEnum 枚举或字符串
 */
export async function getCodeDataByType(type: CodeTypeEnum | string) {
  return gatewayRequestClient.get<ConfCodeItem[]>(
    Api.ConfCodeByType.replace('{type}', type),
  );
}
