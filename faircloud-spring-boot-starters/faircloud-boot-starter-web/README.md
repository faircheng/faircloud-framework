# faircloud-boot-starter-web

Web 开发核心启动器，提供统一异常处理、返回格式和 API 文档。

## 功能特性

- 全局异常处理
- 统一返回格式
- Swagger/OpenAPI 文档集成
- i18n 国际化支持

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-web</artifactId>
</dependency>
```

### 2. 自动生效

引入依赖后，以下功能自动生效：

- `GlobalExceptionHandler` 处理全局异常
- `Response<T>` 统一返回格式
- Knife4j API 文档（访问 `/doc.html`）

## 统一返回格式

```java
// 成功响应
return Response.success(data);

// 失败响应
return Response.fail(StatusCodeEnum.A0101);
```

响应结构：
```json
{
  "code": "00000",
  "msg": "success",
  "data": { ... }
}
```

## 异常处理

业务异常会自动捕获并转换为统一格式：

```java
throw new BusinessException(StatusCodeEnum.A0101);
```

## API 文档

访问 `/doc.html` 查看 Swagger 文档。
