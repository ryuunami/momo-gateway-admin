/**
 * 该文件可自行根据业务逻辑进行调整
 */
import type { RequestClientOptions } from '@vben/request';

import { useAppConfig } from '@vben/hooks';
import { preferences } from '@vben/preferences';
import {
  authenticateResponseInterceptor,
  defaultResponseInterceptor,
  errorMessageResponseInterceptor,
  RequestClient,
} from '@vben/request';
import { useAccessStore } from '@vben/stores';

import { message } from '#/adapter/tdesign';
import { useAuthStore } from '#/store';

import { refreshTokenApi } from './core';

const { authURL, gatewayURL, taskURL } = useAppConfig(
  import.meta.env,
  import.meta.env.PROD,
);

/**
 * 重新认证逻辑
 */
async function doReAuthenticate() {
  console.warn('Access token or refresh token is invalid or expired. ');
  const accessStore = useAccessStore();
  const authStore = useAuthStore();
  accessStore.setAccessToken(null);
  if (
    preferences.app.loginExpiredMode === 'modal' &&
    accessStore.isAccessChecked
  ) {
    accessStore.setLoginExpired(true);
  } else {
    await authStore.logout();
  }
}

/**
 * 刷新token逻辑
 */
async function doRefreshToken() {
  const accessStore = useAccessStore();
  const resp: any = await refreshTokenApi();
  const newToken = resp.access_token || resp.accessToken;
  accessStore.setAccessToken(newToken);
  const newRefreshToken = resp.refresh_token || resp.refreshToken;
  if (newRefreshToken) {
    accessStore.setRefreshToken(newRefreshToken);
  }
  return newToken;
}

function formatToken(token: null | string) {
  return token ? `Bearer ${token}` : null;
}

function createRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
    // 设置较长的超时时间，防止长时间请求超时（5分钟）
    timeout: 300_000,
  });

  // 请求头处理
  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();

      if (!config.headers.Authorization || (config as any).__isRetryRequest) {
        config.headers.Authorization = formatToken(accessStore.accessToken);
      }
      
      config.headers['Accept-Language'] = preferences.app.locale;
      // 分页参数转换，前后端适配
      const newParams: any = {};
      const params = config.params || {};
      Object.keys(params).forEach((k) => {
        if (k === 'page') {
          newParams.number = params[k];
        } else if (k === 'pageSize') {
          newParams.size = params[k];
        } else {
          newParams[k] = params[k];
        }
      });

      config.params = Object.assign(newParams || {});
      return config;
    },
  });

    // response数据解构
  client.addResponseInterceptor<any>({
    fulfilled: (response) => {
      const { data: responseData, status } = response;
      // const { code, data } = responseData;
      if (status >= 200 && status < 400) {
        if (responseData.page) {
          // items为分页请求中，数据存储字段
          const result: any = { 
            total: responseData.page.totalElements, 
            size: responseData.page.size, 
            items: responseData.content,
          };
          return result;
        } else {
          return responseData;
        }
      }

      throw Object.assign({}, response, { response });
    },
  });

  // token过期的处理
  client.addResponseInterceptor(
    authenticateResponseInterceptor({
      client,
      doReAuthenticate,
      doRefreshToken,
      enableRefreshToken: () => preferences.app.enableRefreshToken,
      formatToken,
    }),
  );

  // 通用的错误处理,如果没有进入上面的错误处理逻辑，就会进入这里
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      // 这里可以根据业务进行定制,你可以拿到 error 内的信息进行定制化处理，根据不同的 code 做不同的提示，而不是直接使用 message.error 提示 msg
      // 当前mock接口返回的错误字段是 error 或者 message
      const responseData = error?.response?.data ?? {};
      console.log(JSON.stringify(responseData));
      const errorMessage = responseData?.detail ?? responseData?.title ?? '';
      // 如果没有错误信息，则会根据状态码进行提示
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

/**
 * Schedule Admin 专用请求客户端：
 * 1. 复用当前系统 OAuth2 Bearer Token 与自动刷新机制；
 * 2. 保持原样透传 page/size 查询参数（不改写为 number/size）；
 * 3. 按 Schedule Admin 的 ApiResponse({ code: 0, message, data }) 结构解包数据。
 */
function createScheduleRequestClient(
  baseURL: string,
  options?: RequestClientOptions,
) {
  const client = new RequestClient({
    ...options,
    baseURL,
    responseReturn: 'data',
    timeout: 300_000,
  });

  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();

      if (!config.headers.Authorization || (config as any).__isRetryRequest) {
        config.headers.Authorization = formatToken(accessStore.accessToken);
      }

      config.headers['Accept-Language'] = preferences.app.locale;
      return config;
    },
  });

  client.addResponseInterceptor(
    defaultResponseInterceptor({
      codeField: 'code',
      dataField: 'data',
      successCode: 0,
    }),
  );

  client.addResponseInterceptor(
    authenticateResponseInterceptor({
      client,
      doReAuthenticate,
      doRefreshToken,
      enableRefreshToken: () => preferences.app.enableRefreshToken,
      formatToken,
    }),
  );

  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      const responseData = error?.response?.data ?? {};
      const errorMessage =
        responseData?.message ??
        responseData?.detail ??
        responseData?.title ??
        responseData?.error ??
        '';
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

function createBaseRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
    timeout: 300_000,
  });

  // response数据解构
  client.addResponseInterceptor<any>({
    fulfilled: (response) => {
      const { data: responseData, status } = response;
      if (status >= 200 && status < 400) {
        return responseData;
      }
      throw Object.assign({}, response, { response });
    },
  });

  // 通用的错误处理
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      const responseData = error?.response?.data ?? {};
      const errorMessage =
        responseData?.detail ??
        responseData?.title ??
        responseData?.message ??
        responseData?.error_description ??
        responseData?.error ??
        '';
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

const normalizedTaskURL = (taskURL || '').replace(/\/+$/, '');

export const authRequestClient = createRequestClient(authURL);

export const gatewayRequestClient = createRequestClient(gatewayURL);

export const taskRequestClient = createRequestClient(taskURL);

export const scheduleRequestClient = createScheduleRequestClient(
  `${normalizedTaskURL}/task/schedule-admin/api`,
);

export const baseAuthRequestClient = createBaseRequestClient(authURL);

