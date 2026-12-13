import Axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type CustomParamsSerializer
} from "axios";
import type {
  PureHttpError,
  RequestMethods,
  PureHttpResponse,
  PureHttpRequestConfig
} from "./types.d";
import { stringify } from "qs";
import {
  formatToken,
  getAccessToken,
  isAccessTokenExpired,
  setAccessToken
} from "@/utils/auth";
import { useUserStoreHook } from "@/store/modules/user";

// 相关配置请参考：www.axios-js.com/zh-cn/docs/#axios-request-config-1
const defaultConfig: AxiosRequestConfig = {
  // 请求超时时间
  timeout: 10000,
  headers: {
    Accept: "application/json, text/plain, */*",
    "Content-Type": "application/json",
    "X-Requested-With": "XMLHttpRequest"
  },
  // 数组格式参数序列化（https://github.com/axios/axios/issues/5142）
  paramsSerializer: {
    serialize: stringify as unknown as CustomParamsSerializer
  }
};

/** 认证接口不参与刷新与登出，避免递归 */
const AUTH_URLS = [/\/login$/, /\/refresh$/, /\/logout$/, /\/logout-all$/];

function isAuthUrl(url?: string): boolean {
  return !!url && AUTH_URLS.some(pattern => pattern.test(url));
}

class PureHttp {
  constructor() {
    this.httpInterceptorsRequest();
    this.httpInterceptorsResponse();
  }

  /** 防止并发刷新`token` */
  private static refreshPromise: Promise<string> | null = null;

  /** 初始化配置对象 */
  private static initConfig: PureHttpRequestConfig = {};

  /** 保存当前`Axios`实例对象 */
  private static axiosInstance: AxiosInstance = Axios.create(defaultConfig);

  /** 用 HttpOnly refresh Cookie 换新的 access token */
  private static requestRefresh(): Promise<string> {
    if (!PureHttp.refreshPromise) {
      PureHttp.refreshPromise = PureHttp.axiosInstance
        .post<any, any>("/api/admin/auth/refresh")
        .then(res => {
          const payload = res?.data;
          if (!payload?.accessToken) {
            throw new Error("刷新登录态失败");
          }
          setAccessToken(payload.accessToken, payload.expiresIn);
          return payload.accessToken as string;
        })
        .finally(() => {
          PureHttp.refreshPromise = null;
        });
    }
    return PureHttp.refreshPromise;
  }

  /** 内存无 token 或即将过期时先刷新 */
  private static ensureAccessToken(): Promise<string> {
    return isAccessTokenExpired()
      ? PureHttp.requestRefresh()
      : Promise.resolve(getAccessToken());
  }

  /** 请求拦截 */
  private httpInterceptorsRequest(): void {
    PureHttp.axiosInstance.interceptors.request.use(
      async (config: PureHttpRequestConfig): Promise<any> => {
        // 优先判断post/get等方法是否传入回调，否则执行初始化设置等回调
        if (typeof config.beforeRequestCallback === "function") {
          config.beforeRequestCallback(config);
          return config;
        }
        if (PureHttp.initConfig.beforeRequestCallback) {
          PureHttp.initConfig.beforeRequestCallback(config);
          return config;
        }
        if (isAuthUrl(config.url)) {
          return config;
        }
        try {
          const token = await PureHttp.ensureAccessToken();
          config.headers["Authorization"] = formatToken(token);
        } catch {
          // 刷新失败时不带 token 继续，由响应 401 统一登出
        }
        return config;
      },
      error => {
        return Promise.reject(error);
      }
    );
  }

  /** 响应拦截 */
  private httpInterceptorsResponse(): void {
    const instance = PureHttp.axiosInstance;
    instance.interceptors.response.use(
      (response: PureHttpResponse) => {
        const $config = response.config;
        const body: any = response.data;
        // 后端统一响应体 { code, message, data } 适配为 success + data
        if (
          body &&
          typeof body.code === "number" &&
          Object.prototype.hasOwnProperty.call(body, "message")
        ) {
          if (body.code === 0) {
            return {
              success: true,
              code: body.code,
              message: body.message,
              data: body.data
            };
          }
          if ((body.code === 40100 || body.code === 40101) && !isAuthUrl($config.url)) {
            useUserStoreHook().logOut();
          }
          const bizError: any = new Error(body.message || "请求失败");
          bizError.code = body.code;
          return Promise.reject(bizError);
        }
        // 优先判断post/get等方法是否传入回调，否则执行初始化设置等回调
        if (typeof $config.beforeResponseCallback === "function") {
          $config.beforeResponseCallback(response);
          return response.data;
        }
        if (PureHttp.initConfig.beforeResponseCallback) {
          PureHttp.initConfig.beforeResponseCallback(response);
          return response.data;
        }
        return response.data;
      },
      async (error: PureHttpError) => {
        const $error = error;
        $error.isCancelRequest = Axios.isCancel($error);
        const config: any = $error.config;
        if (
          $error.response?.status === 401 &&
          config &&
          !isAuthUrl(config.url)
        ) {
          // access 过期：刷新一次后重放原请求；已重放过则直接登出
          if (!config.__isRetryRequest) {
            config.__isRetryRequest = true;
            try {
              const token = await PureHttp.requestRefresh();
              config.headers = config.headers ?? {};
              config.headers["Authorization"] = formatToken(token);
              return PureHttp.axiosInstance.request(config);
            } catch {
              // 刷新失败，落回登录页
            }
          }
          useUserStoreHook().logOut();
        }
        const payload: any = $error.response?.data;
        if (payload && typeof payload.code === "number") {
          const bizError: any = new Error(payload.message || "请求失败");
          bizError.code = payload.code;
          return Promise.reject(bizError);
        }
        // 所有的响应异常 区分来源为取消请求/非取消请求
        return Promise.reject($error);
      }
    );
  }

  /** 通用请求工具函数 */
  public request<T>(
    method: RequestMethods,
    url: string,
    param?: AxiosRequestConfig,
    axiosConfig?: PureHttpRequestConfig
  ): Promise<T> {
    const config = {
      method,
      url,
      ...param,
      ...axiosConfig
    } as PureHttpRequestConfig;

    // 单独处理自定义请求/响应回调
    return new Promise((resolve, reject) => {
      PureHttp.axiosInstance
        .request(config)
        .then((response: undefined) => {
          resolve(response);
        })
        .catch(error => {
          reject(error);
        });
    });
  }

  /** 单独抽离的`post`工具函数 */
  public post<T, P>(
    url: string,
    params?: AxiosRequestConfig<P>,
    config?: PureHttpRequestConfig
  ): Promise<T> {
    return this.request<T>("post", url, params, config);
  }

  /** 单独抽离的`get`工具函数 */
  public get<T, P>(
    url: string,
    params?: AxiosRequestConfig<P>,
    config?: PureHttpRequestConfig
  ): Promise<T> {
    return this.request<T>("get", url, params, config);
  }
}

export const http = new PureHttp();
