# 面试题库管理后台（interview-admin）

管理后台前端，基于 [vue-pure-admin 精简版](https://github.com/pure-admin/pure-admin-thin) 6.2.0（MIT）搭建，保留其布局、路由、请求与主题能力。

**当前阶段：联调中**。11 页均已接真实接口（含题库导入）；其余为运维与合规工作。开发环境通过 Vite 代理 `/api` → `http://127.0.0.1:8080`。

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
| `/import` | 题库导入（M4） | `POST /api/admin/imports/preview`、`/commit` |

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

- 登录：`admin / 123456`（后端种子账号），登录后进入 `/experience`。
- 11 页均已接真实接口；写操作自动带 `Idempotency-Key` 与 `Content-Digest`。
- 题库导入仅支持 Markdown：预览不写库；提交按 `source_question_id` 幂等；答案含 `images/...` 本地图片引用会被拒绝，需先转 URL。
- 题目答案使用 `md-editor-v3` 7.x（MIT）：Markdown 源码、分屏预览、表格/代码高亮、目录；「插入图片」走 `/api/admin/storage/images/presign` 预签名直传 MinIO 后插入图片链接。
- 面经详情弹窗已接详情接口；作者端面经编辑入口待补（app 详情未暴露补充题）。

## 许可证

模板部分沿用 [MIT © 2020-present, pure-admin](./LICENSE)。
