# A02 Boot

> 一个「开箱即用、按需装配」的 Spring Boot 3 多模块脚手架。

[![CI](https://github.com/xw19980224/a02-boot-scaffold/actions/workflows/ci.yml/badge.svg)](https://github.com/xw19980224/a02-boot-scaffold/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17-orange)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.8-brightgreen)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen)](https://github.com/xw19980224/a02-boot-scaffold/pulls)

A02 Boot 把中小型后台/门户项目里反复出现的基础设施，收敛成一组**可独立引入的 Spring Boot Starter**：统一响应、异常处理、参数校验、鉴权、数据访问、缓存、幂等、限流、日志、链路、定时任务、消息队列。业务工程只依赖需要的 starter，不必复制粘贴一套「祖传 common」。

项目当前为 `0.0.1`，API 仍可能调整；但 `a02-demo` 已可直接启动，`mvn clean verify` 全绿。

---

## 为什么又是一个脚手架

常见脚手架的痛点是「一开始全都给你，后面全都拆不掉」。A02 Boot 的取舍是：

- **按需装配**：每个能力一个 starter，引不引由业务决定；核心模块不反向依赖 Web。
- **约定优先**：统一 `ApiResponse`、统一异常码、统一审计字段，减少团队内「各写一套」。
- **可替换**：鉴权用 Sa-Token，ORM 用 MyBatis-Plus，缓存用 Redisson；都通过自动配置暴露扩展点，不把业务锁死。
- **能跑起来**：仓库自带 `a02-demo`，不连数据库也能在 30 秒内看到接口、校验、脱敏和日志效果。

---

## 特性一览

| 领域 | 能力 |
| --- | --- |
| 统一 Web 层 | `ApiResponse` 统一响应、`GlobalExceptionHandler` 全局异常、CORS、SpringDoc、启动 Banner |
| 参数校验 | `@Chinese`、`@Mobile`、`@Email`、`@IdCard`、`@Flag`、`@Xss`、`@InEnum`，以及 `CreateGroup` / `UpdateGroup` 分组 |
| 认证鉴权 | Sa-Token 集成，`StpKit` 管理 `DEFAULT` / `ADMIN` / `USER` 多账号体系，`LoginHelper` 封装登录用户上下文 |
| 数据访问 | MyBatis-Plus、`BaseEntity` 审计字段自动填充、逻辑删除、乐观锁、`PageQuery` 分页参数 |
| 缓存与锁 | Redisson、`RedisUtils` 常用缓存/原子操作封装 |
| 接口防护 | `@Idempotent` 幂等、`@RateLimiter` 限流，均基于 Redis |
| 日志与链路 | `TraceIdFilter` 注入 `X-Trace-Id` 并写入 MDC；`@WebLog` 发布操作日志事件；Logback 统一格式 |
| 定时任务 | XXL-Job 执行器自动配置 + 任务执行日志切面 |
| 消息队列 | RabbitMQ `EventPublisher`；Kafka starter 预留 |
| 社交登录 | `SocialLogin` 扩展点，内置微信小程序 Mock 实现 |
| 数据脱敏 | `@Desensitize` 支持手机号、身份证、邮箱、银行卡、姓名、地址、密码、自定义 |

> Kafka、Crypto 目前只有模块骨架与依赖管理，尚未提供自动配置实现；见 [Roadmap](#roadmap)。

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8+ / Redis 6+（仅 `a02-admin`、`a02-portal` 需要）

### 1. 构建

```bash
git clone https://github.com/xw19980224/a02-boot-scaffold.git
cd a02-boot-scaffold
mvn -B -ntp clean package
```

### 2. 启动示例服务（无需数据库）

```bash
java -jar a02-app/a02-demo/target/a02-demo-0.0.1.jar
```

打开 <http://localhost:8083/swagger-ui.html>，或直接验证：

```bash
curl "http://localhost:8083/demo/hello?name=A02"

curl -X POST "http://localhost:8083/demo/users" \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","mobile":"13800138000","email":"alice@example.com"}'
```

第二个接口会返回脱敏后的 `138****8000`、`a***@example.com`，用于演示校验、统一响应、操作日志与脱敏链路。

### 3. 启动后台服务（需要 MySQL + Redis）

```bash
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS a02_boot DEFAULT CHARSET utf8mb4;"

export MYSQL_HOST=127.0.0.1
export MYSQL_PORT=3306
export MYSQL_DATABASE=a02_boot
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=your-password
export REDIS_HOST=127.0.0.1
export REDIS_PORT=6379

java -jar a02-app/a02-admin/target/a02-admin-0.0.1.jar
```

后台服务默认端口 `8080`，Swagger 地址 <http://localhost:8080/swagger-ui.html>，Druid 监控地址 <http://localhost:8080/druid/>（需先设置 `DRUID_PASSWORD`）。

> 项目暂未内置业务表结构，首次启动只需一个空库；后续可接入 Flyway/Liquibase 管理迁移。

### 4. 其他服务

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| `a02-admin` | 8080 | 后台管理，依赖 MySQL + Redis |
| `a02-event` | 8081 | 定时任务/事件服务，按需连接 XXL-Job、Kafka、RabbitMQ |
| `a02-portal` | 8082 | 前台门户，依赖 MySQL + Redis，默认 `dev` profile |
| `a02-demo` | 8083 | 零依赖示例，适合本地体验与集成测试 |

### 5. Docker

```bash
docker build -f a02-app/a02-portal/Dockerfile -t a02-portal .
docker run --rm -p 8082:8082 \
  -e MYSQL_HOST=host.docker.internal \
  -e MYSQL_DATABASE=a02_boot \
  -e MYSQL_USERNAME=root \
  -e MYSQL_PASSWORD=your-password \
  -e REDIS_HOST=host.docker.internal \
  a02-portal
```

`a02-admin`、`a02-event`、`a02-demo` 可复用同一 Dockerfile 结构，替换模块路径与端口即可。

---

## 模块地图

```text
a02-boot
├── a02-dependencies          # 依赖版本 BOM
├── a02-common                # 通用响应、枚举、实体、工具类（不依赖 Spring Web）
├── a02-framework
│   ├── a02-spring-boot-starter-core          # 异常、校验注解、Spring/IP 工具
│   ├── a02-spring-boot-starter-web           # 统一响应/异常、CORS、SpringDoc、日志、链路、脱敏
│   ├── a02-spring-boot-starter-sa-token      # Sa-Token、多账号体系、登录上下文
│   ├── a02-spring-boot-starter-protection    # 幂等、限流
│   ├── a02-spring-boot-starter-redis         # Redisson、RedisUtils
│   ├── a02-spring-boot-starter-mybatis-plus  # MyBatis-Plus、审计填充、分页
│   ├── a02-spring-boot-starter-xxl-job       # XXL-Job 执行器与日志切面
│   ├── a02-spring-boot-starter-rabbitmq      # 事件发布
│   ├── a02-spring-boot-starter-social        # 社交登录扩展点（微信 Mock）
│   ├── a02-spring-boot-starter-kafka         # 预留
│   └── a02-spring-boot-starter-crypto        # 预留
├── a02-module                # 业务模块聚合位，当前为空
└── a02-app
    ├── a02-admin
    ├── a02-portal
    ├── a02-event
    └── a02-demo
```

### 架构

```mermaid
flowchart TB
    subgraph App["应用层 a02-app"]
        Admin["a02-admin :8080"]
        Portal["a02-portal :8082"]
        Event["a02-event :8081"]
        Demo["a02-demo :8083"]
    end

    subgraph Framework["框架层 a02-framework"]
        Web["starter-web"]
        Sa["starter-sa-token"]
        MP["starter-mybatis-plus"]
        Redis["starter-redis"]
        Protect["starter-protection"]
        Job["starter-xxl-job"]
        MQ["starter-rabbitmq / kafka"]
        Social["starter-social"]
    end

    Common["a02-common"]
    Core["starter-core"]
    Deps["a02-dependencies (BOM)"]

    App --> Framework
    Framework --> Core
    Framework --> Common
    Core --> Common
    Deps -.管理版本.-> App
    Deps -.管理版本.-> Framework
```

---

## 配置说明

所有敏感项已从代码中移除，统一通过环境变量注入。未设置时使用括号内的本地默认值。

| 环境变量 | 默认值 | 用途 |
| --- | --- | --- |
| `MYSQL_HOST` | `127.0.0.1` | MySQL 地址 |
| `MYSQL_PORT` | `3306` | MySQL 端口 |
| `MYSQL_DATABASE` | `a02_boot` | 数据库名 |
| `MYSQL_USERNAME` | `root` | 数据库用户 |
| `MYSQL_PASSWORD` | 空 | 数据库密码 |
| `REDIS_HOST` | `127.0.0.1` | Redis 地址 |
| `REDIS_PORT` | `6379` | Redis 端口 |
| `REDIS_DATABASE` | `0` | Redis 库 |
| `REDIS_PASSWORD` | 空 | Redis 密码 |
| `DRUID_USERNAME` | `admin` | Druid 监控登录名 |
| `DRUID_PASSWORD` | 空 | Druid 监控密码，生产环境务必设置 |
| `WX_MINIAPP_APPID` | 空 | 微信小程序 AppID |
| `WX_MINIAPP_SECRET` | 空 | 微信小程序 Secret |
| `XXL_JOB_ADMIN_ADDRESS` | `http://127.0.0.1:8080/xxl-job-admin` | 调度中心地址 |
| `XXL_JOB_ACCESS_TOKEN` | 空 | 调度中心通信 token |
| `XXL_JOB_EXECUTOR_IP` | 空（自动选择） | 执行器注册 IP |
| `XXL_JOB_LOG_PATH` | `./data/applogs/xxl-job/jobhandler` | 任务日志目录 |
| `KAFKA_BOOTSTRAP_SERVERS` | `127.0.0.1:9092` | Kafka 地址 |

生产/测试环境可参考 `a02-app/a02-portal/src/main/resources/application-prod.yml`，使用 profile 覆盖本地默认值。

---

## 工程约定

### 统一响应

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1797144296378
}
```

- HTTP 状态码恒为 `200`，调用方以 `code` 判断业务结果。
- 失败时 `data` 为 `null`，`message` 可直接展示给用户。
- 常用错误码见 `ResponseEnum`：`400` 参数错误、`401` 未登录、`403` 禁止访问、`404` 不存在、`500` 服务异常。

### 异常处理

业务代码抛出 `BizException` 即可，`GlobalExceptionHandler` 会统一转换为 `ApiResponse`；参数校验失败、Sa-Token 未登录/无权限也已纳入统一处理。

### 审计字段

继承 `BaseEntity` 的实体自动获得：

| 字段 | 行为 |
| --- | --- |
| `createBy` / `createTime` | 插入时填充，操作人取当前登录用户，未登录记为 `system` |
| `updateBy` / `updateTime` | 插入、更新时填充 |
| `isDeleted` | 逻辑删除，`0` 正常、`1` 删除 |
| `version` | 乐观锁版本号 |

### 多账号体系

```java
// admin 端登录
LoginHelper.login(StpKit.ADMIN, loginUser);

// 当前 admin 登录用户
LoginUser user = LoginHelper.getLoginUser(StpKit.ADMIN);
```

`StpKit.DEFAULT`、`StpKit.ADMIN`、`StpKit.USER` 三套会话互不干扰，适合「后台 + 门户 + 小程序」共用一套后端。

### 本地构建

```bash
mvn -B -ntp clean verify
```

CI 使用同一命令，JDK 17 + Ubuntu；`a02-demo` 自带 4 个测试，不依赖外部中间件。

---

## Roadmap

- [x] 多模块骨架与依赖 BOM
- [x] 统一响应 / 异常 / 校验 / 脱敏 / 链路
- [x] Sa-Token 多账号体系
- [x] MyBatis-Plus 审计字段、逻辑删除、分页
- [x] 幂等、限流、Redis、XXL-Job、RabbitMQ
- [x] 可运行的 demo 与 CI
- [ ] Docker Compose 一键拉起 MySQL / Redis / XXL-Job
- [ ] Flyway 数据库版本管理
- [ ] `storage`（本地/OSS/COS/MinIO）、`sms`、`email`、`auth`、`quartz` 等 starter
- [ ] Kafka、Crypto 自动配置实现
- [ ] Testcontainers 集成测试与更高覆盖率
- [ ] Micrometer + OpenTelemetry 可观测性示例

---

## ☕ 优化悬赏：请贡献者喝咖啡

这个项目还在持续打磨。任何能让它**更稳、更快、更好用**的改动都欢迎，包括但不限于：

- 并发、安全、性能、可维护性问题
- 新的 Starter / 自动配置 / 扩展点
- 文档、示例、测试、CI 改进
- Bug 修复与兼容性处理

### 参与方式

1. 新开一个 Issue，标题以 `[优化提案]` 开头，说明**现状、问题、方案、预期收益与风险**。
2. 附上**完整的调整方案与代码**（PR 或 diff 均可）；只提问题也欢迎，但咖啡优先给可落地的方案。
3. 方案被采纳并合并后，维护者会通过 Issue 联系你，**请喝一杯咖啡（约 ¥30，特别优秀的方案可以加杯）**。

### 小规则

- 同一提案以最早提交的 Issue/PR 为准。
- 纯格式化、无收益的重构、破坏现有兼容性的改动不在奖励范围。
- 这是维护者的小额心意，不是外包报酬；金额与名额由维护者根据实际情况确定。
- 最终解释权归项目维护者所有。

如果你暂时没时间写代码，点一个 Star、提一个可复现的 Bug，同样是对项目最大的支持。

---

## 贡献

```bash
# 1. Fork 并克隆
git checkout -b feat/your-feature

# 2. 开发并自测
mvn -B -ntp clean verify

# 3. 提交（建议 Conventional Commits）
git commit -m "feat: add xxx starter"
git push origin feat/your-feature
```

提交 PR 前请确认：

- [ ] `mvn -B -ntp clean verify` 通过
- [ ] 新增公共 API 有 Javadoc
- [ ] 配置项有默认值或文档说明
- [ ] 不提交任何真实密钥、内网地址、个人路径

---

## License

[MIT](LICENSE) © 2026 a02-boot contributors
