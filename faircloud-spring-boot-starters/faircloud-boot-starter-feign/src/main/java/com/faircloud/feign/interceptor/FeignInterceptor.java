package com.faircloud.feign.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

/**
 * feign interceptor token 传递
 *
 * @author Felix Cheng
 */
@Slf4j
public class FeignInterceptor implements RequestInterceptor {

    /**
     * 认证请求头名称
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Override
    public void apply(RequestTemplate template) {
        HttpServletRequest httpServletRequest = getHttpServletRequest();
        if (httpServletRequest != null) {
            String authorization = httpServletRequest.getHeader(AUTHORIZATION_HEADER);
            if (StringUtils.hasLength(authorization)) {
                template.header(AUTHORIZATION_HEADER, authorization);
            }
        }
    }

    private HttpServletRequest getHttpServletRequest() {
        try {
            return ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
        } catch (Exception e) {
            return null;
        }
    }
}
