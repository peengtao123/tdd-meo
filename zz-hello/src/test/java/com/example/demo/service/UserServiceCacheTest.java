package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceCacheTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {
        // 清理缓存
        cacheManager.getCacheNames().forEach(cacheName -> {
            if (cacheManager.getCache(cacheName) != null) {
                cacheManager.getCache(cacheName).clear();
            }
        });
    }

    @Test
    void testFindById_Cacheable() {
        // 创建测试用户
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setAge(25);
        userMapper.insert(user);
        
        // 获取插入的用户ID
        List<User> allUsers = userMapper.findAll();
        User insertedUser = allUsers.stream()
            .filter(u -> "testuser".equals(u.getUsername()))
            .findFirst()
            .orElseThrow();

        // 第一次查询 - 应该从数据库读取并缓存
        User result1 = userService.findById(insertedUser.getId());
        assertNotNull(result1);
        assertEquals("testuser", result1.getUsername());

        // 第二次查询 - 应该从缓存读取
        User result2 = userService.findById(insertedUser.getId());
        assertNotNull(result2);
        assertEquals("testuser", result2.getUsername());
        
        // 验证是同一个对象（来自缓存）
        assertSame(result1, result2);
        
        // 清理测试数据
        userMapper.delete(insertedUser.getId());
    }

    @Test
    void testFindAll_Cacheable() {
        // 第一次查询 - 应该从数据库读取并缓存
        List<User> results1 = userService.findAll();
        assertNotNull(results1);
        int initialSize = results1.size();

        // 第二次查询 - 应该从缓存读取
        List<User> results2 = userService.findAll();
        assertNotNull(results2);
        assertEquals(initialSize, results2.size());
        
        // 验证是同一个列表（来自缓存）
        assertSame(results1, results2);
    }

    @Test
    void testInsert_CacheEvict() {
        // 先查询所有用户，建立缓存
        List<User> beforeInsert = userService.findAll();
        int beforeSize = beforeInsert.size();
        
        // 插入新用户
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("new@example.com");
        newUser.setAge(28);
        userService.insert(newUser);

        // 再次查询 - 缓存应该被清除，返回新数据
        List<User> afterInsert = userService.findAll();
        assertNotNull(afterInsert);
        assertEquals(beforeSize + 1, afterInsert.size());
        
        // 清理测试数据
        List<User> allUsers = userMapper.findAll();
        User userToDelete = allUsers.stream()
            .filter(u -> "newuser".equals(u.getUsername()))
            .findFirst()
            .orElse(null);
        if (userToDelete != null) {
            userMapper.delete(userToDelete.getId());
        }
    }

    @Test
    void testUpdate_CachePutAndEvict() {
        // 创建测试用户
        User user = new User();
        user.setUsername("original");
        user.setEmail("original@example.com");
        user.setAge(25);
        userMapper.insert(user);
        
        // 获取插入的用户ID
        List<User> allUsers = userMapper.findAll();
        User insertedUser = allUsers.stream()
            .filter(u -> "original".equals(u.getUsername()))
            .findFirst()
            .orElseThrow();

        // 第一次查询 - 建立缓存
        User original = userService.findById(insertedUser.getId());
        assertNotNull(original);
        assertEquals("original", original.getUsername());

        // 更新用户
        insertedUser.setUsername("updated");
        userService.update(insertedUser);

        // 再次查询 - 应该返回更新后的数据
        User updated = userService.findById(insertedUser.getId());
        assertNotNull(updated);
        assertEquals("updated", updated.getUsername());
        
        // allUsers缓存应该被清除
        List<User> allUsersAfter = userService.findAll();
        assertTrue(allUsersAfter.stream().anyMatch(u -> "updated".equals(u.getUsername())));
        
        // 清理测试数据
        userMapper.delete(insertedUser.getId());
    }

    @Test
    void testDelete_CacheEvict() {
        // 创建测试用户
        User user = new User();
        user.setUsername("todelete");
        user.setEmail("delete@example.com");
        user.setAge(25);
        userMapper.insert(user);
        
        // 获取插入的用户ID
        List<User> allUsers = userMapper.findAll();
        User insertedUser = allUsers.stream()
            .filter(u -> "todelete".equals(u.getUsername()))
            .findFirst()
            .orElseThrow();

        // 第一次查询 - 建立缓存
        User found = userService.findById(insertedUser.getId());
        assertNotNull(found);

        // 删除用户
        userService.delete(insertedUser.getId());

        // 再次查询 - 缓存应该被清除，返回null
        User afterDelete = userService.findById(insertedUser.getId());
        assertNull(afterDelete);
        
        // allUsers缓存也应该被清除
        List<User> allUsersAfter = userService.findAll();
        assertFalse(allUsersAfter.stream().anyMatch(u -> u.getId().equals(insertedUser.getId())));
    }
}
