package com.faircloud.shared.core.domain.model;

import com.faircloud.shared.enums.StatusCodeEnum;
import com.faircloud.shared.exception.BusinessException;
import com.faircloud.shared.toolkit.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;

public record MobilePhone(String mobilePhone) implements ValueObject {

    public MobilePhone(String mobilePhone) {
        if (StringUtils.isNotBlank(mobilePhone)) {
            if (!ValidatorUtils.isMobile(mobilePhone)) {
                throw new BusinessException(StatusCodeEnum.A0151);
            }
        }
        this.mobilePhone = mobilePhone;
    }
}
