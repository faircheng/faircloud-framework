# FairCloud Framework

公司级 Spring Boot Starter 框架，提供统一的依赖管理和基础设施组件。

## 项目结构

```
faircloud-framework/
├── faircloud-framework-dependencies  # 依赖版本管理（BOM）
├── faircloud-framework-parent        # 父 POM，管理插件和公共依赖
├── faircloud-shared-kernel           # 共享内核，通用模型和工具类
└── faircloud-spring-boot-starters/   # Starter 模块集合
    ├── faircloud-boot-starter-web          # Web 开发核心
    ├── faircloud-boot-starter-auth         # 认证授权
    ├── faircloud-boot-starter-feign        # Feign 远程调用
    ├── faircloud-boot-starter-mybatis-plus # MyBatis-Plus 增强
    └── faircloud-boot-starter-catchlog     # 日志捕获
```

## 版本要求

| 组件 | 版本 |
|------|------|
| Java | 23 |
| Spring Boot | 4.1.0-M4 |
| Spring Cloud | 2025.1.1 |
| Spring Cloud Alibaba | 2025.1.0.0 |
| MyBatis-Plus | 3.5.16 |

## 快速开始

### 1. 添加父 POM

```xml
<parent>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-framework-parent</artifactId>
    <version>1.0-SNAPSHOT</version>
</parent>
```

### 2. 按需引入 Starter

```xml
<dependencies>
    <!-- Web 开发 -->
    <dependency>
        <groupId>com.faircloud</groupId>
        <artifactId>faircloud-boot-starter-web</artifactId>
    </dependency>

    <!-- 认证授权 -->
    <dependency>
        <groupId>com.faircloud</groupId>
        <artifactId>faircloud-boot-starter-auth</artifactId>
    </dependency>

    <!-- MyBatis-Plus -->
    <dependency>
        <groupId>com.faircloud</groupId>
        <artifactId>faircloud-boot-starter-mybatis-plus</artifactId>
    </dependency>

    <!-- Feign 远程调用 -->
    <dependency>
        <groupId>com.faircloud</groupId>
        <artifactId>faircloud-boot-starter-feign</artifactId>
    </dependency>
</dependencies>
```

## 模块说明

### faircloud-shared-kernel

核心共享内核，包含：
- 统一响应模型 (`Response`, `PageResponse`)
- 状态码枚举 (`StatusCodeEnum`)
- 业务异常 (`BusinessException`)
- DDD 基础抽象 (`Aggregate`, `Entity`, `ValueObject`, `Repository`)
- 工具类 (`IdWorker`, `SecurityUtils`, `SpringUtils`)

### faircloud-boot-starter-web

Web 开发核心启动器：
- 全局异常处理 (`GlobalExceptionHandler`)
- 统一返回格式
- Swagger/OpenAPI 文档集成
- i18n 国际化支持

### faircloud-boot-starter-auth

认证授权启动器：
- JWT Token 解析
- 用户上下文管理
- 权限拦截器

### faircloud-boot-starter-feign

Feign 远程调用启动器：
- Token 自动透传
- 请求拦截器

### faircloud-boot-starter-mybatis-plus

MyBatis-Plus 增强启动器：
- 分页插件配置
- 游标分页支持

### faircloud-boot-starter-catchlog

日志捕获启动器：
- API 请求日志
- 方法执行日志

## 构建

```bash
mvn clean install
```

## 测试

```bash
mvn test
```

## 许可证

Apache License 2.0
