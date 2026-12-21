package com.swaglabs.tests.base;

import com.swaglabs.tests.controller.DriverManager;
import com.swaglabs.tests.controller.ReportsManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.testng.Reporter;
import org.testng.xml.XmlTest;

public class BaseTest {
    @Before
    public void testSetup() {
        try {
            if (Reporter.getCurrentTestResult() == null) {
                throw new IllegalStateException("No active TestNG test result for Cucumber scenario");
            }

            XmlTest xmlTest = Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest();
            String profile = xmlTest.getParameter("profile");
            int port = Integer.parseInt(xmlTest.getParameter("port"));

            DriverManager.getDriver(profile, port);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void testTeardown(Scenario scenario) {
        if (scenario.isFailed())
            ReportsManager.attachScreenshot();
        DriverManager.killDriver();
    }
}
