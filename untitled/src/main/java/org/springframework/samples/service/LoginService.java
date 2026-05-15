package org.springframework.samples.service;

import org.springframework.samples.LoginException;
import org.springframework.samples.User;

public class LoginService {

    public User login(String username, String password) throws LoginException {
        if ("admin".equals(username) && "123456".equals(password)) {
            return new User("admin", "admin@example.com");
        }
        throw new LoginException("Invalid username or password");
    }
}
