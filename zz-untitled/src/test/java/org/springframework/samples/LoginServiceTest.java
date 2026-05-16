package org.springframework.samples;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.config.TestConfig;
import org.springframework.samples.service.LoginService;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.AssertJUnit.assertNotNull;

@ContextConfiguration(classes = TestConfig.class)
public class LoginServiceTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private LoginService loginService;

    @Test
    public void testLogin_Success() throws LoginException {
        User user = loginService.login("admin", "123456");

        assertNotNull(user);
        assertEquals(user.getUsername(), "admin");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_WrongUsername() throws LoginException {
        loginService.login("wrong", "123456");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_EmptyUsername() throws LoginException {
        loginService.login("", "123456");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_WrongPassword() throws LoginException {
        loginService.login("admin", "wrong");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_EmptyPassword() throws LoginException {
        loginService.login("admin", "");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_BothEmpty() throws LoginException {
        loginService.login("", "");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_NullUsername() throws LoginException {
        loginService.login(null, "123456");
    }

    @Test(expectedExceptions = LoginException.class)
    public void testLogin_NullPassword() throws LoginException {
        loginService.login("admin", null);
    }

    @Test
    public void testLogin_Success_ReturnsCorrectUser() throws LoginException {
        User user = loginService.login("admin", "123456");

        assertNotNull(user);
        assertEquals(user.getUsername(), "admin");
        assertEquals(user.getEmail(), "admin@example.com");
    }

    @Test
    public void testLogin_ExceptionMessage() {
        try {
            loginService.login("wrong", "wrong");
        } catch (LoginException e) {
            assertEquals(e.getMessage(), "Invalid username or password");
        }
    }
}
