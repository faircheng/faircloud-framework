package com.faircloud.feign.spring.autoconfigure;

import com.faircloud.feign.decoder.FeignErrorDecoder;
import com.faircloud.feign.interceptor.FeignInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * open feign starter
 *
 * @author Fair Cheng
 */
@AutoConfiguration
public class FeignAutoConfiguration {

    @Bean
    public FeignInterceptor feignInterceptor() {
        return new FeignInterceptor();
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new FeignErrorDecoder();
    }
}
