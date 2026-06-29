package com.faircloud.shared.core.domain.repository;

import com.faircloud.shared.core.domain.model.Aggregate;

import java.util.Optional;

/**
 * 持久化
 *
 * @author Felix Cheng
 */
public interface Repository<T extends Aggregate, ID> {

    /**
     * 新增
     *
     * @param aggregate 聚合根
     */
    void save(T aggregate);

    /**
     * 删除
     *
     * @param aggregate 聚合根
     */
    void delete(T aggregate);

    /**
     * 通过ID寻找Aggregate
     *
     * @param id 主键
     * @return 集合根
     */
    Optional<T> findById(ID id);
}
