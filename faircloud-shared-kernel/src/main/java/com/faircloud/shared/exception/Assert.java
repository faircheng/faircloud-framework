package com.faircloud.shared.exception;

import com.faircloud.shared.model.StatusCode;
import com.faircloud.shared.enums.StatusCodeEnum;

/**
 * custom assert
 *
 * @author Felix Cheng
 */
public abstract class Assert {

    public static void isNull(Object obj, StatusCode code) {
        if (obj != null) {
            throw new BusinessException(code);
        }
    }

    public static void notNull(Object obj) {
        if (obj == null) {
            throw new BusinessException(StatusCodeEnum.A0400);
        }
    }

    public static void notNull(Object obj, StatusCode code) {
        if (obj == null) {
            throw new BusinessException(code);
        }
    }
}
