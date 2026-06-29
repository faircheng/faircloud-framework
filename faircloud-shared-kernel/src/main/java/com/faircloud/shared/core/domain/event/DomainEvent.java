package com.faircloud.shared.core.domain.event;

/**
 * 领域事件 接口
 *
 * @author Felix Cheng
 */
public interface DomainEvent {

    String getTopic();

    Object getPayload();
}