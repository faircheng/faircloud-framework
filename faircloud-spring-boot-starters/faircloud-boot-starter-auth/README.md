# faircloud-boot-starter-auth

认证授权启动器，提供 JWT Token 解析和用户上下文管理。

## 功能特性

- JWT Token 自动解析
- 用户上下文 ThreadLocal 管理
- 权限拦截器

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-auth</artifactId>
</dependency>
```

### 2. 配置 OAuth2 资源服务器

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://your-auth-server
```

## 用户上下文

在业务代码中获取当前用户：

```java
// 获取用户 ID
Long userId = SecurityUtils.getUserId();

// 获取账户 ID（未登录时返回默认值 1）
Long accountId = SecurityUtils.getAccountId();

// 清除上下文（通常由拦截器自动处理）
SecurityUtils.clear();
```

## 注意事项

- 拦截器会在请求结束后自动清除用户上下文
- 确保 SecurityConfig 放行了需要公开访问的路径
