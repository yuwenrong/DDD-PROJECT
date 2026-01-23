package com.example.ddd.infrastructure.lock;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 分布式锁管理器 - 基础设施层组件
 * 使用本地锁实现，简化实现，无需Redis依赖
 */
@Component
public class DistributedLockManager {

    // 本地锁映射
    private final Map<String, ReentrantLock> localLocks = new ConcurrentHashMap<>();

    public DistributedLockManager() {
        // 默认构造函数
    }

    /**
     * 获取锁
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间（本地锁忽略此参数）
     * @param timeUnit 时间单位
     * @return 是否获取到锁
     */
    public boolean lock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
        return lockLocally(lockKey, waitTime, timeUnit);
    }

    /**
     * 获取锁（无等待时间）
     * @param lockKey 锁的键
     * @param leaseTime 锁持有时间（本地锁忽略此参数）
     * @param timeUnit 时间单位
     * @return 是否获取到锁
     */
    public boolean lock(String lockKey, long leaseTime, TimeUnit timeUnit) {
        return lockLocally(lockKey, 0, timeUnit);
    }

    /**
     * 释放锁
     * @param lockKey 锁的键
     */
    public void unlock(String lockKey) {
        unlockLocally(lockKey);
    }

    /**
     * 执行加锁的操作
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间（本地锁忽略此参数）
     * @param timeUnit 时间单位
     * @param callback 加锁后执行的回调函数
     * @param <T> 回调函数返回值类型
     * @return 回调函数的返回值，如果未获取到锁则返回null
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit, LockCallback<T> callback) {
        if (lock(lockKey, waitTime, leaseTime, timeUnit)) {
            try {
                return callback.execute();
            } finally {
                unlock(lockKey);
            }
        }
        return null;
    }

    /**
     * 本地锁实现
     */
    private boolean lockLocally(String lockKey, long waitTime, TimeUnit timeUnit) {
        ReentrantLock lock = localLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        try {
            return lock.tryLock(waitTime, timeUnit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 本地锁释放
     */
    private void unlockLocally(String lockKey) {
        ReentrantLock lock = localLocks.get(lockKey);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 锁回调接口
     * @param <T> 回调返回值类型
     */
    @FunctionalInterface
    public interface LockCallback<T> {
        T execute();
    }
}