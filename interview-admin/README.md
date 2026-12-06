# 面试题库管理后台（interview-admin）

管理后台前端，基于 [vue-pure-admin 精简版](https://github.com/pure-admin/pure-admin-thin) 6.2.0（MIT）搭建，保留其布局、路由、请求与主题能力。

**当前阶段：静态稿（M3-7 第一步）**。页面数据全部为本地示例，不调用后端；登录页提供「静态稿预览入口（免登录）」用于评审。效果图确认后再接 `/api/admin/**`。

## 技术栈

| 维度 | 选型 |
| --- | --- |
| 框架 | Vue 3.5 + Vite 7 |
| 语言 | TypeScript |
| UI | Element Plus 2.11.x |
| 路由 | Vue Router 4（Hash 模式） |
| 状态 | Pinia |
| 请求 | Axios 二次封装（`src/utils/http`） |
| 样式 | SCSS + Tailwind |
| 包管理 | pnpm（Corepack） |

## 启动与构建

```bash
cd interview-admin
corepack pnpm install
corepack pnpm dev        # http://localhost:8848
corepack pnpm typecheck  # tsc + vue-tsc
corepack pnpm build      # 产物 dist/
```

部署：`dist/` 作为静态站点托管，`/api/admin` 反向代理到后端 `http://<backend>:8080`。

## 页面（10）

| 路由 | 页面 | 对应后端接口 |
| --- | --- | --- |
| `/login` | 登录 | `POST /api/admin/auth/login` |
| `/experience` | 面经审核 | `GET /api/admin/experiences`、`/{id}`、`approve`、`reject`、`offline` |
| `/comment` | 评论审核 | `GET /api/admin/comments`、`/{id}/moderate` |
| `/correction` | 纠错处理 | `GET /api/admin/corrections`、`POST /api/admin/comments/{id}/correction` |
| `/report` | 举报处置 | `GET /api/admin/reports`、`/{id}/handle` |
| `/user` | 用户管理 | `GET /api/admin/users`、`/{id}`、`/{id}/punish` |
| `/audit` | 操作日志 | `GET /api/admin/audit-logs` |
| `/sensitive` | 敏感词 | `GET/POST /api/admin/sensitive-words`、`PUT|DELETE /{id}` |
| `/category` | 分类管理 | `GET/POST/PUT/DELETE /api/admin/categories` |
| `/question` | 题目管理 | `GET/POST/PUT/DELETE /api/admin/questions` |

## 目录

```
src/
  views/interview/          # 9 个业务页
    components/ListLayout.vue  # 列表页公共骨架（标题/筛选/表格/分页）
  router/modules/interview.ts  # 静态路由与菜单
  layout/                   # 模板布局
  utils/http/               # 请求封装（联调阶段接入）
```

## 静态稿说明

- 数据为 mock，筛选与分页按钮仅展示交互位置，未接查询。
- 登录页「静态稿预览入口」写入本地预览令牌与管理员信息，直接进入 `/experience`；不请求后端。
- 联调阶段需替换：登录接口地址、Axios `baseURL`、各页面 mock 数据与行操作。

## 许可证

模板部分沿用 [MIT © 2020-present, pure-admin](./LICENSE)。
