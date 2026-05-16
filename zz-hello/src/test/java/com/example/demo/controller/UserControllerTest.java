package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    private MockMvc mockMvc;
    private UserService userService;

    private User testUser1;
    private User testUser2;
    private List<User> userList;

    @BeforeEach
    void setUp() {
        // 创建模拟的 UserService
        userService = mock(UserService.class);
        
        // 创建 UserController 并注入模拟的 UserService
        UserController controller = new UserController();
        controller.userService = userService;
        
        // 构建 MockMvc
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        
        // 初始化测试数据
        testUser1 = new User();
        testUser1.setId(1L);
        testUser1.setUsername("张三");
        testUser1.setEmail("zhangsan@example.com");
        testUser1.setAge(25);

        testUser2 = new User();
        testUser2.setId(2L);
        testUser2.setUsername("李四");
        testUser2.setEmail("lisi@example.com");
        testUser2.setAge(30);

        userList = Arrays.asList(testUser1, testUser2);
    }

    @Test
    void testFindAll_WhenUsersExist() throws Exception {
        // 模拟行为
        when(userService.findAll()).thenReturn(userList);

        // 执行请求并验证结果
        mockMvc.perform(get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].username").value("张三"))
                .andExpect(jsonPath("$[0].email").value("zhangsan@example.com"))
                .andExpect(jsonPath("$[0].age").value(25))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].username").value("李四"));

        // 验证方法被调用
        verify(userService, times(1)).findAll();
    }

    @Test
    void testFindAll_WhenNoUsers() throws Exception {
        // 模拟行为 - 返回空列表
        when(userService.findAll()).thenReturn(Collections.emptyList());

        // 执行请求并验证结果
        mockMvc.perform(get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));

        // 验证方法被调用
        verify(userService, times(1)).findAll();
    }

    @Test
    void testFindById_WhenUserExists() throws Exception {
        // 模拟行为
        when(userService.findById(1L)).thenReturn(testUser1);

        // 执行请求并验证结果
        mockMvc.perform(get("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("张三"))
                .andExpect(jsonPath("$.email").value("zhangsan@example.com"))
                .andExpect(jsonPath("$.age").value(25));

        // 验证方法被调用
        verify(userService, times(1)).findById(1L);
    }

    @Test
    void testFindById_WhenUserNotExists() throws Exception {
        // 模拟行为 - 用户不存在
        when(userService.findById(999L)).thenReturn(null);

        // 执行请求并验证结果
        mockMvc.perform(get("/api/users/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 验证方法被调用
        verify(userService, times(1)).findById(999L);
    }

    @Test
    void testInsert() throws Exception {
        // 执行请求并验证结果
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"username\":\"张三\",\"email\":\"zhangsan@example.com\",\"age\":25}"))
                .andExpect(status().isOk());

        // 验证方法被调用
        verify(userService, times(1)).insert(any(User.class));
    }

    @Test
    void testUpdate() throws Exception {
        // 执行请求并验证结果
        mockMvc.perform(put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"username\":\"张三\",\"email\":\"zhangsan@example.com\",\"age\":25}"))
                .andExpect(status().isOk());

        // 验证方法被调用
        verify(userService, times(1)).update(any(User.class));
    }

    @Test
    void testDelete() throws Exception {
        // 执行请求并验证结果
        mockMvc.perform(delete("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 验证方法被调用
        verify(userService, times(1)).delete(1L);
    }

    @Test
    void testDelete_MultipleUsers() throws Exception {
        // 测试删除多个用户
        mockMvc.perform(delete("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/users/2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 验证方法被调用了两次
        verify(userService, times(1)).delete(1L);
        verify(userService, times(1)).delete(2L);
    }
}
