package com.faircloud.shared.core.domain.model;

import com.faircloud.shared.core.domain.event.DomainEvent;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * 聚合根
 *
 * @author Felix Cheng
 */
public abstract class Aggregate {

    /**
     * 领域事件
     */
    private final List<DomainEvent> domainEvents = Lists.newArrayList();

    protected void raiseEvent(DomainEvent event) {
        if (event == null) return;
        domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        List<DomainEvent> events = Lists.newArrayList(domainEvents);
        domainEvents.clear();
        return events;
    }
}
