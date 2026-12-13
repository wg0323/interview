# Java 面试题库

> 面向 Java 后端求职者的公益题库工具，提供分类题库、Markdown 参考答案、模拟题单与真实面经；微信小程序 + 管理后台 + Spring Boot 后端。

## 📋 目录

- [项目简介](#项目简介)
- [界面预览](#界面预览)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [常用命令](#常用命令)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [API 文档](#api-文档)
- [常见问题](#常见问题)

## 项目简介

题库内容已抓取并整理为 15 个分类、284 道题、188 张答案图片，答案统一为 Markdown。产品只做浏览、搜索、题单与面经，不做会员、支付与 AI 生成。

### 核心功能

- [x] 后端四模块骨架：parent + common + framework + server
- [x] 统一响应体、业务异常、全局异常处理、Long 转字符串、分页插件
- [x] auth-starter 1.1.0 双入口：管理员密码登录（HttpOnly refresh Cookie）、小程序微信免密登录（body refresh）、refresh 轮换 + 会话撤销 + 账号状态校验
- [x] 题库导入：284 题入库、188 张图片转 JPG 入 MinIO
- [x] 分类与题目只读接口（`/api/app/**`），后台分类/题目 CRUD 与标签查询（`/api/admin/**`）
- [x] 写接口幂等（`Idempotency-Key` + `Content-Digest`）与 Knife4j 注解
- [x] 搜索：Elasticsearch 7.12.1 + IK，`search_outbox` 同步、别名与 `/api/app/search`（后台重建后置 M4）
- [x] 上传：`StorageService` + 头像/分类图 presign、头像绑定与大小/归属校验
- [x] 小程序账号能力：手机号绑定/换绑（短信 mock）、昵称修改、账号注销
- [x] 题单：随机生成 5/10/20 题、快照落库、复制与分享；生成需登录，分享页免登录
- [x] 面经：列表/详情/发布/点赞/删除，先审后发；后台审核通过/驳回/下架并写审计日志
- [x] 评论与纠错：题目纠错四类 + 已修正/不采纳闭环、面经评论与一级回复、删除级联；后台审核、风险标记与纠错聚合
- [x] 通知与举报：评论回复/审核/纠错/举报四类站内消息、未读角标与全部已读；面经与评论举报，违法违规即隐藏，处置可处罚并通知举报人
- [x] 后台管理 API：题目/分类 CRUD、面经审核、评论审核与纠错、举报处置、用户检索与处罚、操作日志、敏感词维护
- [ ] 小程序：消息页与举报入口已接；剩余为管理后台 UI（M3-7）与真机验收
- [x] 管理后台 UI：`interview-admin` 11 页已接 `/api/admin`（登录、面经、评论、纠错、举报、用户、敏感词、分类、题目、日志、题库导入）
- [x] M4 进度：MySQL 备份/恢复实测；`/api/health`、Nginx 配置与临时容器验证；后台 Markdown 导入；题目 AI 答案校对工具（124 项测试）。Windows 主机跳过 systemd 验证
- [ ] 待人工执行：202 道 AI 补写题抽检标注；M4-5 合规材料与全量验收
- [x] M3 验收：后端 116 项测试、小程序与后台构建均通过；tech-design 已同步 v0.6
- [ ] 已知缺口：小程序作者端面经编辑入口（需先让 app 详情返回补充题）
- [ ] 管理后台：题目、分类、面经审核、评论/纠错、举报、用户、导入、设置

## 界面预览

小程序端覆盖首页聚合、题库筛选、题目详情、全文搜索与面经发布；管理后台支持面经审核与题目 Markdown 全屏编辑。

### 小程序

| 首页 | 题库 | 题目详情 |
| ---- | ---- | ---- |
| <img src="assets/miniapp-home.png" width="240" alt="小程序首页：分类入口与最新面经" /> | <img src="assets/miniapp-questions.png" width="240" alt="题库列表：分类、难度、题型筛选" /> | <img src="assets/miniapp-question-detail.png" width="240" alt="题目详情：Markdown 答案与配图" /> |

| 搜索 | 面经 | 发布面经 |
| ---- | ---- | ---- |
| <img src="assets/miniapp-search.png" width="240" alt="全文搜索：命中高亮与结果列表" /> | <img src="assets/miniapp-experiences.png" width="240" alt="面经列表：悬浮发布与返回顶部按钮" /> | <img src="assets/miniapp-experience-publish.png" width="240" alt="发布面经：标签折叠选择" /> |

### 管理后台

| 面经审核 | 题目编辑 |
| ---- | ---- |
| <img src="assets/admin-experience-review.png" width="420" alt="后台面经审核列表：通过、驳回、下架" /> | <img src="assets/admin-question-edit.png" width="420" alt="后台题目编辑：Markdown 编辑与实时预览" /> |

## 技术栈

| 分类 | 技术 | 版本 |
| ---- | ---- | ---- |
| 运行环境 | JDK | 17.0.21.1 |
| 构建 | Maven | 3.9.8 |
| 后端框架 | Spring Boot | 3.5.16 |
| 安全 | auth-starter（Spring Security / jjwt） | 1.1.0（6.5.11 / 0.13.0） |
| ORM | MyBatis-Plus | 3.5.19 |
| API 文档 | Knife4j（com.baizhukui fork） | 5.9.2 |
| 数据库 | MySQL | 8.0.37 |
| 缓存 | Redis / Redisson | 8.6.3 / 3.52.0 |
| 搜索 | Elasticsearch + IK | 7.12.1 + 7.12.1 |
| 对象存储 | MinIO（Java SDK） | 8.6.0 |
| 图片转码 | TwelveMonkeys imageio-webp | 3.15.3 |
| 管理后台 | Vue 3 + Vite + TypeScript + Element Plus | Element Plus 2.14.x |
| 小程序 | uni-app Vue3 + TypeScript + uview-plus | uview-plus 3.8.138 |

## 项目结构

```text
interview/
├── .vscode/                  # IDE 配置（本地）
├── .gitignore
├── README.md                 # 全仓库唯一根 README
├── interview-parent/         # 后端 Maven 聚合根，mvn 在此执行
│   ├── pom.xml               # parent：锁版本、-parameters、maven.test.skip
│   ├── interview-common/     # 响应体、异常、常量、枚举、工具
│   ├── interview-framework/  # Web、Security、Jackson、MyBatis-Plus、全局异常
│   └── interview-server/     # 启动类与业务模块；application*.yml、logback-spring.xml
├── interview-miniapp/        # uni-app 小程序
├── interview-admin/          # 管理后台（M3 创建）
├── assets/                   # README 界面预览截图
├── db/                       # 建表与初始化 SQL，人工执行
├── deploy/                   # IK 安装说明、Nginx、环境变量样例
├── docs/                     # PRD、技术方案、题库素材与静态效果图（mockups/）
└── logs/                     # 运行日志（git 忽略）
```

## 环境要求

- JDK 17（实测 17.0.21.1）
- Maven 3.9.x
- MySQL 8.0.37（容器 `mysql-8.0`，3306）
- Redis ≥ 6.2（本机容器 `redis-6.2.6`，6379，当前无密码；auth-starter 需要 `GETDEL`）
- MinIO（容器 `minio`，9000/9001）
- Elasticsearch 7.12.1 + IK 7.12.1（容器 `elasticsearch-7.12.1`，9200）
- Node.js 22 + Corepack（M2 起使用 pnpm）
- 本地 auth-starter 1.1.0（`D:\MyProducts\auth-starter`，提供 `com.example.auth:auth-web`，需先 `mvn install` 到本地仓库；认证依赖 Redis ≥ 6.2 的 `GETDEL`）

## 快速开始

### 后端启动

```bash
# 1. 创建数据库（一次）
docker exec mysql-8.0 mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS interview DEFAULT CHARACTER SET utf8mb4"

# 2. 导入建表与种子数据（一次；管理员初始账号 admin / 123456）
docker cp db/01_schema.sql mysql-8.0:/tmp/01_schema.sql
docker cp db/02_seed.sql mysql-8.0:/tmp/02_seed.sql
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/01_schema.sql"
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/02_seed.sql"

# 3. 执行 M3 增量脚本（一次，只增不改）
docker cp db/03_m3_ddl.sql mysql-8.0:/tmp/03_m3_ddl.sql
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/03_m3_ddl.sql"

# 4. 执行认证建表脚本（一次；auth-starter 1.1.0 三张表）
docker cp db/05_auth_ddl.sql mysql-8.0:/tmp/05_auth_ddl.sql
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/05_auth_ddl.sql"

# 5. 安装本地认证 starter（一次；改过 auth-starter 后需重装）
cd D:\MyProducts\auth-starter
mvn install -Dmaven.test.skip=false
cd D:\MyProducts\interview

# 6. 打包并启动（在 interview-parent 下执行打包）
cd interview-parent
mvn -DskipTests package
cd ..
java -Dfile.encoding=UTF-8 -jar interview-parent/interview-server/target/interview-server-0.1.0-SNAPSHOT.jar

# 7. 健康检查
curl http://localhost:8080/actuator/health
```

数据库脚本在 `db/`，按 `01_schema.sql` → `02_seed.sql` → `03_m3_ddl.sql` → `05_auth_ddl.sql` 顺序人工执行（M4 增量 `04_m4_ddl.sql` 按需），不引入 Flyway/Liquibase。

### 题库导入（一次性）

```bash
# 在 interview-parent 目录执行；root-dir 默认 ../docs/output（即仓库根 docs/output）
cd interview-parent
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=import

# 只解析不写库
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=import --import.dry-run=true

# 只跑一个题库
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=import --import.bank="Java 集合"
```

### 管理后台 / 小程序

`interview-miniapp/` 已创建：uni-app Vue3 + Vite + TypeScript，uview-plus 3.8.138，pnpm 通过 Corepack 在项目内固定。

```bash
cd interview-miniapp
corepack pnpm install
corepack pnpm dev:mp-weixin
```

微信开发者工具导入 `interview-miniapp/dist/dev/mp-weixin`，AppID 使用 `wxa4bcf3ff846e14d3`；开发阶段关闭“合法域名校验”，并确保后端 `8080` 与 MinIO `9000` 可访问。若开发者工具暂时拿不到 `wx.login` 的有效 code，可用 `--wechat.mock-enabled=true` 启动后端临时走 UI。

`interview-admin/` 是 vue-pure-admin 精简版：Vue3 + Vite + TypeScript + Element Plus，已接 `/api/admin`。开发用 `corepack pnpm dev`，必须通过 `http://localhost:8848` 访问（`/api` 代理到 `localhost:8080`，refresh Cookie 的 Origin 校验按主机名比对，用 `127.0.0.1` 会 403）。

## 常用命令

命令类型约定：**编译**＝产出构建物；**启动**＝常驻进程/开发服务器；**监听编译**＝持续编译但不提供服务；**检查**＝只做静态校验；**测试**＝运行用例。

### 后端（在 `interview-parent/` 执行）

| 命令 | 类型 | 含义 |
| ---- | ---- | ---- |
| `mvn -DskipTests package` | 编译 | 编译 `common`/`framework`/`server` 并打可执行 jar：`interview-server/target/interview-server-0.1.0-SNAPSHOT.jar` |
| `mvn clean` | 清理 | 删除各模块 `target/`，下次构建全量重来 |
| `mvn -Dmaven.test.skip=false test` | 测试 | 父 POM 默认跳过测试，必须显式打开；需要本地 MySQL/Redis/ES/MinIO 容器在跑 |
| `mvn -Dmaven.test.skip=false -Dtest=AuthApiTest test` | 测试 | 只跑一个测试类（多类用逗号：`-Dtest=A,B`） |
| `java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar` | 启动 | 启动后端（默认 8080）；加 `--server.port=18080` 换端口，`--wechat.mock-enabled=true` 走微信 mock |
| `java -jar ... --spring.profiles.active=import --import.dry-run=true` | 工具 | 题库导入：`import` profile 不加载 Web 与认证，`dry-run` 只解析不写库；**必须在 `interview-parent/` 下执行**，否则 `import.root-dir=../docs/output` 找不到目录 |

`mvn spring-boot:run` 在 `interview-server` 单模块下会报找不到 `interview-common`/`interview-framework`，先 `mvn -DskipTests package` 或用上面的 jar 启动。

### 认证 starter（在 `D:\MyProducts\auth-starter` 执行）

| 命令 | 类型 | 含义 |
| ---- | ---- | ---- |
| `mvn install -Dmaven.test.skip=false` | 编译 | 把 `auth-core/auth-web/auth-wechat/auth-test` 1.1.0 装进本地 Maven 仓库；**改动 starter 后必须重装，再编译 interview**，否则用的还是旧 jar |
| `AUTH_TEST_LOCAL=true mvn clean test -pl auth-test -am -Dmaven.test.skip=false` | 测试 | 跑 starter 自带一致性用例；默认走 Testcontainers，加 `AUTH_TEST_LOCAL=true` 复用本地 MySQL/Redis |

### 管理后台（在 `interview-admin/` 执行）

| 命令 | 类型 | 含义 |
| ---- | ---- | ---- |
| `corepack pnpm install` | 依赖 | 按 `pnpm-lock.yaml` 安装依赖；`corepack` 负责使用项目固定的 pnpm 版本 |
| `corepack pnpm dev` | 启动 | 启动 Vite 开发服务器（8848），`/api` 代理到 `.env.development` 的 `VITE_API_URL`；**访问 `http://localhost:8848`**，用 `127.0.0.1` 会因 Cookie 的 Origin 校验返回 403 |
| `corepack pnpm build` | 编译 | 生产构建到 `dist/`；部署时需同域反代 `/api` 并启用 HTTPS（`__Secure-` Cookie 的前提） |
| `corepack pnpm typecheck` | 检查 | `tsc --noEmit` + `vue-tsc --noEmit`，只报类型错误不产出文件 |
| `corepack pnpm lint` | 检查 | eslint + prettier + stylelint，带 `--fix` 自动修复 |

### 小程序（在 `interview-miniapp/` 执行）

| 命令 | 类型 | 含义 |
| ---- | ---- | ---- |
| `corepack pnpm install` | 依赖 | 安装 uni-app 依赖 |
| `corepack pnpm dev:mp-weixin` | 监听编译 | uni-app 开发模式**持续编译**到 `dist/dev/mp-weixin`，**不启动服务、没有访问地址**；微信开发者工具导入该目录后点「编译」，改完源码会自动重新编译 |
| `corepack pnpm build:mp-weixin` | 编译 | 一次性生产构建到 `dist/build/mp-weixin`，不监听 |
| `corepack pnpm dev:h5` | 启动 | H5 开发服务器，有本地 URL，浏览器直接打开（只有 H5 的 `dev` 才是服务） |
| `corepack pnpm type-check` | 检查 | `vue-tsc --noEmit`，小程序的类型检查入口 |

小程序登录报文为 `{grantType:"wechat_openid", code, deviceId}`，`deviceId` 首次生成后持久化；改了 `src` 必须重新编译（或让 watch 跑着）后，开发者工具里再编译一次，否则跑的仍是旧产物。

### 数据库脚本（在仓库根执行）

| 命令 | 类型 | 含义 |
| ---- | ---- | ---- |
| `docker cp db/01_schema.sql mysql-8.0:/tmp/01_schema.sql` | 准备 | 把脚本拷进容器（Windows PowerShell 直接 `<` 重定向不可用，必须走 `docker cp`） |
| `docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/01_schema.sql"` | 执行 | 在容器内执行脚本；建表 `01`、种子 `02`、增量 `03`/`04`、认证表 `05` 按此模式依次执行 |
| `docker exec mysql-8.0 mysql -uroot -p123456 -N -e "SHOW TABLES FROM interview LIKE 'auth_%'"` | 检查 | 确认认证三表（`auth_refresh_token`/`auth_user_state`/`auth_audit_log`）已建好 |

## 配置说明

| 配置项 | 说明 | 测试环境值 |
| ---- | ---- | ---- |
| `spring.datasource.url` | MySQL 连接 | `jdbc:mysql://127.0.0.1:3306/interview` |
| `spring.datasource.username` / `password` | MySQL 账号 | root / 123456 |
| `spring.data.redis.host` / `port` | Redis 地址，本地无密码 | 127.0.0.1 / 6379 |
| `minio.endpoint` | MinIO 地址 | http://127.0.0.1:9000 |
| `minio.access-key` / `secret-key` | MinIO 凭证 | admin / 12345678 |
| `minio.bucket` | 题库图片 bucket | interview |
| `wechat.appid` / `WECHAT_SECRET` | AppID 公开；secret 只从环境变量注入，`mock-enabled=false` 时调用真实接口 | 不提交明文 secret |
| `app.auth.secret` / `AUTH_SECRET` | access token 签名密钥，至少 32 字节 | 开发占位值，上线必须替换 |
| `app.auth.clients.admin.*` | 管理端：`transport=cookie`，30m access，2h 空闲 / 8h 绝对 refresh | `/api/admin/auth` |
| `app.auth.clients.app.*` | 小程序端：`transport=body`，30m access，7d 空闲 / 30d 绝对 refresh | `/api/app/auth` |
| `app.auth.permit-get-paths` | 免登录公共读路径，只放行 GET/HEAD | 分类/题目/题单/面经/标签/评论/搜索 |
| `app.auth.captcha.enabled` | 滑块验证码；一期关闭，仅保留账号/IP 登录限流 | false |
| `phone.crypto.aes-key` / `hmac-key` | 手机号 AES-256-GCM 密钥与 HMAC 密钥，生产由 `PHONE_AES_KEY`、`PHONE_HMAC_KEY` 覆盖 | 开发占位值，上线必须替换 |
| `sms.mock-enabled` / `mock-code` | 换绑验证码是否走 mock 与固定验证码 | true / 123456 |
| `sms.code-ttl` / `resend-interval` / `daily-limit` | 验证码有效期、发送冷却与每日上限 | 5m / 60s / 5 |
| `idempotent.in-progress-ttl` / `completed-ttl` | 幂等处理中 / 重放窗口 | 30s / 24h |
| `server.port` | 后端端口 | 8080 |

测试环境的账号密码直接写在 `application.yml`；上线前必须替换为外部配置，不提交生产密码。

## 部署指南

```bash
cd interview-parent
mvn -DskipTests package
cd ..
java -Dfile.encoding=UTF-8 -jar interview-parent/interview-server/target/interview-server-0.1.0-SNAPSHOT.jar
```

- 日志：`logs/interview.log`，按天 + 50MB 滚动，保留 30 天。
- 生产环境将 `knife4j.production` 设为 `true`，关闭文档裸奔。
- Nginx、备份与 IK 重装步骤见 `deploy/`。

## API 文档

启动后访问 `http://localhost:8080/doc.html`（Knife4j / OpenAPI3）。

- 管理后台：`POST /api/admin/auth/login`（`{grantType:"password", username, password}`，初始账号 `admin` / `123456`）返回 `accessToken` 与 `user.displayName`；refresh token 只存在 HttpOnly Cookie `__Secure-co_rt_admin`（Path=/api/admin/auth）。`POST /api/admin/auth/refresh` 换新 access，`POST /api/admin/auth/logout` 撤销会话并清 Cookie。
- 小程序：`POST /api/app/auth/login`，请求体 `{grantType:"wechat_openid", code, deviceId}`，服务端调用微信 `jscode2session` 换取 openid；返回 `accessToken`、`refreshToken`、`user.id/displayName`，昵称、头像、绑定状态另取 `GET /api/app/me`。`POST /api/app/auth/refresh` 必须带 `{refreshToken, deviceId}`，refresh 一次性轮换。
- 只读接口 `/api/app/categories`、`/api/app/questions`、`/api/app/search`、`/api/app/papers/{id}`、`/api/app/experiences`、`/api/app/tags`、`/api/app/comments` 免登录（只放行 GET/HEAD）；`/api/admin/**` 需管理员令牌，小程序令牌访问返回 403/40301。
- 搜索：`GET /api/app/search?keyword=&type=question|experience&pageNo&pageSize`，走 ES 别名 `question` / `experience`；ES 不可用返回 HTTP 503，不回退 LIKE 查询。
- 题单：`POST /api/app/papers` 生成（需登录，`{categoryIds, count}`，每小时最多 10 次）；`GET /api/app/papers/{id}` 免登录查看，分享卡片可直接打开；题目下架后条目标记 `offline`。
- 面经：`GET /api/app/experiences`（免登录，`sort=latest|hot`、`tagId`）与 `GET /api/app/experiences/{id}`；发布 `POST /api/app/experiences`（需绑定手机号，先审后发）、编辑 `PUT`、删除 `DELETE`、点赞 `POST|DELETE /{id}/like`；`GET /api/app/me/experiences` 查本人面经与驳回原因。
- 后台面经：`GET /api/admin/experiences?status=`、`GET /api/admin/experiences/{id}`、`POST /{id}/approve|reject|offline`，动作写 `audit_log`；面经 ES 索引为 `experience_v2`，别名 `experience`。
- 评论/纠错：`GET /api/app/comments?targetType=1|2&targetId=` 免登录；`POST /api/app/comments` 需绑定手机号，题目评论必填 `correctionType`（1 答案错误 / 2 内容过时 / 3 补充 / 4 其他），机审通过直接发布、命中转待审；`DELETE /api/app/comments/{id}` 删除自己评论，一级评论删除时回复一并隐藏；`GET /api/app/me/comments` 查我的评论与处理状态。
- 后台评论：`GET /api/admin/comments?status=&targetType=`、`POST /api/admin/comments/{id}/moderate`（approve/delete/risk）、`POST /{id}/correction`（1 已修正 / 2 不采纳）、`GET /api/admin/corrections`（按题目聚合待处理纠错）。
- 我的消息：`GET /api/app/me/messages?unreadOnly=&pageNo=&pageSize=`、`POST /api/app/me/messages/read-all`；`GET /api/app/me` 返回 `unreadMessageCount` 供角标使用。
- 举报：`POST /api/app/reports`（`{targetType, targetId, reasonType, reasonText}`，同用户同内容 24 小时限一次，`reasonType=6` 违法违规提交即隐藏）；后台 `GET /api/admin/reports?status=`、`POST /{id}/handle`（dispose/reject，可 `hideTarget` 与 `punishType`，结果通知举报人并写审计日志）。
- 后台用户：`GET /api/admin/users?keyword=&status=`（昵称模糊或手机号后四位）、`GET /api/admin/users/{id}`（含面经/评论数）、`POST /{id}/punish`（warn / mute7 / mute30 / muteForever / ban / unban）。
- 操作日志：`GET /api/admin/audit-logs?adminId=&action=&targetType=&targetId=`，返回管理员用户名与详情 JSON。
- 敏感词：`GET /api/admin/sensitive-words?keyword=&status=`、`POST`、`PUT /{id}`、`DELETE /{id}`；改动立即刷新内存词库，命中后内容转人工待审。
- 标签：`GET /api/app/tags` 免登录，题库筛选与面经发布共用。
- 头像上传：`POST /api/app/me/avatar/presign` 取 MinIO 预签名 PUT 地址，上传后 `POST /api/app/me/avatar` 绑定；分类图预签名走 `POST /api/admin/storage/category/presign`，再通过分类编辑接口写入 `imageUrl`。
- 我的：`GET /api/app/me` 取资料（手机号只返回后四位）、`PUT /api/app/me` 改昵称、`DELETE /api/app/me` 注销账号（匿名化并撤销令牌）。
- 手机号：首次绑定 `POST /api/app/auth/phone`（微信手机号快速验证组件的 code）；换绑先 `POST /api/app/me/phone/code` 发验证码，再 `POST /api/app/me/phone` 校验换绑。mock 模式下验证码固定为 `123456`。
- 业务写接口（POST/PUT/PATCH）必须带 `Idempotency-Key`（8~128 位 `[A-Za-z0-9_-]`）与 `Content-Digest: sha-256=:<base64>:`；同 key 同内容重放返回首次结果，内容变化返回 422。
- 会话存于 `auth_refresh_token`，`POST /api/app/auth/logout`、`POST /api/admin/auth/logout` 撤销当前会话；封禁用户由 `AuthStateProvider` 每次请求校验（60 秒缓存），并随封禁操作立即踢下线。

## 常见问题

**Q: 启动报 `Port 8080 was already in use`，但 `netstat` 看不到进程？**
A: Windows/Hyper-V 可能把 8080 划入保留端口段（`netsh interface ipv4 show excludedportrange protocol=tcp`）。不改全局配置时，用 `--server.port=18080` 启动即可。

**Q: 启动报 `AUTH called without any password configured`？**
A: Redis 没有密码时不要在 `spring.data.redis` 下配置 `password`，空字符串也会触发 AUTH。

**Q: 9200 被 cpolar 占用？**
A: 项目复用现有 `elasticsearch-7.12.1` 容器，9200 已由该容器监听；不要再启动第二个 ES。

**Q: `mvn spring-boot:run` 在 interview-server 模块报找不到 interview-common/interview-framework？**
A: 先在 `interview-parent/` 执行 `mvn -DskipTests package`，或用 `java -jar interview-parent/interview-server/target/interview-server-0.1.0-SNAPSHOT.jar` 启动打包产物。
