package com.faircloud.mybatis.toolkit;

import com.faircloud.shared.model.PageCursorQuery;

import java.util.Map;
import java.util.Optional;

/**
 * 参数工具类
 *
 * @author Felix Cheng
 */
public class ParameterUtils {

    private ParameterUtils() {

    }

    /**
     * 查找分页参数
     *
     * @param parameterObject 参数对象
     * @return 分页参数
     */
    public static Optional<PageCursorQuery> findPage(Object parameterObject) {
        if (parameterObject != null) {
            if (parameterObject instanceof Map<?, ?> parameterMap) {
                for (Map.Entry<?, ?> entry : parameterMap.entrySet()) {
                    if (entry.getValue() != null && entry.getValue() instanceof PageCursorQuery) {
                        return Optional.of((PageCursorQuery) entry.getValue());
                    }
                }
            } else if (parameterObject instanceof PageCursorQuery) {
                return Optional.of((PageCursorQuery) parameterObject);
            }
        }
        return Optional.empty();
    }
}
