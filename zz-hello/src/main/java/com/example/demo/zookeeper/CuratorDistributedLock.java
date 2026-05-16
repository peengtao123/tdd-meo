package com.example.demo.zookeeper;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.apache.curator.retry.ExponentialBackoffRetry;

import java.util.concurrent.TimeUnit;

/**
 * 基于 Curator 的分布式锁实现（推荐用于生产环境）
 * Curator 是 Netflix 开源的 ZooKeeper 客户端封装，提供了更高级的抽象和更好的可靠性
 */
public class CuratorDistributedLock {
    
    private final CuratorFramework client;
    private final InterProcessMutex lock;
    private final String lockPath;
    
    /**
     * 构造函数
     * @param connectString ZooKeeper 连接字符串，如 "localhost:2181"
     * @param lockPath 锁路径
     */
    public CuratorDistributedLock(String connectString, String lockPath) {
        this.lockPath = "/locks/" + lockPath;
        
        // 创建 Curator 客户端
        this.client = CuratorFrameworkFactory.newClient(
            connectString,
            5000,  // session timeout
            3000,  // connection timeout
            new ExponentialBackoffRetry(1000, 3)  // 重试策略
        );
        
        // 创建分布式锁
        this.lock = new InterProcessMutex(client, this.lockPath);
        
        // 启动客户端
        this.client.start();
    }
    
    /**
     * 获取锁（阻塞直到获得锁）
     */
    public void lock() {
        try {
            lock.acquire();
        } catch (Exception e) {
            throw new RuntimeException("Failed to acquire lock", e);
        }
    }
    
    /**
     * 带超时获取锁
     * @param time 超时时间
     * @param unit 时间单位
     * @return 是否成功获得锁
     */
    public boolean tryLock(long time, TimeUnit unit) {
        try {
            return lock.acquire(time, unit);
        } catch (Exception e) {
            throw new RuntimeException("Failed to acquire lock with timeout", e);
        }
    }
    
    /**
     * 释放锁
     */
    public void unlock() {
        try {
            lock.release();
        } catch (Exception e) {
            throw new RuntimeException("Failed to release lock", e);
        }
    }
    
    /**
     * 检查当前线程是否持有锁
     * @return true 如果当前线程持有锁
     */
    public boolean isLocked() {
        return lock.isAcquiredInThisProcess();
    }
    
    /**
     * 关闭连接
     */
    public void close() {
        try {
            if (lock.isAcquiredInThisProcess()) {
                unlock();
            }
            client.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to close curator client", e);
        }
    }
    
    /**
     * 使用示例：执行需要锁保护的操作
     */
    public void executeWithLock(Runnable task) {
        lock();
        try {
            task.run();
        } finally {
            unlock();
        }
    }
    
    /**
     * 使用示例：执行需要锁保护的操作（带返回值）
     */
    public <T> T executeWithLock(java.util.function.Supplier<T> task) {
        lock();
        try {
            return task.get();
        } finally {
            unlock();
        }
    }
}
