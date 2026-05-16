package org.springframework.samples.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.samples.service.LoginService;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.Test;

import static org.testng.Assert.assertNotNull;

@ContextConfiguration(classes = TestConfig.class)
public class TestConfigTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private LoginService loginService;

    @Test
    public void testConfig_LoginServiceBeanExists() {
        assertNotNull(loginService);
    }

    @Test
    public void testConfig_LoginServiceIsCorrectType() {
        assert loginService instanceof LoginService;
    }

    @Test
    public void testConfig_ApplicationContextLoads() {
        assertNotNull(context);
    }
}
