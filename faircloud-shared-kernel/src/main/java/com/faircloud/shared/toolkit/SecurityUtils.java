package com.faircloud.shared.toolkit;

import lombok.Data;

/**
 * 上下文获取
 *
 * @author Felix Cheng
 */
public class SecurityUtils {

    private SecurityUtils() {
        /* This utility class should not be instantiated */
    }

    private static final ThreadLocal<UserInfo> THREAD_LOCAL_USER = new ThreadLocal<>();

    /**
     * 默认账户ID，当用户ID为空时使用
     */
    public static final Long ANONYMOUS_USER_ID = 0L;

    public static final String ANONYMOUS_USERNAME = "anonymous";

    public static final Long ANONYMOUS_TENANT_ID = 0L;

    public static void setUserInfo(UserInfo user) {
        THREAD_LOCAL_USER.set(user);
    }

    public static Long getUserId() {
        return THREAD_LOCAL_USER.get() == null ? ANONYMOUS_USER_ID : THREAD_LOCAL_USER.get().getUserId();
    }

    public static Long getAccountId() {
        return THREAD_LOCAL_USER.get() == null ? ANONYMOUS_TENANT_ID : THREAD_LOCAL_USER.get().getAccountId();
    }

    public static String getUsername() {
        return THREAD_LOCAL_USER.get() == null ? ANONYMOUS_USERNAME : THREAD_LOCAL_USER.get().getUsername();
    }

    public static void clear() {
        THREAD_LOCAL_USER.remove();
    }

    @Data
    public static class UserInfo {

        private Long accountId;

        private Long userId;

        private String username;
    }
}
