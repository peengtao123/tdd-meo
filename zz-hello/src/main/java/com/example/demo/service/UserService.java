package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@EnableCaching
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Cacheable(value = "allUsers")
    public List<User> findAll() {
        return userMapper.findAll();
    }
    
    @Cacheable(value = "users", key = "#id")
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    @CacheEvict(value = {"users", "allUsers"}, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public void insert(User user) {
        userMapper.insert(user);
    }
    
    @CacheEvict(value = {"users", "allUsers"}, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public void update(User user) {
        userMapper.update(user);
    }
    
    @CacheEvict(value = {"users", "allUsers"}, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        userMapper.delete(id);
    }
    
    /**
     * 分页查询用户
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页结果
     */
    public PageResult<User> findByPage(int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<User> list = userMapper.findAll();
        // 获取分页信息
        PageInfo<User> pageInfo = new PageInfo<>(list);
        
        // 构建分页结果
        return new PageResult<>(
            pageInfo.getList(),
            pageInfo.getTotal(),
            pageInfo.getPageNum(),
            pageInfo.getPageSize()
        );
    }
}
