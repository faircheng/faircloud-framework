package com.faircloud.web.exception;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;
import com.faircloud.shared.model.Response;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/**
 * 自定义错误属性
 *
 * @author Felix Cheng
 */
@Slf4j
public class CustomErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        // 获取异常对象
        Throwable error = getError(webRequest);
        Response<Object> response = new Response<>(StatusCodeEnum.B0001);
        if (error instanceof BusinessException e) {
            response = new Response<>(e.getCode());
        }
        Map<String, Object> res = Maps.newHashMap();
        res.put("code", response.getCode());
        res.put("msg", response.getMsg());
        res.put("data", response.getData());
        return res;
    }
}
