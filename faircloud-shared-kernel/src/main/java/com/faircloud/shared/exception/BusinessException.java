package com.faircloud.shared.exception;

import com.faircloud.shared.model.StatusCode;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * 统一异常处理 业务异常处理
 *
 * @author Felix Cheng
 */
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {

    @Getter
    public StatusCode code;

    @Getter
    private final Object[] args;

    public BusinessException(StatusCode code, Object... args) {
        super(code.getMsg());
        this.code = code;
        this.args = args;
    }

    public BusinessException(StatusCode code, Throwable cause, Object... args) {
        super(code.getMsg(), cause);
        this.code = code;
        this.args = args;
    }
}
