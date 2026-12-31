import type {
  AccessLogPageListModel,
  AccessLogPageParams,
  LoginLogPageListModel,
  LoginLogPageParams,
} from './model';

import { gatewayRequestClient } from '../request';

enum Api {
  AccessPage = '/api/log/access/page',
  LoginPage = '/api/log/login/page',
}

/**
 * 分页查询访问日志
 * 对应后端 LogController.queryAccessPagesLogs (@GetMapping("/api/log/access/page"))
 *
 * @param params 访问日志分页查询条件 (支持客户端ID、访问路径、登录账号、机构代码、请求方法、起止时间等)
 * @returns 分页日志列表，包含关键项及详细字段 (用于模态框展示完整信息)
 */
export async function pageAccessLogs(params?: AccessLogPageParams) {
  return gatewayRequestClient.get<AccessLogPageListModel>(Api.AccessPage, {
    params,
  });
}

/**
 * 分页查询登录日志
 * 对应后端 LogController.queryLoginPagesLogs (@GetMapping("/api/log/login/page"))
 *
 * @param params 登录日志分页查询条件 (支持客户端ID、登录账号、机构代码、起止时间等)
 * @returns 分页登录日志列表，包含关键项及详细字段 (用于模态框展示完整信息)
 */
export async function pageLoginLogs(params?: LoginLogPageParams) {
  return gatewayRequestClient.get<LoginLogPageListModel>(Api.LoginPage, {
    params,
  });
}

// 兼容与后端控制器同名的方法导出
export const queryAccessPagesLogs = pageAccessLogs;
export const queryLoginPagesLogs = pageLoginLogs;
