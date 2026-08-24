import type { AxiosRequestConfig } from 'axios';
import { useAccessStore } from '@vben/stores';
import { authRequestClient } from '#/api/request';

export namespace AuthApi {
  /** 登录接口参数 */
  export interface LoginParams {
    password?: string;
    username?: string;
  }

  /** 登录接口返回值 */
  export interface LoginResult {
    access_token: string;
    refresh_token: string;
    id_token: string;
    token_type?: string;
    expires_in?: number;
  }

  export type RefreshTokenResult = LoginResult;
}

/**
 * 登录
 */
export async function loginApi(username: string, password: string) {
  console.warn("=========login==============");
  const formData = new FormData();
  formData.append('grant_type', 'password');
  formData.append('username', username);
  formData.append('password', password);
  formData.append('scope', 'openid userinfo.menu');
  const finalConfig: AxiosRequestConfig = {
    headers: {
      Authorization: `Basic ${window.btoa('sys:sys')}`,
      'Content-Type': 'application/x-www-form-urlencoded',
      ignoreCancelToken: true,
    },
    withCredentials: false,
  };
  return authRequestClient.post<AuthApi.LoginResult>(
    '/oauth/oauth2/token',
    formData,
    finalConfig,
  );
}

/**
 * 刷新accessToken
 */
export async function refreshTokenApi() {
  const accessStore = useAccessStore();
  const refreshToken = accessStore.refreshToken;
  if (!refreshToken) {
    throw new Error('当前无可用的 refresh_token');
  }
  const formData = new FormData();
  formData.append('grant_type', 'refresh_token');
  formData.append('refresh_token', refreshToken);
  const finalConfig: AxiosRequestConfig = {
    headers: {
      Authorization: `Basic ${window.btoa('sys:sys')}`,
      'Content-Type': 'application/x-www-form-urlencoded',
      ignoreCancelToken: true,
    },
    withCredentials: false,
  };
  return authRequestClient.post<AuthApi.RefreshTokenResult>(
    '/oauth/oauth2/token',
    formData,
    finalConfig,
  );
}

/**
 * 退出登录
 */
export async function logoutApi() {
  return authRequestClient.post('/oauth/logout', {
    withCredentials: true,
  });
}

/**
 * 获取用户权限码
 */
export async function getAccessCodesApi() {
  // return requestClient.get<string[]>('/oauth/codes');
  // 这里暂时返回空数组，后续需要根据实际情况返回权限码
  return [];
}
