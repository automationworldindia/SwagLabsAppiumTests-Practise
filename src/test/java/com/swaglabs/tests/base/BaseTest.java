package com.swaglabs.tests.base;

import com.swaglabs.tests.controller.DriverManager;
import com.swaglabs.tests.controller.ReportsManager;
import com.swaglabs.tests.utils.Constants;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.testng.Reporter;
import org.testng.xml.XmlTest;

import java.time.Duration;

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

            AppiumDriver driver = DriverManager.getDriver(profile, port);
            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(Constants.MAX_IMPLICIT_TIMEOUT)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void testTeardown(Scenario scenario) {
        if (Constants.REMOTE_ENABLE)
            ReportsManager.updateSaucelabsStatus(scenario);
        if (scenario.isFailed())
            ReportsManager.attachScreenshot();
        DriverManager.killDriver();
    }
}
