# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

**FairCloud Framework** 是企业级 Spring Boot Starter 框架，提供统一的依赖管理和基础设施组件。

- **语言版本**: Java 25
- **架构风格**: DDD + CQRS
- **核心框架**: Spring Boot 4.1.0、Spring Cloud 2025.1.2、Spring Cloud Alibaba 2025.1.0.0

## 模块结构

```
faircloud-framework/
├── faircloud-framework-dependencies/  # BOM 版本管理，所有模块版本在此统一声明
├── faircloud-framework-parent/        # 父 POM，管理插件和公共依赖
├── faircloud-shared-kernel/           # 共享内核，所有 Starter 的公共依赖
│   └── src/main/java/com/faircloud/shared/
│       ├── core/                      # DDD 核心抽象
│       │   ├── application/           # CQRS (Command/Query Handler)
│       │   └── domain/                # DDD (Aggregate/Entity/Repository)
│       ├── model/                     # 统一响应 (Response/PageResponse)
│       ├── enums/                     # 状态码枚举 (StatusCodeEnum)
│       ├── exception/                 # 业务异常 (BusinessException)
│       └── toolkit/                   # 工具类 (SecurityUtils/SpringUtils)
└── faircloud-spring-boot-starters/    # Starter 模块集合
    ├── faircloud-boot-starter-web/          # Web 核心 (GlobalExceptionHandler)
    ├── faircloud-boot-starter-auth/         # 认证授权 (JWT 拦截器)
    ├── faircloud-boot-starter-feign/        # 远程调用 (Token 透传)
    ├── faircloud-boot-starter-mybatis-plus/ # 数据库增强 (分页/游标)
    ├── faircloud-boot-starter-catchlog/     # 日志捕获
    ├── faircloud-boot-starter-saga/         # Saga 分布式事务
    ├── fairair-boot-starter-audit/          # 审计功能
    ├── faircloud-boot-starter-crypto/       # 国密加密 (SM2/SM3/SM4)
    └── faircloud-boot-starter-storage/      # 存储服务 (OSS/MinIO/Local)
```

## 开发命令

```bash
# 构建整个项目
mvn clean install

# 构建跳过测试
mvn clean install -DskipTests

# 运行测试
mvn test

# 运行单个测试类
mvn test -Dtest=ClassName

# 仅编译
mvn compile
```

## 关键架构模式

### 分层与 CQRS

| 层 | 分页对象 | 参数校验 |
|----|---------|---------|
| HTTP Controller | `PageRequest` (Bean Validation) | `@NotNull`, `@Min`, `@Max` |
| Application Service | `PageQuery` (record) | 构造函数自校验 |

**关键文件**:
- `faircloud-shared-kernel/.../model/PageRequest.java` - HTTP 层分页入参
- `faircloud-shared-kernel/.../application/query/PageQuery.java` - 应用层分页对象

### 统一响应

所有 API 返回 `Response<T>`:
```java
Response.success(data);           // 成功
Response.fail(StatusCodeEnum.A0402); // 失败
```

**关键文件**: `faircloud-shared-kernel/.../model/Response.java`

### 状态码体系

`StatusCodeEnum` 采用三级结构：
- **A 类** (Axxxx): 用户端错误
- **B 类** (Bxxxx): 系统执行出错
- **C 类** (Cxxxx): 第三方服务出错

**关键文件**: `faircloud-shared-kernel/.../enums/StatusCodeEnum.java`

### Starter 开发规范

自动配置类使用 `@AutoConfiguration` + `@EnableConfigurationProperties`：
```java
@AutoConfiguration
@EnableConfigurationProperties(CryptoProperties.class)
public class CryptoAutoConfiguration { }
```

配置类放在 `spring/autoconfigure/` 包下，属性类放在 `properties/` 包下。

### DDD 聚合根

聚合根通过 `raiseEvent()` 发布领域事件：
```java
public abstract class Aggregate {
    protected void raiseEvent(DomainEvent event);
    public List<DomainEvent> getDomainEvents();
}
```

**关键文件**: `faircloud-shared-kernel/.../core/domain/model/Aggregate.java`

## 编码规范

详见 `.claude/rules/` 目录：
- `architecture.md` - 技术选型与模块结构
- `ddd-cqrs.md` - DDD + CQRS 核心抽象
- `codestyle.md` - 编码风格与异常处理
- `api.md` - 统一响应与状态码
- `security.md` - 认证授权与加密
- `web.md` - 全局异常处理

## 常见任务

### 新增 Starter 模块

1. 在 `faircloud-spring-boot-starters/` 下创建模块目录
2. 在 `faircloud-framework-dependencies/pom.xml` 添加 `<dependencyManagement>`
3. 创建 `spring/autoconfigure/` 包放置自动配置类
4. 创建 `properties/` 包放置配置属性类

### 添加状态码

在 `StatusCodeEnum` 中按分类添加，遵循 A/B/C 三级结构。

### 全局异常处理

`GlobalExceptionHandler` 处理顺序：
1. `MethodArgumentNotValidException` - 参数校验
2. `HttpMessageNotReadableException` - 请求体解析
3. `BusinessException` - 业务异常
4. `Exception` - 通用异常
