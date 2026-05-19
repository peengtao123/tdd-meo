# ZooKeeper 分布式锁实现指南

## 概述

本文档介绍了两种基于 ZooKeeper 的分布式锁实现方式：
1. **原生 ZooKeeper API 实现** - 适合学习和理解原理
2. **Curator 框架实现** - 推荐用于生产环境

## 实现原理

### 核心机制

ZooKeeper 分布式锁基于以下特性实现：

1. **临时节点（EPHEMERAL）**：客户端断开连接后自动删除
2. **顺序节点（SEQUENTIAL）**：ZooKeeper 自动添加递增序号
3. **Watch 机制**：监听节点变化事件

### 锁获取流程

```
1. 在指定路径下创建临时顺序节点 /locks/lock-0000000001
2. 获取该路径下所有子节点并排序
3. 判断自己创建的节点是否是最小序号
   - 是：获得锁
   - 否：监听前一个节点的删除事件
4. 等待前一个节点被删除后，重新检查是否获得锁
```

### 锁释放流程

```
1. 删除自己创建的临时节点
2. 后续节点会收到 Watch 通知，竞争锁
```

## 实现方式对比

### 1. 原生 ZooKeeper API 实现

**文件位置**: `src/main/java/com/example/demo/zookeeper/DistributedLock.java`

**优点**：
- 无额外依赖
- 便于理解底层原理
- 轻量级

**缺点**：
- 需要手动处理各种边界情况
- 需要处理会话过期、网络异常等
- 代码复杂度较高

**使用示例**：

```java
// 创建锁
DistributedLock lock = new DistributedLock("localhost:2181", "my-lock");

try {
    // 获取锁（阻塞）
    lock.lock();
    
    // 执行业务逻辑
    // ...
    
} finally {
    // 释放锁
    lock.unlock();
}
```

**带超时的使用**：

```java
DistributedLock lock = new DistributedLock("localhost:2181", "my-lock");

try {
    // 尝试在5秒内获取锁
    boolean acquired = lock.tryLock(5, TimeUnit.SECONDS);
    
    if (acquired) {
        try {
            // 执行业务逻辑
        } finally {
            lock.unlock();
        }
    } else {
        // 获取锁超时，执行降级逻辑
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
} finally {
    lock.close();
}
```

### 2. Curator 框架实现（推荐）

**文件位置**: `src/main/java/com/example/demo/zookeeper/CuratorDistributedLock.java`

**优点**：
- 生产级别可靠性
- 自动处理重连、会话过期
- 简洁的 API
- 经过大规模验证

**缺点**：
- 额外的依赖
- 学习曲线稍陡

**使用示例**：

```java
// 创建锁
CuratorDistributedLock lock = new CuratorDistributedLock("localhost:2181", "my-lock");

try {
    // 获取锁
    lock.lock();
    
    // 执行业务逻辑
    // ...
    
} finally {
    // 释放锁
    lock.unlock();
}
```

**使用 Lambda 表达式**：

```java
CuratorDistributedLock lock = new CuratorDistributedLock("localhost:2181", "my-lock");

// 执行无返回值的任务
lock.executeWithLock(() -> {
    // 业务逻辑
    System.out.println("执行受保护的操作");
});

// 执行有返回值的任务
String result = lock.executeWithLock(() -> {
    // 业务逻辑
    return "处理结果";
});
```

## 实际应用场景

### 场景 1: 分布式 ID 生成器

```java
public class DistributedIdGenerator {
    private final CuratorDistributedLock lock;
    private long currentId = 0;
    
    public DistributedIdGenerator(String zkConnect) {
        this.lock = new CuratorDistributedLock(zkConnect, "id-generator");
    }
    
    public long generateId() {
        return lock.executeWithLock(() -> {
            currentId++;
            return currentId;
        });
    }
}
```

### 场景 2: 库存扣减

```java
public class InventoryService {
    private final CuratorDistributedLock lock;
    
    public InventoryService(String zkConnect) {
        this.lock = new CuratorDistributedLock(zkConnect, "inventory-lock");
    }
    
    public boolean deductStock(String productId, int quantity) {
        return lock.executeWithLock(() -> {
            // 查询当前库存
            int stock = getStockFromDatabase(productId);
            
            if (stock >= quantity) {
                // 扣减库存
                updateStock(productId, stock - quantity);
                return true;
            }
            return false;
        });
    }
}
```

### 场景 3: 分布式任务调度

```java
public class DistributedScheduler {
    private final CuratorDistributedLock lock;
    
    public DistributedScheduler(String zkConnect) {
        this.lock = new CuratorDistributedLock(zkConnect, "scheduler-leader");
    }
    
    public void start() {
        // 尝试成为 Leader
        if (lock.tryLock(1, TimeUnit.SECONDS)) {
            System.out.println("成为 Leader 节点，开始执行调度任务");
            
            // 启动定时任务
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(this::executeTasks, 0, 1, TimeUnit.MINUTES);
            
            // 注册关闭钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                scheduler.shutdown();
                lock.unlock();
            }));
        } else {
            System.out.println("已有 Leader 节点，作为 Follower 运行");
        }
    }
    
    private void executeTasks() {
        // 执行调度任务
    }
}
```

### 场景 4: 配置更新同步

```java
public class ConfigManager {
    private final CuratorDistributedLock lock;
    
    public ConfigManager(String zkConnect) {
        this.lock = new CuratorDistributedLock(zkConnect, "config-update");
    }
    
    public void updateConfig(String key, String value) {
        lock.executeWithLock(() -> {
            // 更新配置
            saveConfig(key, value);
            
            // 通知其他节点刷新配置缓存
            notifyConfigChange(key);
        });
    }
}
```

## 最佳实践

### 1. 锁粒度控制

```java
// ❌ 错误：锁粒度过粗
public void processOrder(com.tdd.meo.BusinessApplication.Order order) {
    globalLock.lock();  // 锁定所有订单处理
    try {
        // 处理订单
    } finally {
        globalLock.unlock();
    }
}

// ✅ 正确：细粒度锁
public void processOrder(com.tdd.meo.BusinessApplication.Order order) {
    String lockKey = "order-" + order.getId();
    DistributedLock orderLock = new CuratorDistributedLock(zkConnect, lockKey);
    
    try {
        orderLock.lock();
        // 只锁定当前订单
    } finally {
        orderLock.unlock();
    }
}
```

### 2. 设置合理的超时时间

```java
// 根据业务特点设置超时
boolean acquired = lock.tryLock(3, TimeUnit.SECONDS);

if (!acquired) {
    // 快速失败，避免长时间等待
    throw new BusinessException("系统繁忙，请稍后重试");
}
```

### 3. 确保锁释放

```java
// ✅ 始终在 finally 块中释放锁
lock.lock();
try {
    // 业务逻辑
} finally {
    lock.unlock();  // 确保即使发生异常也能释放锁
}
```

### 4. 避免死锁

```java
// ❌ 可能导致死锁
lockA.lock();
lockB.lock();  // 如果另一个线程先获取 lockB，再获取 lockA

// ✅ 按固定顺序获取锁
// 所有线程都按相同顺序获取多个锁
lock1.lock();
try {
    lock2.lock();
    try {
        // 业务逻辑
    } finally {
        lock2.unlock();
    }
} finally {
    lock1.unlock();
}
```

### 5. 监控和日志

```java
public void executeWithMonitoring(Runnable task, String lockName) {
    long startTime = System.currentTimeMillis();
    
    log.info("尝试获取锁: {}", lockName);
    lock.lock();
    
    long waitTime = System.currentTimeMillis() - startTime;
    log.info("获得锁: {}, 等待时间: {}ms", lockName, waitTime);
    
    try {
        task.run();
    } finally {
        lock.unlock();
        log.info("释放锁: {}", lockName);
    }
}
```

## 性能优化建议

### 1. 减少锁竞争

- 使用更细粒度的锁
- 缩短临界区代码执行时间
- 考虑使用读写锁（ReadWriteLock）

### 2. 批量操作

```java
// ❌ 多次获取锁
for (Item item : items) {
    lock.lock();
    try {
        process(item);
    } finally {
        lock.unlock();
    }
}

// ✅ 批量处理，一次获取锁
lock.lock();
try {
    for (Item item : items) {
        process(item);
    }
} finally {
    lock.unlock();
}
```

### 3. 本地缓存

```java
public class CachedDataService {
    private final CuratorDistributedLock lock;
    private volatile CacheData cache;
    
    public Data getData() {
        // 先读缓存
        if (cache != null && !cache.isExpired()) {
            return cache.getData();
        }
        
        // 缓存失效，获取锁更新
        lock.lock();
        try {
            // 双重检查
            if (cache == null || cache.isExpired()) {
                Data freshData = loadFromDatabase();
                cache = new CacheData(freshData);
            }
            return cache.getData();
        } finally {
            lock.unlock();
        }
    }
}
```

## 常见问题

### Q1: 如何处理会话过期？

**Curator 自动处理**：Curator 会自动重连并重建会话。

**原生实现**：需要手动监听会话状态并重新获取锁。

### Q2: 锁无法释放怎么办？

- 确保在 finally 块中调用 unlock()
- 设置锁的超时时间，避免永久持有
- 监控锁的持有时间

### Q3: 如何调试分布式锁问题？

```java
// 添加详细的日志
log.debug("线程 {} 尝试获取锁 {}", Thread.currentThread().getName(), lockPath);
log.debug("线程 {} 获得锁 {}", Thread.currentThread().getName(), lockPath);
log.debug("线程 {} 释放锁 {}", Thread.currentThread().getName(), lockPath);
```

### Q4: ZooKeeper 集群宕机怎么办？

- 部署高可用的 ZooKeeper 集群（至少 3 个节点）
- 实现降级策略
- 设置合理的超时和重试机制

## 测试建议

### 单元测试

```java
@Test
public void testDistributedLock() {
    CuratorDistributedLock lock = new CuratorDistributedLock("localhost:2181", "test-lock");
    
    lock.lock();
    try {
        // 验证锁的行为
        assertTrue(lock.isLocked());
    } finally {
        lock.unlock();
        assertFalse(lock.isLocked());
    }
}
```

### 并发测试

```java
@Test
public void testConcurrentAccess() throws Exception {
    ExecutorService executor = Executors.newFixedThreadPool(10);
    CountDownLatch latch = new CountDownLatch(10);
    AtomicInteger counter = new AtomicInteger(0);
    
    for (int i = 0; i < 10; i++) {
        executor.submit(() -> {
            lock.executeWithLock(() -> {
                counter.incrementAndGet();
            });
            latch.countDown();
        });
    }
    
    latch.await(10, TimeUnit.SECONDS);
    assertEquals(10, counter.get());
}
```

## 总结

ZooKeeper 分布式锁适用于：
- ✅ 需要强一致性的场景
- ✅ 低频的协调操作
- ✅ 对可靠性要求高的场景

不适用于：
- ❌ 高频的锁操作（性能瓶颈）
- ❌ 海量数据的并发控制
- ❌ 对延迟极其敏感的场景

**推荐**：生产环境使用 Curator 框架，它提供了更可靠和易用的 API。

核心特性
✅ 临时顺序节点：确保客户端断开后自动释放锁
✅ 公平锁：按请求顺序获取锁，避免饥饿
✅ Watch 机制：高效监听前驱节点变化
✅ 超时控制：支持带超时的锁获取