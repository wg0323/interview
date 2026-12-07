import { reactive } from "vue";
import type { FormRules } from "element-plus";

/** 登录校验：后端管理员密码为 6~64 位任意字符 */
const loginRules = reactive<FormRules>({
  username: [{ required: true, message: "请输入账号", trigger: "blur" }],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, max: 64, message: "密码长度为 6~64 位", trigger: "blur" }
  ]
});

export { loginRules };
