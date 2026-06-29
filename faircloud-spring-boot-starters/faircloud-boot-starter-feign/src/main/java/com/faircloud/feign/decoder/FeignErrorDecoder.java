package com.faircloud.feign.decoder;

import com.alibaba.fastjson2.JSON;
import com.faircloud.shared.exception.BusinessException;
import com.faircloud.shared.model.StatusCode;
import feign.FeignException;
import feign.Response;
import feign.codec.ErrorDecoder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.body() == null) {
            return FeignException.errorStatus(methodKey, response);
        }
        try (InputStream is = response.body().asInputStream()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            com.faircloud.shared.model.Response rsp = JSON.parseObject(body, com.faircloud.shared.model.Response.class);
            if (response.status() == 400) {
                return new BusinessException(new StatusCode() {
                    @Override
                    public String getCode() {
                        return rsp.getCode();
                    }

                    @Override
                    public String getMsg() {
                        return rsp.getMsg();
                    }
                }, rsp.getData());
            }
        } catch (IOException e) {
            return new RuntimeException(e);
        }
        return FeignException.errorStatus(methodKey, response);
    }
}
