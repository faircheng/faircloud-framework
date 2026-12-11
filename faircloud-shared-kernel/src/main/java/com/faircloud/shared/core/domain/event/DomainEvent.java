package com.faircloud.shared.core.domain.event;

/**
 * 领域事件接口
 *
 * <p>聚合根通过 {@code raiseEvent(DomainEvent)} 收集领域事件，
 * 应用层在保存聚合根后调用 {@code DomainEventPublisher} 将事件发布至消息队列。
 *
 * <p>{@code getTopic()} 对应 MQ Topic；{@code getPayload()} 通常返回一个 {@link Event} 子类实例，
 * 作为可跨服务传输的消息体。
 *
 * @author Felix Cheng
 */
public interface DomainEvent {

    String getTopic();

    Object getPayload();
}