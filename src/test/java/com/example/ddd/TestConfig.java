package com.example.ddd;

import org.mockito.Mockito;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

@TestConfiguration
public class TestConfig {
    
    @Bean
    @Primary
    public RedissonClient mockRedissonClient() {
        RedissonClient mockClient = Mockito.mock(RedissonClient.class);
        
        // 模拟锁的行为
        RLock mockLock = Mockito.mock(RLock.class);
        
        try {
            Mockito.when(mockLock.tryLock(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(TimeUnit.class))).thenReturn(true);
        } catch (InterruptedException e) {
            // 处理模拟过程中的异常
            Thread.currentThread().interrupt();
        }
        
        try {
            Mockito.doNothing().when(mockLock).unlock();
        } catch (Exception e) {
            // 处理模拟过程中的异常
        }
        
        Mockito.when(mockClient.getLock(Mockito.anyString())).thenReturn(mockLock);
        
        return mockClient;
    }
}