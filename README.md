# Java 面试题库

> 面向 Java 后端求职者的公益题库工具，提供分类题库、Markdown 参考答案、模拟题单与真实面经；微信小程序 + 管理后台 + Spring Boot 后端。

## 📋 目录

- [项目简介](#项目简介)
- [界面预览](#界面预览)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [常见问题](#常见问题)

## 项目简介

题库内容由抓取整理而来，覆盖 15 个分类、284 道题、188 张答案图片，答案统一为 Markdown。产品只做浏览、搜索、题单与面经，不做会员、支付与 AI 生成。

### 核心功能

- √ 后端四模块骨架：parent + common + framework + server
- √ 统一响应体、业务异常、全局异常处理、Long 转字符串、分页插件
- √ auth-starter 1.1.0 双入口：管理员密码登录（HttpOnly refresh Cookie）、小程序微信免密登录（body refresh）、refresh 轮换、会话撤销与账号状态校验
- √ 题库导入：284 题入库、188 张图片转 JPG 入 MinIO
- √ 分类与题目只读接口（`/api/app/**`），后台分类/题目 CRUD 与标签查询（`/api/admin/**`）
- √ 写接口幂等（`Idempotency-Key` + `Content-Digest`）与 Knife4j 注解
- √ 搜索：Elasticsearch 7.12.1 + IK，`search_outbox` 同步与 `/api/app/search`
- √ 上传：`StorageService` + 头像/分类图 presign、头像绑定与大小/归属校验
- √ 小程序账号能力：手机号绑定/换绑（短信 mock）、昵称修改、账号注销
- √ 题单：随机 5/10/20 题、快照落库、复制与分享；生成需登录，分享页免登录
- √ 面经：列表/详情/发布/点赞/删除，先审后发；后台审核并写审计日志
- √ 评论与纠错：题目纠错四类闭环、面经评论与一级回复、删除级联；后台审核、风险标记与纠错聚合
- √ 通知与举报：四类站内消息与未读角标；面经/评论举报、违法违规即隐藏，处置结果通知举报人
- √ 后台管理：题目/分类 CRUD、面经审核、评论审核与纠错、举报处置、用户检索与处罚、操作日志、敏感词维护
- √ M4：MySQL 备份/恢复实测、`/api/health`、Nginx 配置与临时容器验证、后台 Markdown 导入、题目 AI 答案校对工具
- √ 后端 123 项测试通过，管理后台与小程序类型检查通过
- 小程序作者端面经编辑入口（规划中）
- 202 道 AI 补写题抽检标注与 M4 合规材料（规划中）

## 界面预览

小程序端覆盖首页聚合、题库筛选、题目详情、全文搜索与面经发布；管理后台支持面经审核与题目 Markdown 编辑。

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
| 接口文档 | Knife4j（com.baizhukui fork） | 5.9.2 |
| 数据库 | MySQL | 8.0.37 |
| 缓存 | Redis / Redisson | 6.2.6 / 3.52.0 |
| 搜索 | Elasticsearch + IK | 7.12.1 + 7.12.1 |
| 对象存储 | MinIO（Java SDK） | 8.6.0 |
| 图片转码 | TwelveMonkeys imageio-webp | 3.15.3 |
| 管理后台 | Vue 3 + Vite + TypeScript + Element Plus | Element Plus 2.14.x |
| 小程序 | uni-app Vue3 + TypeScript + uview-plus | uview-plus 3.8.138 |

## 项目结构

```text
interview/
├── .vscode/                  # IDE 配置（本地，不入库）
├── .gitignore
├── README.md                 # 全仓库唯一根 README
├── interview-parent/         # 后端 Maven 聚合根，mvn 在此执行
│   ├── pom.xml               # parent：锁版本、-parameters、默认跳过测试
│   ├── interview-common/     # 公共模块：响应体、异常、常量、枚举、工具
│   ├── interview-framework/  # 框架模块：认证适配、幂等切面、Jackson、MyBatis-Plus、全局异常
│   └── interview-server/     # 启动类与业务模块；application*.yml、logback-spring.xml
├── interview-miniapp/        # 微信小程序（uni-app Vue3 + TypeScript + uview-plus）
├── interview-admin/          # PC 管理后台（Vue3 + Vite + Element Plus）
├── assets/                   # README 界面预览截图
├── db/                       # 建表与初始化 SQL（本地保留，不入库）
├── deploy/                   # IK 安装说明、Nginx、环境变量样例（本地保留）
├── docs/                     # PRD、技术方案、题库素材与静态效果图（本地保留）
└── logs/                     # 运行日志（git 忽略）
```

## 环境要求

- JDK 17（实测 17.0.21.1）
- Maven 3.9.x
- Docker Desktop（项目中间件由根目录 `docker compose up -d` 启动，容器名均为 `interview-*`；旧共享容器不动，详见 `docs/m5-plan.md` §4）
- MySQL 8.0.37（容器 `interview-mysql`，宿主机 13306）
- Redis ≥ 6.2（容器 `interview-redis`，宿主机 16379，无密码；auth-starter 需要 `GETDEL`）
- MinIO（容器 `interview-minio`，宿主机 19000/19001）
- Elasticsearch 7.12.1 + IK 7.12.1（容器 `interview-elasticsearch`，宿主机 19200）
- Node.js 22 + Corepack（两个前端模块分别固定 pnpm 10.18.0 / 12.15.0）
- 微信开发者工具稳定版（导入 `dist/dev/mp-weixin` 预览）
- 本地 auth-starter 1.1.0（`D:\MyProducts\auth-starter`，提供 `com.example.auth:auth-web`）

## 快速开始

### 后端启动

```bash
# 0. 启动项目专属中间件（首次会从旧共享容器迁移 interview 数据，见 docs/m5-plan.md §4.2）
docker compose up -d

# 1. 创建数据库（一次；mysql-bootstrap 已迁移/初始化时可跳过）
docker exec interview-mysql mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS interview DEFAULT CHARACTER SET utf8mb4"

# 2. 按顺序执行 01/02/03/05 四个脚本（仅空库首次需要；mysql-bootstrap 已执行时可跳过）
for f in 01_schema 02_seed 03_m3_ddl 05_auth_ddl; do
  docker cp "db/$f.sql" interview-mysql:/tmp/"$f".sql
  docker exec interview-mysql sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 interview < /tmp/$f.sql"
done

# 3. 安装本地认证 starter（一次；与本仓库同级的 auth-starter 目录，改过后必须重装）
(cd ../auth-starter && mvn install -Dmaven.test.skip=false)

# 4. 进入后端聚合根打包，产物在 interview-server/target/（不跑测试）
cd interview-parent
mvn -DskipTests package

# 5. 启动后端，默认 8080；端口被占用时加 --server.port=18080
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar

# 6. 健康检查，返回 {"status":"UP"} 即启动成功；接口文档 http://localhost:8080/doc.html
curl http://localhost:8080/actuator/health
```

数据库脚本在 `db/` 人工执行，不引入 Flyway/Liquibase；M4 增量 `04_m4_ddl.sql` 按需执行。父 POM 默认跳过测试，跑全量用例用 `mvn -Dmaven.test.skip=false test`（需 MySQL/Redis/ES/MinIO 已启动）。

### 管理后台

```bash
cd interview-admin

# 1. 安装依赖（按 pnpm-lock.yaml 锁定版本，pnpm 由 Corepack 按 packageManager 提供）
corepack pnpm install

# 2. 启动开发服务器，浏览器访问 http://localhost:8848（/api 代理到 localhost:8080）
corepack pnpm dev

# 3. 编译生产包到 dist/，由 Nginx 同域托管
corepack pnpm build

# 4. 类型检查（tsc + vue-tsc，只报错不产出文件）
corepack pnpm typecheck
```

必须用 `http://localhost:8848` 访问：refresh Cookie 的 Origin 校验按主机名比对，用 `127.0.0.1` 或内网 IP 会被判为跨源并返回 403。初始账号 `admin` / `123456`。

### uni-app 小程序

```bash
cd interview-miniapp

# 1. 安装依赖
corepack pnpm install

# 2. 监听编译：产物持续写入 dist/dev/mp-weixin，不启动服务、没有访问地址
corepack pnpm dev:mp-weixin

# 3. 编译生产包到 dist/build/mp-weixin，微信开发者工具导入该目录后上传
corepack pnpm build:mp-weixin

# 4. 类型检查（vue-tsc --noEmit）
corepack pnpm type-check
```

微信开发者工具导入 `interview-miniapp/dist/dev/mp-weixin`，AppID 使用 `wxa4bcf3ff846e14d3`，开发阶段关闭「合法域名校验」；改完源码要等监听编译产出后再点一次「编译」，否则跑的仍是旧产物。

登录报文为 `{grantType:"wechat_openid", code, deviceId}`，`deviceId` 首次生成后持久化并在刷新时复用；`wx.login` 的 code 只能用一次。只有 H5 目标的 `corepack pnpm dev:h5` 是启动开发服务器，小程序目标的 `dev` 只是编译监听。

### 题库导入

```bash
# 在 interview-parent 目录执行；root-dir 默认 ../docs/output（即仓库根 docs/output）

# 1. 全量导入（写库）
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar --spring.profiles.active=import

# 2. 只解析不写库，用于校验解析结果
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar --spring.profiles.active=import --import.dry-run=true

# 3. 只导入一个题库
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar --spring.profiles.active=import --import.bank="Java 集合"
```

`import` profile 不加载 Web 与认证设施；必须在 `interview-parent/` 下执行，否则 `import.root-dir` 找不到 `docs/output`。

## 配置说明

| 配置项 | 说明 | 默认值 |
| ---- | ---- | ---- |
| `spring.datasource.url` | MySQL 连接 | `jdbc:mysql://127.0.0.1:13306/interview` |
| `spring.datasource.username` / `password` | MySQL 账号 | root / 123456 |
| `spring.data.redis.host` / `port` | Redis 地址，本地无密码 | 127.0.0.1 / 16379 |
| `minio.endpoint` | MinIO 地址 | http://127.0.0.1:19000 |
| `minio.access-key` / `secret-key` | MinIO 凭证 | admin / 12345678 |
| `minio.bucket` | 题库图片 bucket | interview |
| `wechat.appid` / `WECHAT_SECRET` | AppID 公开；secret 只从环境变量注入 | `wxa4bcf3ff846e14d3` / 空 |
| `app.auth.secret` / `AUTH_SECRET` | access token 签名密钥，至少 32 字节 | 开发占位值，上线必须替换 |
| `app.auth.clients.admin.*` | 管理端：cookie 传输，30m access，2h 空闲 / 8h 绝对 refresh | `/api/admin/auth` |
| `app.auth.clients.app.*` | 小程序端：body 传输，30m access，7d 空闲 / 30d 绝对 refresh | `/api/app/auth` |
| `app.auth.permit-get-paths` | 免登录公共读路径，只放行 GET/HEAD | 分类/题目/题单/面经/标签/评论/搜索/健康检查 |
| `app.auth.captcha.enabled` | 滑块验证码；一期关闭，仅保留账号/IP 登录限流 | false |
| `phone.crypto.aes-key` / `hmac-key` | 手机号 AES-256-GCM 与 HMAC 密钥，可由 `PHONE_AES_KEY`、`PHONE_HMAC_KEY` 覆盖 | 开发占位值，上线必须替换 |
| `sms.mock-enabled` / `mock-code` | 换绑验证码是否走 mock 与固定验证码 | true / 123456 |
| `sms.code-ttl` / `resend-interval` / `daily-limit` | 验证码有效期、发送冷却与每日上限 | 5m / 60s / 5 |
| `idempotent.in-progress-ttl` / `completed-ttl` | 幂等处理中 / 重放窗口 | 30s / 24h |
| `knife4j.production` | 生产设为 true，关闭在线文档 | false |
| `server.port` | 后端端口 | 8080 |

测试环境的账号密码直接写在 `application.yml`；上线前必须替换为外部配置，不提交生产密码。

## 部署指南

### 后端

```bash
# 1. 打包，产物在 interview-server/target/
cd interview-parent
mvn -DskipTests package

# 2. 启动（生产由环境变量注入 AUTH_SECRET、WECHAT_SECRET、PHONE_AES_KEY、PHONE_HMAC_KEY）
java -Dfile.encoding=UTF-8 -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar
```

日志写 `logs/interview.log`，按天 + 50MB 滚动，保留 30 天。生产必须把 `knife4j.production` 设为 `true`，并让 Nginx 同域反代 `/api`、启用 HTTPS（`__Secure-` Cookie 的前提）。

### 管理后台

```bash
# 编译静态资源到 dist/，由 Nginx 托管
cd interview-admin
corepack pnpm build
```

静态资源与 `/api` 必须同域，生产不要给 `/api` 开 CORS；Nginx 与备份步骤见 `deploy/`。

### 小程序

微信开发者工具导入 `interview-miniapp/dist/build/mp-weixin` 后上传，形成体验版；验收通过后提交审核并发布。发布前在小程序后台配置 request/socket 合法域名，接口地址指向生产后端。

## 常见问题

**Q: 启动报 `Port 8080 was already in use`，但 `netstat` 看不到进程？**
A: Windows/Hyper-V 可能把 8080 划入保留端口段（`netsh interface ipv4 show excludedportrange protocol=tcp`）。不改全局配置时，用 `--server.port=18080` 启动即可。

**Q: 启动报 `AUTH called without any password configured`？**
A: Redis 没有密码时不要在 `spring.data.redis` 下配置 `password`，空字符串也会触发 AUTH。

**Q: 9200 被 cpolar 占用？**
A: 项目使用独立的 `interview-elasticsearch` 容器（宿主机 19200）；旧共享 `elasticsearch-7.12.1` 的 9200 留给其他项目，互不冲突。

**Q: `mvn spring-boot:run` 在 interview-server 模块报找不到 interview-common/interview-framework？**
A: 先在 `interview-parent/` 执行 `mvn -DskipTests package`，或用 `java -jar interview-server/target/interview-server-0.1.0-SNAPSHOT.jar` 启动打包产物。

**Q: 小程序登录提示「grantType 不能为空」？**
A: 跑的是改认证之前的旧构建产物。重新执行 `corepack pnpm dev:mp-weixin`，再在开发者工具里点一次「编译」，请求体应为 `{grantType, code, deviceId}`。

**Q: 管理后台启动后刷新令牌返回 403？**
A: 访问地址必须是 `http://localhost:8848`。refresh Cookie 的 Origin 校验按主机名比对，`127.0.0.1:8848` 会被判为跨源。

**Q: 小程序登录返回 40106？**
A: 同一个 `wx.login` 的 code 只能用一次（服务端已消费）。重新调用 `uni.login` 取新 code 再登录。
