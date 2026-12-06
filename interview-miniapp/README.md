# Java 面试题库小程序

基于 uni-app Vue3 + Vite + TypeScript 的微信小程序，覆盖首页、分类、题库、搜索、题目详情与 M3 页面壳。

## 技术栈

| 项 | 选型 | 版本 |
| --- | --- | --- |
| 框架 | uni-app Vue3 + Vite | 模板 `uni-preset-vue#vite-ts` |
| 语言 | TypeScript | 模板自带 |
| UI | uview-plus | 3.8.138（锁定，不升级） |
| Markdown | markdown-it + mp-html | markdown-it 15.0.3 / mp-html 2.5.2 |
| 摘要 | js-sha256 | 1.1.0 |
| 状态 | Pinia | 2.3.1 |
| 包管理 | pnpm（Corepack 项目内固定） | 12.15.0 |

## 环境要求

- Node.js 22（实测 22.22.2）
- Corepack 0.34.6（不安装全局 pnpm）
- 微信开发者工具
- 后端 `http://127.0.0.1:8080`、MinIO `http://127.0.0.1:9000` 可访问

## 快速开始

```bash
cd interview-miniapp
corepack pnpm install
corepack pnpm dev:mp-weixin
```

微信开发者工具导入 `interview-miniapp/dist/dev/mp-weixin`，AppID 使用 `wxa4bcf3ff846e14d3`，开发阶段关闭“合法域名校验”。

生产构建：

```bash
corepack pnpm build:mp-weixin
corepack pnpm type-check
```

## 配置说明

- `src/config/index.ts`：后端地址 `baseUrl`，默认 `http://127.0.0.1:8080`。
- `src/manifest.json`：小程序 AppID 与 `urlCheck`。
- `src/pages.json`：14 页路由、原生 tabBar、uview-plus easycom。
- 登录：启动时 `uni.login` 换 code 调 `POST /api/app/auth/login`；拿不到 code 时，用 `--wechat.mock-enabled=true` 启动后端临时走 UI。
- 写接口：请求层自动生成 `Idempotency-Key` 与 `Content-Digest`，重试时复用同一 key。

## 目录结构

```text
interview-miniapp/
├── src/
│   ├── api/                 # 按模块拆分的接口
│   ├── components/          # MarkdownRenderer、QuestionCard、EmptyState 等
│   ├── config/              # 环境配置
│   ├── pages/               # 14 页
│   ├── static/              # 15 张分类图、tabBar 图标、默认头像
│   ├── store/               # Pinia 用户态
│   ├── styles/              # 全局样式
│   ├── types/               # API 类型
│   ├── utils/               # request、幂等、Markdown、格式化
│   ├── App.vue
│   ├── main.ts
│   ├── manifest.json
│   ├── pages.json
│   └── uni.scss
├── package.json
├── pnpm-lock.yaml
├── pnpm-workspace.yaml      # pnpm 构建脚本白名单
├── tsconfig.json
├── vite.config.ts
└── README.md
```

## 页面

- 真实数据：首页、分类详情、题库、搜索、题目详情、我的资料卡。
- M3 页面壳：题单生成、题单页、面经列表、面经详情、发布面经、我的面经、我的评论、我的消息。
- 组件：`MarkdownRenderer`（mp-html + markdown-it + 代码块复制）、`QuestionCard`、`ExperienceCard`、`EmptyState`、`BindPhoneModal`、`ImageUpload`。

## 渲染说明

- 题目详情按「回答重点 / 扩展知识 / 面试官追问 / 补充问答」分段，首屏只渲染回答重点。
- 无分节的答案整篇作为回答重点渲染（202/284，最长 1023 字）。
- 代码块由 `CodeBlock` 渲染并提供复制；表格横向滚动；图片 100% 宽、懒加载、点击预览。
- 搜索结果高亮只接受 `<mark>`，其余 HTML 由服务端转义。

## 已知边界

- 分类图暂用本地 PNG 占位；`category.image_url` 为空，M4 补 15 张 MinIO 图。
- 题库标签筛选、发布面经标签、手机号绑定、评论/纠错/题单/通知接口属 M3。
- 开发地址 `127.0.0.1` 仅开发者工具可用；真机需 HTTPS 与合法域名。
