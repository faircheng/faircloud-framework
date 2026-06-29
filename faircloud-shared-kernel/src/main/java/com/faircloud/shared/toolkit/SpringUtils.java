package com.faircloud.shared.toolkit;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring工具类
 *
 * @author Felix Cheng
 */
@Component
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
