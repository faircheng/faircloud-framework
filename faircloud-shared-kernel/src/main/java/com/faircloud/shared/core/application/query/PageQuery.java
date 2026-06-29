package com.faircloud.shared.core.application.query;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;

/**
 * 分页查询对象
 *
 * @author Felix Cheng
 */
public record PageQuery(Integer pageNumber, Integer pageSize, String sortBy, Boolean asc) implements Query {

    public PageQuery {
        if (pageNumber < 1) {
            throw new BusinessException(StatusCodeEnum.A0402);
        }
        if (pageSize < 1) {
            throw new BusinessException(StatusCodeEnum.A0402);
        }
    }
}
