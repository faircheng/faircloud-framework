package com.faircloud.shared.constants;

/**
 * 超出限制数 常量
 * @author Felix Cheng
 */
public class LimitExceededConstants {

    /**
     * 一个云账号中的RAM用户个数
     */
    public static final int IAM_USER = 5000;

    /**
     * 一个IAM用户允许加入的用户组个数
     */
    public static final int USER_GROUP = 10;

    /**
     * 一个云账号允许创建的访问密钥个数
     */
    public static final int ACCESS_KEY_ACCOUNT = 5;

    /**
     * 一个IAM用户允许创建的访问密钥个数
     */
    public static final int ACCESS_KEY_USER = 2;

    /**
     * 一个IAM用户允许绑定的系统策略个数
     */
    public static final int USER_SYSTEM_POLICY = 20;

    /**
     * 一个IAM用户允许绑定的自定义策略个数
     */
    public static final int USER_CUSTOM_POLICY = 10;

    /**
     * 一个IAM用户允许绑定的标签个数
     */
    public static final int USER_LABEL = 20;

    /**
     * 一个云账号中的用户组个数
     */
    public static final int GROUP = 300;

    /**
     * 一个用户组允许绑定的系统策略个数
     */
    public static final int GROUP_SYSTEM_POLICY = 20;

    /**
     * 一个用户组允许绑定的自定义策略个数
     */
    public static final int GROUP_CUSTOM_POLICY = 10;

    /**
     * 一个云账号中的IAM角色个数
     */
    public static final int ROLE = 1000;

    /**
     * 一个IAM角色允许绑定的系统策略个数
     */
    public static final int ROLE_SYSTEM_POLICY = 20;

    /**
     * 一个IAM角色允许绑定的自定义策略个数
     */
    public static final int ROLE_CUSTOM_POLICY = 10;

    /**
     * 一个云账号中允许创建的自定义策略个数
     */
    public static final int POLICY = 1500;

    /**
     * 自定义策略版本数
     */
    public static final int POLICY_VERSION = 5;
}
