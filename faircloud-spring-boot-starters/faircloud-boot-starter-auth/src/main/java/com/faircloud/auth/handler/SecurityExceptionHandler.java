package com.faircloud.auth.handler;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.model.Response;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Spring Security 异常处理器，由 auth starter 注册
 *
 * @author Felix Cheng
 */
@Hidden
@Slf4j
@RestControllerAdvice
public class SecurityExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Response<Void> authenticationException(AuthenticationException e) {
        log.info("用户没有登录:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.A0220);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Response<Void> accessDeniedException(AccessDeniedException e) {
        log.info("无权限访问当前资源:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.A0301);
    }
}
