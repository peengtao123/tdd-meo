package com.tdd.meo;

import com.tdd.meo.mapper.UserMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @RequestMapping("/get")
    public User getUser() {
        List<User> userList = userMapper.selectList(null);
        if (!userList.isEmpty()) {
            return userList.get(0);
        }
        return userMapper.selectById(1);
    }
}
