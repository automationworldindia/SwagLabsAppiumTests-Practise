package com.swaglabs.tests.runner;

import com.swaglabs.tests.controller.AppiumServiceManager;
import com.swaglabs.tests.utils.Constants;
import com.swaglabs.tests.utils.PropertyUtils;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.qameta.allure.Allure;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.swaglabs.tests.glue",
                "com.swaglabs.tests.base"
        },
        plugin = {
                "pretty",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "html:reports/cucumber.html"
        },
        monochrome = true,
        tags = "@Login001"
)
public class TestRunner extends AbstractTestNGCucumberTests {
        static {
                // One shared Allure lifecycle, created before the parallel threads start
                Allure.getLifecycle();
        }

        @Parameters({"profile", "port"})
        @BeforeTest(alwaysRun = true)
        public void suiteSetup(@Optional String profile, @Optional Integer port) {
                if (port==null)
                        throw new IllegalArgumentException("No port passed as parameter");
                if (profile==null)
                        throw new IllegalArgumentException("No device profile passed as parameter");

                PropertyUtils.loadConfigProperties();

                if (!Constants.REMOTE_ENABLE)
                        AppiumServiceManager.startAppiumService(port);
        }

        @AfterTest(alwaysRun = true)
        public void suiteTeardown() {
                if (!Constants.REMOTE_ENABLE)
                        AppiumServiceManager.stopAppiumService();
        }
}
