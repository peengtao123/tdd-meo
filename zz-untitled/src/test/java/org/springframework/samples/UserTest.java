package org.springframework.samples;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class UserTest {

    @Test
    public void testUser_Constructor() {
        User user = new User("testuser", "test@example.com");

        assertNotNull(user);
        assertEquals(user.getUsername(), "testuser");
        assertEquals(user.getEmail(), "test@example.com");
    }

    @Test
    public void testUser_GetUsername() {
        User user = new User("admin", "admin@example.com");

        assertEquals(user.getUsername(), "admin");
    }

    @Test
    public void testUser_GetEmail() {
        User user = new User("admin", "admin@example.com");

        assertEquals(user.getEmail(), "admin@example.com");
    }

    @Test
    public void testUser_WithSpecialCharacters() {
        User user = new User("user@test", "user+tag@example.co.uk");

        assertEquals(user.getUsername(), "user@test");
        assertEquals(user.getEmail(), "user+tag@example.co.uk");
    }

    @Test
    public void testUser_WithEmptyValues() {
        User user = new User("", "");

        assertEquals(user.getUsername(), "");
        assertEquals(user.getEmail(), "");
    }
}
