package com.faircloud.mybatis.plugins.inner;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.faircloud.mybatis.toolkit.ParameterUtils;
import com.faircloud.shared.model.PageCursorQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.SQLException;

/**
 * 游标分页拦截器
 *
 * @author Felix Cheng
 */
@Slf4j
public class CursorInnerInterceptor implements InnerInterceptor {

    @Override
    public boolean willDoQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        // 1. 判断参数中是否有 CursorPage 类型的参数
        PageCursorQuery page = ParameterUtils.findPage(parameter).orElse(null);
        if (page != null && resultHandler == Executor.NO_RESULT_HANDLER) {
            log.info("Cursor Inner Interceptor will do query:{}", page);
            return true;
        } else {
            return true;
        }
    }

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds,
        ResultHandler resultHandler, BoundSql boundSql) {
        log.info("Cursor Inner Interceptor before query");
        // 游标分页 select * from iam_users where id > #{marker} limit #{maxItems}
        PageCursorQuery page = ParameterUtils.findPage(parameter).orElse(null);
        if (null != page) {
            // 2. 解析 cursor
            String buildSql = boundSql.getSql();
            // 3. 解析 ORDER BY

            // 4. 构建 cursor 条件

            // 5. 重写 SQL
        }
    }
}
