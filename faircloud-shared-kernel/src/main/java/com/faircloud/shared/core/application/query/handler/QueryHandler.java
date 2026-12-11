package com.faircloud.shared.core.application.query.handler;

import com.faircloud.shared.core.application.ApplicationService;
import com.faircloud.shared.core.application.query.Query;

import java.util.Optional;

/**
 * 查询处理器
 *
 * @param <Q> 命令
 *
 * @author Felix Cheng
 */
public interface QueryHandler<Q extends Query,R> extends ApplicationService {

    /**
     * 处理命令
     *
     * @param query 命令
     * @return 响应
     */
    R handle(Q query);
}