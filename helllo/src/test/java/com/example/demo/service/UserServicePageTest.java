package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServicePageTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        // 清理数据库中的测试数据
        try {
            List<User> allUsers = userMapper.findAll();
            for (User user : allUsers) {
                if ("testuser".equals(user.getUsername()) || 
                    user.getUsername().startsWith("pageuser")) {
                    userMapper.delete(user.getId());
                }
            }
        } catch (Exception e) {
            // 忽略删除异常
        }
    }

    @Test
    void testFindByPage_FirstPage() {
        // 获取初始数据量
        long initialCount = userMapper.count();
        
        // 插入10个测试用户
        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setUsername("pageuser" + i);
            user.setEmail("pageuser" + i + "@example.com");
            user.setAge(20 + i);
            userMapper.insert(user);
        }

        // 查询第一页，每页5条
        PageResult<User> pageResult = userService.findByPage(1, 5);
        
        assertNotNull(pageResult);
        assertEquals(5, pageResult.getList().size());
        assertEquals(initialCount + 10, pageResult.getTotal());
        assertEquals(1, pageResult.getPageNum());
        assertEquals(5, pageResult.getPageSize());
        
        // 验证返回的数据
        List<User> users = pageResult.getList();
        for (User user : users) {
            assertNotNull(user.getId());
            assertNotNull(user.getUsername());
        }
    }

    @Test
    void testFindByPage_SecondPage() {
        // 插入10个测试用户
        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setUsername("pageuser" + i);
            user.setEmail("pageuser" + i + "@example.com");
            user.setAge(20 + i);
            userMapper.insert(user);
        }

        // 查询第二页，每页5条
        PageResult<User> pageResult = userService.findByPage(2, 5);
        
        assertNotNull(pageResult);
        assertEquals(5, pageResult.getList().size());
        assertEquals(2, pageResult.getPageNum());
        assertEquals(5, pageResult.getPageSize());
    }

    @Test
    void testFindByPage_LastPage() {
        // 获取初始数据量
        long initialCount = userMapper.count();
        
        // 插入7个测试用户
        for (int i = 1; i <= 7; i++) {
            User user = new User();
            user.setUsername("pageuser" + i);
            user.setEmail("pageuser" + i + "@example.com");
            user.setAge(20 + i);
            userMapper.insert(user);
        }

        long totalCount = initialCount + 7;
        int pageSize = 5;
        int expectedPages = (int) Math.ceil((double) totalCount / pageSize);
        
        // 查询最后一页
        PageResult<User> pageResult = userService.findByPage(expectedPages, pageSize);
        
        assertNotNull(pageResult);
        assertTrue(pageResult.getList().size() > 0);
        assertTrue(pageResult.getList().size() <= pageSize);
        assertEquals(expectedPages, pageResult.getPageNum());
        assertEquals(expectedPages, pageResult.getPages());
    }

    @Test
    void testFindByPage_EmptyResult() {
        // PageHelper在reasonable=true配置下，会将超出范围的页码调整到有效范围
        // 这里验证不会抛出异常，且返回有效结果
        PageResult<User> pageResult = userService.findByPage(999999, 10);
        
        assertNotNull(pageResult);
        assertNotNull(pageResult.getList());
        // reasonable=true会将超大页码调整为最后一页
        assertTrue(pageResult.getPageNum() > 0);
        assertEquals(10, pageResult.getPageSize());
    }

    @Test
    void testFindByPage_DefaultValues() {
        // 获取初始数据量
        long initialCount = userMapper.count();
        
        // 插入15个测试用户
        for (int i = 1; i <= 15; i++) {
            User user = new User();
            user.setUsername("pageuser" + i);
            user.setEmail("pageuser" + i + "@example.com");
            user.setAge(20 + i);
            userMapper.insert(user);
        }

        long totalCount = initialCount + 15;
        int expectedPages = (int) Math.ceil((double) totalCount / 10);
        
        // 查询第一页，使用默认值
        PageResult<User> pageResult = userService.findByPage(1, 10);
        
        assertNotNull(pageResult);
        assertEquals(10, pageResult.getList().size());
        assertEquals(1, pageResult.getPageNum());
        assertEquals(10, pageResult.getPageSize());
        assertEquals(expectedPages, pageResult.getPages());
    }
}
