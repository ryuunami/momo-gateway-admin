# MOMO Gateway Admin

**MOMO Gateway Admin** 是一套前后端分离的企业级 API 网关与统一运维管理平台，集成了**动态路由网关**、**OAuth2 / OIDC 统一认证授权与 RBAC 权限体系**、**报文脱敏/转换/过滤处理**、**访问与登录日志采集查询**、**分布式动态任务调度**及 **Apache Spark SQL ETL 数据同步**等核心能力。

---

## 目录

- [整体架构](#整体架构)
- [技术选型](#技术选型)
  - [后端技术栈](#后端技术栈)
  - [前端技术栈](#前端技术栈)
- [项目结构与模块说明](#项目结构与模块说明)
  - [后端模块（momo-gateway-api）](#后端模块momo-gateway-api)
  - [前端模块（momo-gateway-web）](#前端模块momo-gateway-web)
- [服务端口与访问入口](#服务端口与访问入口)
- [环境要求与依赖中间件](#环境要求与依赖中间件)
- [快速开始](#快速开始)
  - [1. 初始化数据库](#1-初始化数据库)
  - [2. 配置外部依赖与环境变量](#2-配置外部依赖与环境变量)
  - [3. 启动后端服务](#3-启动后端服务)
  - [4. 打包与运行 Spark ETL 作业（可选）](#4-打包与运行-spark-etl-作业可选)
  - [5. 启动前端管理台](#5-启动前端管理台)
- [常用构建与开发命令](#常用构建与开发命令)
- [安全与生产部署建议](#安全与生产部署建议)

---

## 整体架构

```mermaid
flowchart TB
    User["管理台用户 / 外部业务调用方"]
    Web["momo-gateway-web\n(Vue 3 + TDesign 管理台 :5999)"]

    subgraph Backend["momo-gateway-api 后端服务群"]
        Gateway["momo-gateway-service\n(响应式 API 网关 :30200)"]
        Auth["momo-auth-service\n(OAuth2/OIDC 认证与 RBAC :30100)"]
        Log["momo-log-service\n(日志消费与查询 :33000)"]
        Task["momo-task-service\n(定时调度与 ETL 管理 :34000)"]
        Spark["momo-spark\n(Spark SQL ETL 作业包)"]
        Common["momo-common\n(公共基础组件库)"]
    end

    subgraph Infra["基础设施与存储"]
        MySQL[("MySQL 8.x\n业务/路由/权限/调度元数据")]
        Redis[("Redis\n路由/权限缓存/限流/Token/Stream")]
        Kafka[("Apache Kafka\n网关访问与登录日志通道")]
        LogDB[("ClickHouse / MySQL / PostgreSQL\n审计日志库")]
        SparkCluster["Apache Spark\n本地或集群计算引擎"]
    end

    User --> Web
    User --> Gateway
    Web --> Auth
    Web --> Gateway
    Web --> Task

    Gateway --> MySQL
    Gateway --> Redis
    Gateway -. "异步日志投递" .-> Kafka
    Auth --> MySQL
    Auth --> Redis
    Kafka -. "批量消费" .-> Log
    Log --> LogDB
    Task --> MySQL
    Task -- "SparkLauncher 提交" --> Spark
    Spark --> SparkCluster

    Gateway -.-> Common
    Auth -.-> Common
    Log -.-> Common
    Task -.-> Common
```

---

## 技术选型

### 后端技术栈

| 分类 | 技术 / 组件 | 版本 | 说明 |
| --- | --- | --- | --- |
| 运行环境与构建 | Java / Gradle | Java 25 / Gradle 9.5.1 | 启用 Gradle Java Toolchain 与 Java 虚拟线程（`spring.threads.virtual.enabled=true`） |
| 核心框架 | Spring Boot / Spring Cloud | 4.1.0 / 2025.1.2 | 微服务基座，兼容 WebFlux 响应式栈与 WebMVC 同步栈 |
| API 网关 | Spring Cloud Gateway WebFlux / LoadBalancer | 跟随 Spring Cloud 2025.1.2 | 响应式路由转发、动态路由热更新、自定义过滤器链与限流 |
| 安全认证 | Spring Authorization Server / OAuth2 Resource Server | 跟随 Spring Boot 4.1.0 | 支持 OAuth2.0 / OIDC、自定义密码模式、RSA 非对称加密 JWT 签发与校验 |
| 关系型数据库 | MySQL / Spring Data R2DBC / Spring Data JPA / QueryDSL | MySQL 8.4 / r2dbc-mysql 1.0.4 / QueryDSL 7.3.0 | 网关使用 R2DBC 响应式访问；认证与任务服务使用 JPA + QueryDSL |
| 缓存与消息 | Redis（Standalone / Cluster）/ Apache Kafka | 跟随 Spring Boot 4.1.0 | Redis 承担路由持久化、Stream 集群广播、权限与转换规则缓存、令牌桶限流与令牌存储；Kafka 承担访问/登录日志异步解耦 |
| 日志存储 | Spring JDBC + ClickHouse / MySQL / PostgreSQL | clickhouse-jdbc 0.9.5 | 通过配置项按需切换日志底层数据库 |
| 任务调度与告警 | schedule-admin-starter（基于 db-scheduler） | 0.0.3 | 持久化动态定时任务调度中心，支持蓝图管理、Cron 预览、日志留存清理与钉钉/Webhook 告警 |
| 大数据 ETL | Apache Spark（spark-sql / spark-launcher） | 4.2.1（Scala 2.13） | 执行跨库 SQL 抽取、转换与同步，使用 Shadow 插件（9.3.1）打包 |
| 工具与接口文档 | SpringDoc OpenAPI / MapStruct / Lombok / Fastjson2 / JsonPath / HttpClient5 / Thymeleaf | 3.0.3 / 1.6.3 / 1.18.46 / 2.0.62 / 2.10.0 / 5.6.1 | 在线接口文档、对象映射、JSON 解析过滤与认证登录页面渲染 |

### 前端技术栈

| 分类 | 技术 / 组件 | 版本 | 说明 |
| --- | --- | --- | --- |
| 工程架构 | Vue Vben Admin / pnpm Workspace / Turborepo | Vben 5.7.0 / pnpm 11 / Turbo 2.10 | Monorepo 多包架构，统一依赖目录（`catalog:`）管理 |
| 核心框架 | Vue / TypeScript / Vite | Vue 3.5 / TypeScript 6.0 / Vite 8.2 | 组合式 API、强类型约束与极速构建 |
| 路由与状态 | Vue Router / Pinia / Vue I18n | 5.2 / 4.0 / 11.4 | 支持后端动态菜单路由模式、加密持久化存储与国际化 |
| UI 与可视化 | TDesign Vue Next / Tailwind CSS / VxeTable / ECharts | 1.20 / 4.3 / 4.20 / 6.1 | 企业级中后台组件库、原子化样式、高性能表格与数据图表 |
| 网络与工具 | Axios / Zod / VueUse / Dayjs | 1.18 / 4.4 / 14.3 / 1.11 | 封装多服务请求客户端、OAuth2 Token 自动刷新与表单校验 |
| 质量保障 | Oxlint / ESLint / Stylelint / Oxfmt / Vitest / Playwright / Lefthook | - | 代码检查、格式化、单测、E2E 测试与 Git 提交规范校验 |

---

## 项目结构与模块说明

```text
momo-gateway-admin/
├── momo-gateway-api/                 # 后端 Gradle 多模块工程
│   ├── doc/                          # 数据库初始化 SQL 脚本
│   ├── momo-common/                  # 公共基础组件库
│   ├── momo-gateway-service/         # 响应式 API 网关与路由管理服务
│   ├── momo-auth-service/            # OAuth2 / OIDC 统一认证授权与 RBAC 管理服务
│   ├── momo-log-service/             # 网关访问与登录日志消费及查询服务
│   ├── momo-task-service/            # 分布式任务调度与 ETL 任务管理服务
│   ├── momo-spark/                   # Apache Spark SQL ETL 计算作业模块
│   ├── build.gradle                  # 父工程构建脚本
│   ├── dependencies.gradle           # 依赖版本统一管理
│   └── settings.gradle               # 子模块声明
├── momo-gateway-web/                 # 前端 pnpm + Turborepo Monorepo 工程
│   ├── apps/
│   │   ├── web-tdesign/              # 主管理后台应用（TDesign Vue Next）
│   │   └── backend-mock/             # 本地 Nitro Mock 服务（默认关闭）
│   ├── packages/                     # 核心共享包（UI、布局、权限、请求、状态等）
│   ├── internal/                     # 内部构建与代码规范配置包
│   ├── scripts/                      # 部署、清理与构建辅助脚本
│   ├── docs/                         # 前端框架文档
│   └── playground/                   # 前端组件演练场
├── lefthook.yml                      # 仓库 Git Hook 示例配置
└── README.md                         # 项目说明文档
```

### 后端模块（`momo-gateway-api`）

| 模块名称 | 类型 | 核心职责与功能 |
| --- | --- | --- |
| `momo-common` | 公共库（仅打包普通 JAR） | 提供全项目复用的基础能力：统一响应包装（`ResponseInfo` / `ResponseFlux` / `ResultObj` / `ResultSet`）、分页模型与辅助工具（`PageVo` / `PageInfoVo` / `PageHelper`）、WebMVC 与 WebFlux 双栈全局异常处理及业务异常定义、时间与 UUID 工具类。 |
| `momo-gateway-service` | 网关微服务（WebFlux + R2DBC） | 1. **动态路由管理与热刷新**：基于 MySQL 持久化与 Redis 存储，支持 MD5 差异比对按需重载、单路由/全量重载，并通过 Redis Stream 广播通知多节点同步刷新；启动时自动预热路由与缓存。<br>2. **统一鉴权与多维限流**：集成 RSA JWT 校验与基于 Redis Hash 的 RBAC 路径权限校验（`AccessManager`）；内置基于 `RedisRateLimiter` 的全局、真实客户端 IP、请求路径、用户、用户+客户端五种限流策略。<br>3. **报文转换与过滤**：提供请求头修改、请求参数改写与过滤、路径参数重写、Authorization 令牌替换、请求体/响应体字段转换及响应体过滤等自定义网关过滤器工厂。<br>4. **配置管理与日志采集**：提供业务服务、路由、转换规则、过滤规则、字典码表及缓存刷新接口；通过 `AccessGlobalFilter` 拦截访问与登录请求耗时及报文摘要，支持异步推送至 Kafka。 |
| `momo-auth-service` | 认证微服务（WebMVC + JPA） | 1. **OAuth2 / OIDC 授权中心**：基于 Spring Authorization Server，支持标准授权码、客户端模式、刷新令牌及自定义密码模式（`password`），提供无状态 OIDC UserInfo 端点，通过 RSA 密钥库（`oauth2.jks`）签发含用户、机构、角色权限声明的 JWT，并将授权记录持久化至 Redis。<br>2. **RBAC 与基础数据管理**：提供用户管理（含密码修改/重置、角色分配）、角色管理（含资源授权）、组织机构管理、菜单/接口资源管理、OAuth2 客户端管理及 Thymeleaf 登录/授权页面。 |
| `momo-log-service` | 日志微服务（WebMVC + JDBC） | 1. **异步日志落库**：通过 `LogKafkaConsumer` 以手动提交 Offset 的批量模式消费网关发送到 Kafka 的日志消息，自动分流访问日志与登录日志并批量写入数据库。<br>2. **多引擎适配**：通过 `log.database` 配置无缝切换 ClickHouse、MySQL 或 PostgreSQL 日志仓储实现。<br>3. **日志查询接口**：提供按客户端、账号、机构、路径、方法、时间范围等多条件组合的访问日志（`/api/log/access/page`）与登录日志（`/api/log/login/page`）分页检索接口。 |
| `momo-task-service` | 调度微服务（WebMVC + JPA） | 1. **动态定时调度中心**：集成 `schedule-admin`（基于 `db-scheduler`），内置调度管理接口与 UI，支持任务蓝图查看、动态实例启停/修改/手动触发、Cron 表达式预览、执行日志自动清理及钉钉/Webhook 告警。<br>2. **ETL 元数据管理**：管理跨库数据同步所需的数据源连接配置（`scheduled_etl_db`）与 SQL 转换任务规则（`scheduled_etl_sql`）。<br>3. **Spark 作业调度**：通过 `SparkLauncher`（`SparkSubmitService`）拉起 `momo-spark` 作业（内置 `envReadTask` 环境验证蓝图与 `dataSqlEtlTask` SQL 同步蓝图），监控执行状态与超时控制并沉淀独立驱动日志。 |
| `momo-spark` | Spark 计算作业（Shadow Fat JAR） | 1. **`ConvertSqlJob`**：从控制库读取数据源与 SQL 任务配置（支持按 `groupId` 分组执行），执行源库抽取、前置/后置 SQL 以及 `append`（追加）、`overwrite`（覆写）、`upsert`（按主键冲突更新，兼容 MySQL / PostgreSQL）、`delete_upset`（差集清理并更新）等多种目标写入模式。<br>2. **`EnvRead`**：用于验证 Spark 集群部署、参数传递以及环境变量/配置文件读取是否正常的诊断作业。 |
| `doc` | SQL 脚本目录 | 包含全量业务建表脚本 `gateway.sql`、ETL 任务表脚本 `scheduled_etl_db.sql`，以及 ClickHouse / MySQL / PostgreSQL 三套日志库建表脚本（`log_clickhouse.sql`、`log_mysql.sql`、`log_postgresql.sql`）。 |

### 前端模块（`momo-gateway-web`）

| 目录 / 包 | 核心职责与功能 |
| --- | --- |
| `apps/web-tdesign` | 平台主 Web 管理端（基于 TDesign Vue Next，默认开启后端动态菜单模式与 OAuth2 Token 无感刷新）。核心业务模块包括：<br>• **概览（`dashboard`）**：分析页、工作台。<br>• **网关管理（`gateway`）**：业务服务管理与服务令牌配置、路由全要素配置（路径、请求头、参数、请求体、响应体、过滤器）及热重载。<br>• **数据处理（`processing`）**：字段转换规则管理、数据过滤规则及组织关联配置。<br>• **系统管理（`manage`）**：用户、角色、组织机构、资源菜单、OAuth2 客户端与权限配置。<br>• **日志中心（`logs`）**：网关访问日志查询、登录日志查询、详情弹窗与日志统计。<br>• **任务调度与 ETL（`task`）**：调度大盘、任务蓝图、任务实例、执行日志、告警通道管理，以及 ETL 数据库配置与 SQL 转换配置。 |
| `apps/backend-mock` | 基于 Nitro 的本地 Mock 服务，默认关闭（`VITE_NITRO_MOCK=false`），联调时直连后端服务。 |
| `packages/*` | Monorepo 共享包集合：包含 `@core`（底层 UI 与组合式工具）、`effects`（`access` 权限、`common-ui` 通用弹窗/表单、`layouts` 布局、`request` 请求封装、`hooks`、`plugins`）、`stores`、`preferences`、`locales`、`icons`、`styles`、`constants`、`types`、`utils`。 |
| `internal/*` & `scripts/*` | 内部工程化共享配置（Vite、Tailwind CSS、TypeScript、Oxlint/ESLint/Stylelint/Oxfmt/Commitlint 规则）以及容器化部署、缓存清理与 Turborepo 运行脚本。 |
| `docs` & `playground` | VitePress 前端开发文档站点与组件演示沙盒。 |

---

## 服务端口与访问入口

| 服务 / 应用 | 默认端口 | 上下文路径 | 接口文档 / 管理入口 |
| --- | --- | --- | --- |
| `momo-auth-service` | `30100` | `/auth` | Swagger UI：`http://127.0.0.1:30100/auth/swagger-ui.html` |
| `momo-gateway-service` | `30200` | `/` | Swagger UI：`http://127.0.0.1:30200/exchange/swagger-ui.html`<br>健康检查：`http://127.0.0.1:30200/gateway/state/health` |
| `momo-log-service` | `33000` | `/log` | Swagger UI：`http://127.0.0.1:33000/log/swagger-ui.html` |
| `momo-task-service` | `34000` | `/task` | Swagger UI：`http://127.0.0.1:34000/task/swagger-ui.html`<br>内置调度中心：`http://127.0.0.1:34000/task/schedule-admin` |
| `web-tdesign`（前端开发态） | `5999` | `/` | 管理台：`http://localhost:5999` |

---

## 环境要求与依赖中间件

### 本地开发与运行环境

- **JDK**：Java 25（项目通过 Gradle Toolchain 指定 `project_jdk=25`）
- **Node.js**：`^22.18.0 || ^24.12.0`（推荐使用 `.node-version` 指定的 `24.16.0`）
- **pnpm**：`>= 11.0.0`（`packageManager` 为 `pnpm@11.16.0`）

### 外部中间件依赖

| 中间件 | 是否必需 | 用途说明 |
| --- | --- | --- |
| **MySQL 8.x** | 必需 | 存储认证权限、网关服务与路由配置、ETL 元数据及定时调度表（默认库名 `momo_gateway`） |
| **Redis** | 必需 | 支持 `standalone` 单机或 `cluster` 集群模式；承担动态路由、权限/转换规则缓存、限流计数、OAuth2 授权持久化与 Redis Stream 集群广播 |
| **Apache Kafka** | 按需 | 开启网关访问日志异步采集（`KAFKA_ENABLED=true`）并运行 `momo-log-service` 时必需（配置采用 `SASL_PLAINTEXT` / `PLAIN` 认证） |
| **ClickHouse / MySQL / PostgreSQL** | 按需 | 运行 `momo-log-service` 持久化访问与登录日志时三选一 |
| **Apache Spark 4.2.x** | 按需 | 在 `momo-task-service` 中实际执行 Spark ETL 作业时需准备对应 `SPARK_HOME` 与 JDK 运行环境 |

---

## 快速开始

### 1. 初始化数据库

1. 在 MySQL 8.x 中创建数据库（默认库名 `momo_gateway`，字符集 `utf8mb4`）。
2. 执行全量建表脚本：[momo-gateway-api/doc/gateway.sql](momo-gateway-api/doc/gateway.sql)（包含认证、网关、OAuth2 及任务 ETL 基础表结构；如需单独导入 ETL 相关表可参考 [scheduled_etl_db.sql](momo-gateway-api/doc/scheduled_etl_db.sql)）。
3. **日志库（启用 `momo-log-service` 时）**：根据目标存储引擎执行对应建表脚本：
   - ClickHouse：[momo-gateway-api/doc/log_clickhouse.sql](momo-gateway-api/doc/log_clickhouse.sql)
   - MySQL：[momo-gateway-api/doc/log_mysql.sql](momo-gateway-api/doc/log_mysql.sql)
   - PostgreSQL：[momo-gateway-api/doc/log_postgresql.sql](momo-gateway-api/doc/log_postgresql.sql)
4. **调度中心表（启用 `momo-task-service` 时）**：开发测试环境可通过环境变量 `SCHEDULE_ADMIN_SCHEMA_AUTO_INIT=true` 让 `schedule-admin` 启动时自动初始化调度表结构；生产环境建议保持 `false` 并提前手动建表。

### 2. 配置外部依赖与环境变量

各后端服务优先通过环境变量注入外部中间件连接信息（均在各自模块的 `src/main/resources/bootstrap.yml` 与 `application.yml` 中声明）。启动前请按本地或部署环境配置以下关键环境变量（切勿直接使用默认示例配置）：

| 适用服务 | 关键环境变量 | 说明 |
| --- | --- | --- |
| 网关 / 认证 / 日志 | `DB_HOST`、`DB_PORT`、`DB_DATABASE`、`DB_USERNAME`、`DB_PASSWORD` | 数据库连接信息（认证与日志服务支持额外指定 `DB_DRIVER`、`DB_PARAMS`） |
| 任务服务 | `MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USERNAME`、`MYSQL_PASSWORD` | `momo-task-service` 专用 MySQL 连接变量 |
| 网关 / 认证 | `REDIS_MODE`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`、`REDIS_DATABASE` | Redis 连接配置；`REDIS_MODE` 可选 `standalone` 或 `cluster`（集群模式需配置 `REDIS_CLUSTER_NODES`） |
| 网关 / 日志 | `KAFKA_ENABLED`、`KAFKA_BOOTSTRAP_SERVERS`、`KAFKA_ACCESS_LOG_TOPIC` / `KAFKA_TOPIC`、`KAFKA_GROUPID`、`KAFKA_USERNAME`、`KAFKA_PASSWORD` | Kafka 连接与日志主题配置（网关 `KAFKA_ENABLED` 默认 `false`） |
| 日志服务 | `BD_TYPE` | 指定日志库类型（`clickhouse` / `mysql` / `postgresql`），映射至 `log.database`。注意同步检查 `momo-log-service/src/main/resources/application.yml` 中 `spring.datasource.url` 的 JDBC 协议前缀与 `DB_DRIVER` 保持一致 |
| 任务服务 | `SCHEDULE_ADMIN_ACCESS_KEY`、`SCHEDULE_ADMIN_SECRET_KEY`、`SCHEDULE_ADMIN_SCHEMA_AUTO_INIT`、`ALARM_DINGDINGHOOK`、`REMOTE_GATEWAY_URL` | 调度中心鉴权、建表开关、钉钉告警地址及远程网关地址；Spark 路径参数可在 `momo-task-service/src/main/resources/application.yml` 的 `spark.*` 节点调整 |
| Spark 作业 | `SP_JDBC_DRIVER`、`SP_JDBC_URL`、`SP_JDBC_USER`、`SP_JDBC_PASSWORD` | `momo-spark` 读取控制库连接配置，优先级：**大写下划线环境变量 > 原始键名环境变量 > `config.properties`** |

### 3. 启动后端服务

所有后端命令均在 `momo-gateway-api` 目录下执行（Windows 使用 `.\gradlew.bat`，Linux / macOS 使用 `./gradlew`）。

推荐按以下顺序启动核心服务：

```powershell
cd momo-gateway-api

# 1. 编译全量后端工程（跳过测试加快首次构建）
.\gradlew.bat build -x test

# 2. 启动认证授权服务（端口 30100，请在不同终端窗口分别启动以下服务）
.\gradlew.bat :momo-auth-service:bootRun

# 3. 启动 API 网关服务（端口 30200）
.\gradlew.bat :momo-gateway-service:bootRun

# 4. 启动日志服务（可选，端口 33000，需先准备 Kafka 与日志库）
.\gradlew.bat :momo-log-service:bootRun

# 5. 启动任务调度与 ETL 管理服务（可选，端口 34000）
.\gradlew.bat :momo-task-service:bootRun
```

> 也可直接使用 IDE（如 IntelliJ IDEA）导入 `momo-gateway-api` Gradle 项目，在配置好环境变量后分别运行各服务主启动类：`AuthApplication`、`GatewayApplication`、`LogApplication`、`TaskApplication`。

### 4. 打包与运行 Spark ETL 作业（可选）

如果需要在 `momo-task-service` 中调度执行 SQL 数据转换任务，需先打包 `momo-spark`：

```powershell
cd momo-gateway-api
.\gradlew.bat :momo-spark:shadowJar
```

构建产物位于 `momo-gateway-api/momo-spark/build/libs/momo-spark.jar`。

- **调度中心提交**：将产物部署至 `momo-task-service` 配置项 `spark.app-source` 指定的路径，并配置 `spark.java-home`、`spark.spark-home`、`spark.master` 后，即可在管理台“任务调度”模块下创建并触发 `envReadTask` 或 `dataSqlEtlTask` 实例。
- **手工命令行提交示例**：

```bash
spark-submit \
  --class com.github.ryuunami.momo.spark.ConvertSqlJob \
  --master local[*] \
  /path/to/momo-spark.jar 1
```

### 5. 启动前端管理台

```powershell
cd momo-gateway-web

# 安装依赖（必须使用 pnpm）
pnpm install

# 启动 TDesign 管理后台开发服务（默认端口 5999）
pnpm dev:tdesign
```

启动完成后，浏览器访问 `http://localhost:5999` 即可进入管理台。

#### 前端本地代理说明

`momo-gateway-web/apps/web-tdesign/vite.config.ts` 默认配置了以下本地开发代理：

| 请求前缀 | 代理目标服务 | 路径重写说明 |
| --- | --- | --- |
| `/oauth` | `http://127.0.0.1:30100` | 重写前缀 `/oauth` -> `/auth`（对应 `momo-auth-service`） |
| `/gateway` | `http://127.0.0.1:30200` | 透传至 `momo-gateway-service` |
| `/task` | `http://127.0.0.1:34000` | 透传至 `momo-task-service`（含 `/task/schedule-admin/api`） |

> **提示**：日志中心页面请求路径为 `/api/log/**`（通过网关客户端发出）。本地联调日志查询功能时，请确认已在网关中配置转发至 `momo-log-service`（`33000` 端口）的路由，并在 `.env.development` 中配置 `VITE_GLOB_GATEWAY_URL` 或在 `vite.config.ts` 中补充 `/api/log` 代理规则。

---

## 常用构建与开发命令

### 后端（在 `momo-gateway-api` 目录执行）

| 命令（Windows 示例） | 说明 |
| --- | --- |
| `.\gradlew.bat clean build` | 清理并编译打包所有后端模块（含单元测试） |
| `.\gradlew.bat bootJar` | 打包所有 Spring Boot 可执行 JAR |
| `.\gradlew.bat :momo-gateway-service:bootJar` | 单独打包指定微服务 |
| `.\gradlew.bat :momo-spark:shadowJar` | 构建 `momo-spark` 可执行 Fat JAR |
| `.\gradlew.bat test` | 运行后端单元测试 |

### 前端（在 `momo-gateway-web` 目录执行）

| 命令 | 说明 |
| --- | --- |
| `pnpm dev:tdesign` | 启动 `web-tdesign` 开发服务器 |
| `pnpm build:tdesign` | 构建 `web-tdesign` 生产环境静态资源（产物在 `apps/web-tdesign/dist`） |
| `pnpm build:analyze` | 构建并生成包体积分析报告 |
| `pnpm check` | 运行循环依赖检查、依赖合规检查、TypeScript 类型检查与拼写检查 |
| `pnpm lint` / `pnpm format` | 执行代码静态检查 / 自动格式化 |
| `pnpm test:unit` | 运行 Vitest 单元测试 |
| `pnpm clean` | 清理构建产物与缓存 |

---

## 安全与生产部署建议

1. **更换 JWT 非对称密钥**：`momo-auth-service` 内置的 `oauth2.jks` 与其他资源服务中的 `public.txt` 仅用于开发联调，生产上线前请使用 `keytool` / `openssl` 重新生成 RSA 密钥对并同步替换。
2. **禁止使用默认凭据**：生产环境务必通过环境变量或配置中心覆盖 MySQL、Redis、Kafka、`schedule-admin`（`SCHEDULE_ADMIN_ACCESS_KEY` / `SCHEDULE_ADMIN_SECRET_KEY`）以及钉钉机器人密钥，勿将真实密码提交至代码仓库。
3. **更换前端持久化加密密钥**：部署前修改 `momo-gateway-web/apps/web-tdesign/.env` 中的 `VITE_APP_STORE_SECURE_KEY`。
4. **控制文档与调试接口暴露**：生产环境建议将 `SWAGGER_ENABLE` 设为 `false`，并通过反向代理（如 Nginx）统一暴露前端静态资源与网关入口，将认证、日志、任务等内部服务收敛至内网访问。
