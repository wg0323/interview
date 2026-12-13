import Cookies from "js-cookie";
import { useUserStoreHook } from "@/store/modules/user";
import { storageLocal, isString, isIncludeAllChildren } from "@pureadmin/utils";

export interface DataInfo<T> {
  /** token */
  accessToken: string;
  /** `accessToken`的过期时间（时间戳） */
  expires: T;
  /** body 模式才有；cookie 模式为空 */
  refreshToken?: string;
  /** 头像 */
  avatar?: string;
  /** 用户名 */
  username?: string;
  /** 昵称 */
  nickname?: string;
  /** 当前登录用户的角色 */
  roles?: Array<string>;
  /** 当前登录用户的按钮级别权限 */
  permissions?: Array<string>;
}

export const userKey = "user-info";
/**
 * 通过`multiple-tabs`是否在`cookie`中，判断用户是否已经登录系统，
 * 从而支持多标签页打开已经登录的系统后无需再登录。
 * 浏览器完全关闭后`multiple-tabs`将自动从`cookie`中销毁，
 * 再次打开浏览器需要重新登录系统
 * */
export const multipleTabsKey = "multiple-tabs";

/** access token 只放内存，刷新页面后由 HttpOnly refresh Cookie 换新 */
let accessToken = "";
let accessExpires = 0;

export function getAccessToken(): string {
  return accessToken;
}

/** 预留 30 秒提前量，避免请求在途中过期 */
export function isAccessTokenExpired(): boolean {
  return !accessToken || accessExpires - Date.now() <= 30000;
}

export function setAccessToken(token: string, expiresInSeconds: number): void {
  accessToken = token;
  accessExpires = Date.now() + expiresInSeconds * 1000;
}

export function clearAccessToken(): void {
  accessToken = "";
  accessExpires = 0;
}

/** 登录成功后写入内存 token、登录标记与本地用户信息 */
export function setToken(data: DataInfo<Date>) {
  const expires = new Date(data.expires).getTime();
  accessToken = data.accessToken;
  accessExpires = Number.isFinite(expires) ? expires : 0;

  const { isRemembered, loginDay } = useUserStoreHook();
  Cookies.set(
    multipleTabsKey,
    "true",
    isRemembered
      ? {
          expires: loginDay
        }
      : {}
  );

  const stored = storageLocal().getItem<DataInfo<number>>(userKey);
  const userInfo = {
    avatar: data.avatar ?? stored?.avatar ?? "",
    username: data.username ?? stored?.username ?? "",
    nickname: data.nickname ?? stored?.nickname ?? "",
    roles: data.roles ?? stored?.roles ?? [],
    permissions: data.permissions ?? stored?.permissions ?? []
  };
  useUserStoreHook().SET_AVATAR(userInfo.avatar);
  useUserStoreHook().SET_USERNAME(userInfo.username);
  useUserStoreHook().SET_NICKNAME(userInfo.nickname);
  useUserStoreHook().SET_ROLES(userInfo.roles);
  useUserStoreHook().SET_PERMS(userInfo.permissions);
  storageLocal().setItem(userKey, userInfo);
}

/** 删除内存 token、登录标记与本地用户信息 */
export function removeToken() {
  clearAccessToken();
  Cookies.remove(multipleTabsKey);
  storageLocal().removeItem(userKey);
}

/** 格式化token（jwt格式） */
export const formatToken = (token: string): string => {
  return "Bearer " + token;
};

/** 是否有按钮级别的权限（根据登录接口返回的`permissions`字段进行判断）*/
export const hasPerms = (value: string | Array<string>): boolean => {
  if (!value) return false;
  const allPerms = "*:*:*";
  const { permissions } = useUserStoreHook();
  if (!permissions) return false;
  if (permissions.length === 1 && permissions[0] === allPerms) return true;
  const isAuths = isString(value)
    ? permissions.includes(value)
    : isIncludeAllChildren(value, permissions);
  return isAuths ? true : false;
};
