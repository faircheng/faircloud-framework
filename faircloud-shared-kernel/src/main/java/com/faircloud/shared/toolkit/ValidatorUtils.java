package com.faircloud.shared.toolkit;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 校验器 工具类
 *
 * @author Felix Cheng
 */
public class ValidatorUtils {

    /**
     * 手机号码正则
     */
    private static final Pattern MOBILE_PATTERN = Pattern.compile("1[3-9]\\d{9}");

    /**
     * 邮箱正则
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^(.+)@(.+)$");


    /**
     * 邮箱格式校验实现
     * @param str 字符串
     * @return boolean
     */
    public static boolean isEmail(String str){
        if(StringUtils.isEmpty(str)){
            return false;
        }
        return EMAIL_PATTERN.matcher(str).matches();
    }

    /**
     * 手机号码验证实现
     * @param str 字符串
     * @return boolean
     */
    public static boolean isMobile(String str){
        if(StringUtils.isEmpty(str)){
            return false;
        }
        return MOBILE_PATTERN.matcher(str).matches();
    }
}
