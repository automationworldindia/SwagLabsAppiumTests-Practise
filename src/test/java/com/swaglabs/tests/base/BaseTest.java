package com.swaglabs.tests.base;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class BaseTest {
    @Before
    public void testSetup() {
        System.out.println("In Test Setup");
    }

    @After
    public void testTeardown() {
        System.out.println("In Test Teardown");
    }
}
