package com.faircloud.shared.core.domain.event;

import com.faircloud.shared.model.DTO;

/**
 * 集成事件基类（Integration Event）
 *
 * <p>用于跨服务/跨上下文传递的事件 DTO，可序列化传输。
 * 与 {@link DomainEvent} 的区别：
 * <ul>
 *   <li>{@link DomainEvent} 是聚合根内部产生的领域事件接口，由 {@code DomainEventPublisher} 发布到消息队列</li>
 *   <li>{@code Event} 是实际通过消息队列或 REST 传递的 DTO 载体，通常由 DomainEvent 的 {@code getPayload()} 返回</li>
 * </ul>
 *
 * @author Felix Cheng
 */
public abstract class Event extends DTO {

}
