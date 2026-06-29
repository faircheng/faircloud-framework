package com.faircloud.shared.core.domain.model;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;
import com.faircloud.shared.toolkit.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;

public record Email(String email) implements ValueObject {

    public Email(String email) {
        if (StringUtils.isNotBlank(email)) {
            if (!ValidatorUtils.isEmail(email)) {
                throw new BusinessException(StatusCodeEnum.A0153);
            }
        }
        this.email = email;
    }
}
