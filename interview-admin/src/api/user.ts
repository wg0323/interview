import { http } from "@/utils/http";

export type UserResult = {
  success: boolean;
  data: {
    /** 头像 */
    avatar: string;
    /** 用户名 */
    username: string;
    /** 昵称 */
    nickname: string;
    /** 当前登录用户的角色 */
    roles: Array<string>;
    /** 按钮级别权限 */
    permissions: Array<string>;
    /** `token` */
    accessToken: string;
    /** body 模式才有；管理端走 HttpOnly Cookie，固定为空 */
    refreshToken: string;
    /** `accessToken`的过期时间 */
    expires: Date;
  };
};

type AdminLoginPayload = {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: {
    id: string;
    clientId: string;
    displayName: string;
  };
};

/** 登录：starter 返回 accessToken + 用户摘要，refreshToken 写入 HttpOnly Cookie */
export const getLogin = async (data?: {
  username: string;
  password: string;
}): Promise<UserResult> => {
  const res = await http.request<{ success: boolean; data: AdminLoginPayload }>(
    "post",
    "/api/admin/auth/login",
    { data: { grantType: "password", ...data } }
  );
  const payload = res.data;
  return {
    success: true,
    data: {
      avatar: "",
      username: payload.user.displayName,
      nickname: payload.user.displayName,
      roles: ["admin"],
      permissions: [],
      accessToken: payload.accessToken,
      refreshToken: "",
      expires: new Date(Date.now() + payload.expiresIn * 1000)
    }
  };
};

/** 登出：撤销当前会话并清除 refresh Cookie */
export const logoutApi = () => {
  return http.request<{ success: boolean }>("post", "/api/admin/auth/logout");
};
