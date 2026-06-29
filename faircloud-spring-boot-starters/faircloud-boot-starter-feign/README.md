# faircloud-boot-starter-feign

Feign 远程调用启动器，提供 Token 自动透传。

## 功能特性

- Authorization Header 自动透传
- 请求拦截器配置

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-feign</artifactId>
</dependency>
```

### 2. 启用 Feign 客户端

```java
@EnableFeignClients
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

## Token 透传

当使用 Feign 调用其他服务时，当前请求的 `Authorization` Header 会自动透传到下游服务：

```java
@FeignClient(name = "user-service")
public interface UserClient {

    @GetMapping("/users/{id}")
    User getUser(@PathVariable Long id);
}
```

下游服务会收到相同的 Authorization Header，实现无感知的 Token 传递。

## 注意事项

- 仅支持 Servlet 环境下的请求透传
- 异步调用时需要手动传递 Token
