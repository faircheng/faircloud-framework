package com.faircloud.shared.core.infrastructure.event;

import com.faircloud.shared.core.domain.event.DomainEvent;

import java.util.List;

/**
 * 领域事件发布者
 *
 * @author Felix Cheng
 */
public interface DomainEventPublisher {

    void publishEvent(DomainEvent event);

    void publishEvent(List<DomainEvent> events);
}
