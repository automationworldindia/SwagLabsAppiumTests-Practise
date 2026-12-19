package com.swaglabs.tests.base;

import com.swaglabs.tests.controller.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class BaseTest {
    @Before
    public void testSetup() {
        try {
            DriverManager.getDriver();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void testTeardown() {
        DriverManager.killDriver();
    }
}
