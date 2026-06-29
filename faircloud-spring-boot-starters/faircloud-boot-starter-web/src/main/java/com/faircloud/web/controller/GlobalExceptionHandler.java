package com.faircloud.web.controller;

import com.alibaba.fastjson2.JSON;
import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;
import com.faircloud.shared.model.Response;
import com.google.common.collect.Lists;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.ResourceBundle;

/**
 * 自定义异常处理
 *
 * @author Felix Cheng
 */
@Hidden
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleException(MethodArgumentNotValidException e) {
        log.info("参数效验错误信息捕获:{}", e.getMessage(), e);
        BindingResult result = e.getBindingResult();
        List<String> errors = Lists.newArrayList();
        for (FieldError error : result.getFieldErrors()) {
            errors.add(error.getField() + ": " + error.getDefaultMessage());
        }
        for (ObjectError error : result.getGlobalErrors()) {
            errors.add(error.getObjectName() + ": " + error.getDefaultMessage());
        }
        return new Response<>(StatusCodeEnum.A0402.getCode(), JSON.toJSONString(errors), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.info("请求参数解析失败，请检查请求体（Body）是否为空或 JSON 格式是否正确:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.A0402);
    }

    /**
     * 用户没有登录
     *
     * @param e 异常
     * @return ResponseDTO
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Response<Void> authenticationException(AuthenticationException e) {
        log.info("用户没有登录:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.A0220);
    }

    /**
     * 无权限访问当前资源
     *
     * @param e 异常
     * @return ResponseDTO
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Response<Void> accessDeniedException(AccessDeniedException e) {
        log.info("无权限访问当前资源:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.A0301);
    }

    /**
     * 业务异常信息
     *
     * @param e 异常
     * @return ResponseDTO
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> businessException(BusinessException e) {
        log.info("业务处理异常:{}", e.getMessage());
        ResourceBundle bundle = ResourceBundle.getBundle("i18n/messages", LocaleContextHolder.getLocale());
        if (bundle.containsKey(e.getCode().getMsg())) {
            String msg = bundle.getString(e.getCode().getMsg());
            return new Response<>(e.getCode().getCode(), msg, null);
        }
        return new Response<>(e.getCode());
    }

    /**
     * 捕捉其他所有异常
     *
     * @param e 异常
     * @return dto
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Response<Void> globalException(Exception e) {
        log.error("服务器异常:{}", e.getMessage(), e);
        return new Response<>(StatusCodeEnum.B0001);
    }
}
