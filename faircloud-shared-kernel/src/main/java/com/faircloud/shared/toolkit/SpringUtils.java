package com.faircloud.shared.toolkit;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * Spring 工具类，由 web starter 通过 AutoConfiguration.imports 注册为 Bean，
 * 无需在业务代码中手动声明
 *
 * @author Felix Cheng
 */
public class SpringUtils implements ApplicationContextAware {

    private static ApplicationContext context;

    private SpringUtils() {

    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        SpringUtils.setContext(applicationContext);
    }

    public static void setContext(ApplicationContext context) {
        SpringUtils.context = context;
    }

    public static <T> T getBean(Class<T> t) {
        return context.getBean(t);
    }

    public static Object getBean(String name) {
        return context.getBean(name);
    }
}
