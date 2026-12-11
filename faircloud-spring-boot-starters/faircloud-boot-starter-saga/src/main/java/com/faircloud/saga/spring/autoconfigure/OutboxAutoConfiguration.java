package com.faircloud.saga.spring.autoconfigure;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 自动装配Starter
 *
 * @author Fair Cheng
 */
@EnableScheduling
@AutoConfiguration
public class OutboxAutoConfiguration {

}
