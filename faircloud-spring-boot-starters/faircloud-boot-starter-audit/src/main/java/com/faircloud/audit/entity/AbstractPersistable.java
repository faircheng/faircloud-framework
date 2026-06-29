package com.faircloud.audit.entity;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * 持久化主键
 *
 * @author Felix Cheng
 */
@Getter
@Setter
@MappedSuperclass
public abstract class AbstractPersistable<T> {

    @Id
    private T id;
}
