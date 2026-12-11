# faircloud-boot-starter-catchlog

日志捕获启动器，提供 API 请求日志和方法执行日志记录功能。

## 功能特性

- API 请求日志记录
- 方法执行日志记录
- 可配置的日志级别

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-catchlog</artifactId>
</dependency>
```

## 功能说明

### 请求日志

自动记录 HTTP 请求信息：
- 请求路径
- 请求方法
- 请求参数
- 响应结果
- 执行时间

### 方法日志

可通过注解标记需要记录的方法执行日志。

## 配置项

```yaml
faircloud:
  catchlog:
    enabled: true
    level: info
```

## 注意事项

- 建议在生产环境设置合适的日志级别
- 敏感信息应在记录前进行脱敏处理
