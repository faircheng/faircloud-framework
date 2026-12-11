package com.faircloud.mybatis.spring.autoconfigure;

import com.faircloud.mybatis.plugins.inner.CursorInnerInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

/**
 * Mybatis Plus Config
 *
 * @author Felix Cheng
 */
@AutoConfiguration
public class MybatisPlusAutoConfiguration {

    /**
     * 默认数据库类型，可通过配置覆盖
     */
    private static final DbType DEFAULT_DB_TYPE = DbType.MYSQL;

    /**
     * 添加分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 如果配置多个插件, 切记分页最后添加
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DEFAULT_DB_TYPE));
        // 添加游标分页，游标分页与Pagination二选一
        interceptor.addInnerInterceptor(new CursorInnerInterceptor());
        return interceptor;
    }
}
