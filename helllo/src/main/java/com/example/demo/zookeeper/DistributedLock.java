package com.example.demo.zookeeper;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

/**
 * 基于 ZooKeeper 的分布式锁实现
 */
public class DistributedLock implements Lock, Watcher {
    
    private ZooKeeper zk;
    private String lockPath;
    private String currentNode;
    private String waitNode;
    private CountDownLatch latch;
    
    private static final int SESSION_TIMEOUT = 5000;
    private static final String LOCK_ROOT = "/locks";
    
    public DistributedLock(String connectString, String lockPath) {
        this.lockPath = LOCK_ROOT + "/" + lockPath;
        try {
            this.zk = new ZooKeeper(connectString, SESSION_TIMEOUT, this);
            // 确保根节点存在
            ensureRootNode();
        } catch (IOException e) {
            throw new RuntimeException("Failed to connect to ZooKeeper", e);
        }
    }
    
    /**
     * 确保锁的根节点存在
     */
    private void ensureRootNode() {
        try {
            Stat stat = zk.exists(LOCK_ROOT, false);
            if (stat == null) {
                zk.create(LOCK_ROOT, new byte[0], ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
            }
        } catch (KeeperException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to create lock root node", e);
        }
    }
    
    @Override
    public void lock() {
        if (tryLock()) {
            return;
        }
        
        // 等待获取锁
        while (true) {
            try {
                // 获取所有子节点并排序
                List<String> nodes = zk.getChildren(lockPath, false);
                Collections.sort(nodes);
                
                // 找到当前节点的位置
                int index = nodes.indexOf(getNodeName(currentNode));
                
                if (index == 0) {
                    // 当前节点是最小节点，获得锁
                    return;
                } else {
                    // 监听前一个节点
                    String previousNode = nodes.get(index - 1);
                    waitNode = previousNode;
                    
                    CountDownLatch waitLatch = new CountDownLatch(1);
                    this.latch = waitLatch;
                    
                    // 检查前一个节点是否存在，如果不存在则重新尝试
                    Stat stat = zk.exists(lockPath + "/" + previousNode, event -> {
                        if (event.getType() == Watcher.Event.EventType.NodeDeleted) {
                            waitLatch.countDown();
                        }
                    });
                    
                    if (stat == null) {
                        // 前一个节点已删除，继续循环尝试
                        continue;
                    }
                    
                    // 等待前一个节点被删除
                    waitLatch.await();
                }
            } catch (KeeperException | InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Failed to acquire lock", e);
            }
        }
    }
    
    @Override
    public boolean tryLock() {
        try {
            // 创建临时顺序节点
            currentNode = zk.create(lockPath + "/lock-", new byte[0], 
                    ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);
            
            // 获取所有子节点
            List<String> nodes = zk.getChildren(lockPath, false);
            Collections.sort(nodes);
            
            // 如果当前节点是最小节点，则获得锁
            String nodeName = getNodeName(currentNode);
            return nodes.get(0).equals(nodeName);
            
        } catch (KeeperException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to try lock", e);
        }
    }
    
    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        long timeout = unit.toMillis(time);
        long startTime = System.currentTimeMillis();
        
        if (tryLock()) {
            return true;
        }
        
        while (System.currentTimeMillis() - startTime < timeout) {
            try {
                List<String> nodes = zk.getChildren(lockPath, false);
                Collections.sort(nodes);
                
                int index = nodes.indexOf(getNodeName(currentNode));
                
                if (index == 0) {
                    return true;
                } else {
                    String previousNode = nodes.get(index - 1);
                    waitNode = previousNode;
                    
                    CountDownLatch waitLatch = new CountDownLatch(1);
                    this.latch = waitLatch;
                    
                    Stat stat = zk.exists(lockPath + "/" + previousNode, event -> {
                        if (event.getType() == Watcher.Event.EventType.NodeDeleted) {
                            waitLatch.countDown();
                        }
                    });
                    
                    if (stat == null) {
                        continue;
                    }
                    
                    long remainingTime = timeout - (System.currentTimeMillis() - startTime);
                    if (remainingTime <= 0) {
                        return false;
                    }
                    
                    boolean acquired = waitLatch.await(remainingTime, TimeUnit.MILLISECONDS);
                    if (acquired && index == 0) {
                        return true;
                    }
                }
            } catch (KeeperException e) {
                throw new RuntimeException("Failed to acquire lock with timeout", e);
            }
        }
        
        return false;
    }
    
    @Override
    public void unlock() {
        try {
            if (currentNode != null) {
                zk.delete(currentNode, -1);
                currentNode = null;
            }
        } catch (KeeperException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to release lock", e);
        }
    }
    
    @Override
    public void lockInterruptibly() throws InterruptedException {
        if (Thread.interrupted()) {
            throw new InterruptedException();
        }
        
        if (!tryLock()) {
            while (!Thread.interrupted()) {
                try {
                    List<String> nodes = zk.getChildren(lockPath, false);
                    Collections.sort(nodes);
                    
                    int index = nodes.indexOf(getNodeName(currentNode));
                    
                    if (index == 0) {
                        return;
                    } else {
                        String previousNode = nodes.get(index - 1);
                        waitNode = previousNode;
                        
                        CountDownLatch waitLatch = new CountDownLatch(1);
                        this.latch = waitLatch;
                        
                        Stat stat = zk.exists(lockPath + "/" + previousNode, event -> {
                            if (event.getType() == Watcher.Event.EventType.NodeDeleted) {
                                waitLatch.countDown();
                            }
                        });
                        
                        if (stat == null) {
                            continue;
                        }
                        
                        waitLatch.await();
                    }
                } catch (KeeperException e) {
                    throw new RuntimeException("Failed to acquire lock interruptibly", e);
                }
            }
            throw new InterruptedException();
        }
    }
    
    @Override
    public Condition newCondition() {
        throw new UnsupportedOperationException("Condition not supported");
    }
    
    /**
     * 从完整路径中提取节点名称
     */
    private String getNodeName(String fullPath) {
        return fullPath.substring(fullPath.lastIndexOf("/") + 1);
    }
    
    @Override
    public void process(WatchedEvent event) {
        // 处理会话事件
        if (event.getType() == Watcher.Event.EventType.None) {
            switch (event.getState()) {
                case SyncConnected:
                    break;
                case Expired:
                    // 会话过期，需要重新连接
                    throw new RuntimeException("ZooKeeper session expired");
            }
        }
    }
    
    /**
     * 关闭连接
     */
    public void close() {
        try {
            if (currentNode != null) {
                unlock();
            }
            if (zk != null) {
                zk.close();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
