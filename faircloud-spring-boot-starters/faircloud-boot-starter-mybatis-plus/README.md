# faircloud-boot-starter-mybatis-plus

MyBatis-Plus 增强启动器，提供分页插件和游标分页支持。

## 功能特性

- 分页插件自动配置
- 游标分页支持
- MySQL 数据库适配

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-mybatis-plus</artifactId>
</dependency>
```

### 2. 配置数据源

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_db
    username: root
    password: password
```

## 分页查询

```java
// 使用 MyBatis-Plus 分页
Page<User> page = new Page<>(1, 10);
userMapper.selectPage(page, queryWrapper);

// 转换为统一响应格式
PageResponse<User> response = PageResponse.of(page);
```

## 游标分页

适用于大数据量滚动加载场景：

```java
// 游标分页查询
PageCursorQuery query = new PageCursorQuery();
query.setCursor(lastId);
query.setSize(20);

List<User> users = userMapper.selectByCursor(query);
```

## 注意事项

- 默认数据库类型为 MySQL
- 分页插件已自动添加到拦截器链
