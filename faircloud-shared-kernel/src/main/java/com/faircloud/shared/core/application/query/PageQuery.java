package com.faircloud.shared.core.application.query;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;

/**
 * 分页查询对象（CQRS 应用层使用）
 *
 * <p>作为 {@link QueryHandler} 的入参，在应用层内部流转，不含 Bean Validation 注解，
 * 由构造函数自行校验参数合法性。
 * HTTP API 层的分页请求参数请使用 {@link com.faircloud.shared.model.PageRequest}。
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
