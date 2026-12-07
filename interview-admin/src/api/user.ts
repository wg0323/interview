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
    /** 用于调用刷新`accessToken`的接口时所需的`token` */
    refreshToken: string;
    /** `accessToken`的过期时间 */
    expires: Date;
  };
};

export type RefreshTokenResult = {
  success: boolean;
  data: {
    accessToken: string;
    refreshToken: string;
    expires: Date;
  };
};

type AdminLoginPayload = {
  accessToken: string;
  expiresIn: number;
  admin: {
    id: string;
    username: string;
  };
};

/** 登录：管理员接口返回 token 与管理员信息，这里适配成模板的用户结构 */
export const getLogin = async (data?: {
  username: string;
  password: string;
}): Promise<UserResult> => {
  const res = await http.request<{ success: boolean; data: AdminLoginPayload }>(
    "post",
    "/api/admin/auth/login",
    { data }
  );
  const payload = res.data;
  return {
    success: true,
    data: {
      avatar: "",
      username: payload.admin.username,
      nickname: payload.admin.username,
      roles: ["admin"],
      permissions: [],
      accessToken: payload.accessToken,
      refreshToken: "",
      expires: new Date(Date.now() + payload.expiresIn * 1000)
    }
  };
};

/** 刷新`token`（当前后端未提供，保留模板占位） */
export const refreshTokenApi = (data?: object) => {
  return http.request<RefreshTokenResult>("post", "/refresh-token", { data });
};
