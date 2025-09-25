package com.example.ddd.config;

import com.example.ddd.domain.service.OrderDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 应用程序配置类
 */
@Configuration
public class ApplicationConfig {
    
    // 领域服务需要通过Bean定义，因为它不是由Spring自动扫描的（没有@Service注解）
    @Bean
    public OrderDomainService orderDomainService() {
        return new OrderDomainService();
    }
}