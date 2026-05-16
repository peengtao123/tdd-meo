package org.springframework.samples;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class LoginExceptionTest {

    @Test
    public void testLoginException_Constructor() {
        String message = "Invalid username or password";
        LoginException exception = new LoginException(message);

        assertNotNull(exception);
        assertEquals(exception.getMessage(), message);
    }

    @Test
    public void testLoginException_WithEmptyMessage() {
        LoginException exception = new LoginException("");

        assertNotNull(exception);
        assertEquals(exception.getMessage(), "");
    }

    @Test
    public void testLoginException_WithNullMessage() {
        LoginException exception = new LoginException(null);

        assertNotNull(exception);
        // Exception 的 getMessage() 在传入 null 时返回 null
    }

    @Test
    public void testLoginException_IsInstanceOfException() {
        LoginException exception = new LoginException("test");

        // 验证 LoginException 是 Exception 的子类
        assert exception instanceof Exception;
    }
}
