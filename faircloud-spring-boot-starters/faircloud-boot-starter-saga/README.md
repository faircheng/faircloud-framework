# Saga Starter（基于 RocketMQ + Outbox）

一个面向企业级的分布式事务 Saga 编排框架，支持：

* Saga 正向流程 + 补偿流程
* Outbox 可靠消息
* RocketMQ 顺序消息
* 幂等处理
* 重试机制（指数退避）
* 可扩展的业务接入方式

---

# 一、快速开始

## 1. 引入依赖

```xml
<dependency>
    <groupId>com.faircloud</groupId>
    <artifactId>faircloud-boot-starter-saga</artifactId>
</dependency>
```

---

## 2. 数据库表

### saga_instance

```sql
CREATE TABLE saga_instance (
    saga_id VARCHAR(64) PRIMARY KEY,
    saga_name VARCHAR(64),
    step_index INT,
    status VARCHAR(32),
    context_json TEXT,
    next_retry_time DATETIME,
    retry_count INT
);
```

---

### saga_log（幂等）

```sql
CREATE TABLE saga_log (
    id VARCHAR(64) PRIMARY KEY,
    saga_id VARCHAR(64),
    event_type VARCHAR(64)
);
```

---

### outbox_event

```sql
CREATE TABLE outbox_event(
    id              VARCHAR(64) PRIMARY KEY,
    topic           VARCHAR(128) NOT NULL,
    tag             VARCHAR(64),
    aggregate_id    VARCHAR(64)  NOT NULL, -- 顺序 key（sagaId）
    payload         TEXT         NOT NULL,
    status          VARCHAR(32)  NOT NULL, -- NEW / SENDING / SENT / FAILED
    retry_count     INT DEFAULT 0,
    next_retry_time DATETIME     NOT NULL,
    created_at      DATETIME,
    updated_at      DATETIME,
    INDEX           idx_status_time (status, next_retry_time),
    INDEX           idx_aggregate (aggregate_id)
);
```

---

# 二、配置

## application.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/saga
    username: root
    password: root

rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: saga-producer
```

---

# 三、定义 Saga

## 示例：用户注册流程

```java
@Component
public class RegisterSaga implements SagaDefinition {

    @Override
    public String getName() {
        return "REGISTER";
    }

    @Override
    public List<SagaStep> steps() {

        return List.of(

            // 1. 创建账户
            step("ACCOUNT")
                .action(ctx -> new CreateAccountCmd(ctx.get("userId")))
                .compensation(ctx -> new DeleteAccountCmd(ctx.get("userId")))
                .onSuccess("ACCOUNT_CREATED")
                .onCompensationSuccess("ACCOUNT_DELETED")
                .topic("account.command")
                .compensationTopic("account.command"),

            // 2. 创建认证
            step("AUTH")
                .action(ctx -> new CreateAuthCmd(ctx.get("userId")))
                .compensation(ctx -> new DeleteAuthCmd(ctx.get("userId")))
                .onSuccess("AUTH_CREATED")
                .onCompensationSuccess("AUTH_DELETED")
                .topic("auth.command")
                .compensationTopic("auth.command"),

            // 3. 创建资金账户（注意：不能删除，只能冻结）
            step("LEDGER")
                .action(ctx -> new CreateLedgerCmd(ctx.get("userId")))
                .compensation(ctx -> new FreezeLedgerCmd(ctx.get("userId")))
                .onSuccess("LEDGER_CREATED")
                .onCompensationSuccess("LEDGER_FROZEN")
                .topic("ledger.command")
                .compensationTopic("ledger.command")
        );
    }
}
```

---

# 四、启动 Saga

```java
@Autowired
private SagaOrchestrator orchestrator;

public void register(Long userId) {

    SagaContext ctx = new SagaContext();
    ctx.put("userId", userId);

    orchestrator.start("REGISTER", ctx);
}
```

---

# 五、业务服务实现（消费者）

每个服务需要：

## 1. 监听 Command

```java
@RocketMQMessageListener(
    topic = "account.command",
    consumerGroup = "account-group"
)
@Component
public class AccountConsumer implements RocketMQListener<String> {

    @Override
    public void onMessage(String msg) {

        CreateAccountCmd cmd = JsonUtil.fromJson(msg, CreateAccountCmd.class);

        // 幂等处理
        if (accountExists(cmd.getUserId())) {
            return;
        }

        createAccount(cmd);

        // 发送成功事件
        sendEvent(cmd.getSagaId(), "ACCOUNT_CREATED");
    }
}
```

---

## 2. 补偿逻辑

```java
public void deleteAccount(Long userId) {

    // 幂等
    if (!accountExists(userId)) {
        return;
    }

    delete(userId);
}
```

---

# 六、事件回传（必须）

所有服务执行完成后必须发送事件：

```java
public void sendEvent(String sagaId, String eventType) {

    SagaEvent event = new SagaEvent();
    event.setSagaId(sagaId);
    event.setType(eventType);

    rocketMQTemplate.convertAndSend("saga.event", JsonUtil.toJson(event));
}
```

---

# 七、核心机制说明

---

## 1️⃣ 顺序保证

* 使用 `sagaId` 作为 RocketMQ 的 sharding key
* 保证同一个 Saga 严格顺序执行

---

## 2️⃣ 幂等

必须做到：

* Saga 层：`saga_log` 去重
* 业务层：唯一索引 / 状态判断

---

## 3️⃣ 重试机制

Outbox 自动处理：

* 指数退避（2^n 秒）
* 最大重试次数 10 次
* 超过进入 FAILED

---

## 4️⃣ 补偿机制

原则：

> 补偿 ≠ 回滚

示例：

| 业务      | 补偿方式     |
| ------- | -------- |
| Account | 删除       |
| Auth    | 删除       |
| Ledger  | 冻结（不能删除） |

---

# 八、状态流转

```text
RUNNING
  ↓ 成功
COMPLETED

RUNNING
  ↓ 失败
COMPENSATING
  ↓
FAILED
```

---

# 九、最佳实践（非常重要）

### ✅ 1. Saga 适用于长流程

不要用于简单 CRUD

---

### ✅ 2. 每个 Step 必须幂等

否则重试会导致数据错乱

---

### ✅ 3. 补偿要业务可接受

不能盲目“删除”

---

### ❌ 4. 不要滥用 Saga

注册流程很多时候不需要 Saga

---

# 十、排错指南

| 问题      | 排查              |
| ------- | --------------- |
| Saga 卡住 | 检查是否未发送 event   |
| 重试过多    | 检查幂等            |
| 数据不一致   | 检查补偿逻辑          |
| MQ 顺序错乱 | 检查 sharding key |

---

# 十一、扩展方向

未来可以扩展：

* DSL（JSON/YAML 定义 Saga）
* 可视化流程编排
* Saga 监控后台
* 灰度发布（版本化 Saga）

---

# 十二、总结

这套 Saga Starter 适用于：

* 金融系统
* 核心交易流程
* 多服务强依赖链路

但不适用于：

* 简单业务流程
* 低复杂度系统

---

👉 一句话原则：

**只有当你“必须跨服务保证最终一致性”时，才用 Saga。**

否则，用同步事务就够了。
