package com.example.demo.zookeeper;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ZooKeeper 分布式锁使用示例
 */
public class DistributedLockExample {
    
    private static final String ZK_CONNECT_STRING = "localhost:2181";
    private static final int THREAD_COUNT = 10;
    
    /**
     * 模拟共享资源
     */
    static class SharedResource {
        private int count = 0;
        
        public void increment() {
            count++;
        }
        
        public int getCount() {
            return count;
        }
    }
    
    /**
     * 使用分布式锁的任务
     */
    static class LockTask implements Runnable {
        private final DistributedLock lock;
        private final SharedResource resource;
        private final String taskName;
        
        public LockTask(DistributedLock lock, SharedResource resource, String taskName) {
            this.lock = lock;
            this.resource = resource;
            this.taskName = taskName;
        }
        
        @Override
        public void run() {
            System.out.println(taskName + " 尝试获取锁...");
            lock.lock();
            try {
                System.out.println(taskName + " 获得锁，执行临界区代码");
                // 模拟业务操作
                Thread.sleep(100);
                resource.increment();
                System.out.println(taskName + " 完成操作，当前计数: " + resource.getCount());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
                System.out.println(taskName + " 释放锁");
            }
        }
    }
    
    /**
     * 基本使用示例
     */
    public static void basicUsageExample() {
        System.out.println("=== 基本使用示例 ===");
        
        DistributedLock lock = new DistributedLock(ZK_CONNECT_STRING, "my-lock");
        SharedResource resource = new SharedResource();
        
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(THREAD_COUNT);
        
        // 创建多个线程竞争锁
        for (int i = 0; i < THREAD_COUNT; i++) {
            String taskName = "Thread-" + i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // 等待所有线程准备就绪
                    
                    DistributedLock taskLock = new DistributedLock(ZK_CONNECT_STRING, "my-lock");
                    LockTask task = new LockTask(taskLock, resource, taskName);
                    task.run();
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }
        
        // 启动所有线程
        startLatch.countDown();
        
        try {
            // 等待所有任务完成
            endLatch.await(30, TimeUnit.SECONDS);
            System.out.println("最终计数: " + resource.getCount());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 带超时的锁使用示例
     */
    public static void timeoutLockExample() {
        System.out.println("\n=== 带超时的锁使用示例 ===");
        
        DistributedLock lock = new DistributedLock(ZK_CONNECT_STRING, "timeout-lock");
        
        try {
            System.out.println("尝试获取锁（超时5秒）...");
            boolean acquired = lock.tryLock(5, TimeUnit.SECONDS);
            
            if (acquired) {
                try {
                    System.out.println("成功获得锁，执行业务逻辑...");
                    Thread.sleep(2000); // 模拟业务处理
                } finally {
                    lock.unlock();
                    System.out.println("锁已释放");
                }
            } else {
                System.out.println("获取锁超时，执行降级逻辑");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.close();
        }
    }
    
    /**
     * 可中断的锁使用示例
     */
    public static void interruptibleLockExample() {
        System.out.println("\n=== 可中断的锁使用示例 ===");
        
        DistributedLock lock = new DistributedLock(ZK_CONNECT_STRING, "interruptible-lock");
        
        Thread worker = new Thread(() -> {
            try {
                System.out.println("尝试获取锁（可中断）...");
                lock.lockInterruptibly();
                try {
                    System.out.println("获得锁，执行长时间任务...");
                    Thread.sleep(10000); // 模拟长时间任务
                } finally {
                    lock.unlock();
                    System.out.println("锁已释放");
                }
            } catch (InterruptedException e) {
                System.out.println("线程被中断，退出等待");
                Thread.currentThread().interrupt();
            }
        });
        
        worker.start();
        
        // 模拟主线程在3秒后中断工作线程
        try {
            Thread.sleep(3000);
            worker.interrupt();
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 实际业务场景示例：库存扣减
     */
    static class InventoryService {
        private int stock = 100;
        private final DistributedLock lock;
        
        public InventoryService(String lockPath) {
            this.lock = new DistributedLock(ZK_CONNECT_STRING, lockPath);
        }
        
        public boolean deductStock(int quantity) {
            lock.lock();
            try {
                if (stock >= quantity) {
                    // 模拟数据库操作延迟
                    Thread.sleep(50);
                    stock -= quantity;
                    System.out.println(Thread.currentThread().getName() + 
                            " 扣减库存成功，剩余库存: " + stock);
                    return true;
                } else {
                    System.out.println(Thread.currentThread().getName() + 
                            " 库存不足，当前库存: " + stock);
                    return false;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            } finally {
                lock.unlock();
            }
        }
        
        public int getStock() {
            return stock;
        }
        
        public void close() {
            lock.close();
        }
    }
    
    public static void inventoryExample() {
        System.out.println("\n=== 库存扣减示例 ===");
        
        InventoryService inventoryService = new InventoryService("inventory-lock");
        ExecutorService executor = Executors.newFixedThreadPool(5);
        CountDownLatch latch = new CountDownLatch(5);
        
        // 模拟5个用户同时购买
        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                try {
                    boolean success = inventoryService.deductStock(10);
                    System.out.println(Thread.currentThread().getName() + 
                            " 购买结果: " + (success ? "成功" : "失败"));
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            latch.await(30, TimeUnit.SECONDS);
            System.out.println("最终库存: " + inventoryService.getStock());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdown();
            inventoryService.close();
        }
    }
    
    public static void main(String[] args) {
        // 注意：运行这些示例需要本地有运行的 ZooKeeper 服务
        
        System.out.println("ZooKeeper 分布式锁使用示例");
        System.out.println("请确保 ZooKeeper 服务正在运行在 localhost:2181\n");
        
        // 取消注释以运行不同的示例
        // basicUsageExample();
        // timeoutLockExample();
        // interruptibleLockExample();
        // inventoryExample();
        
        System.out.println("\n提示：以上示例需要实际的 ZooKeeper 连接才能运行");
    }
}
