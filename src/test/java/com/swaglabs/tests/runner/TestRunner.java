package com.swaglabs.tests.runner;

import com.swaglabs.tests.controller.AppiumServiceManager;
import com.swaglabs.tests.utils.PropertyUtils;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.swaglabs.tests.glue",
                "com.swaglabs.tests.base"
        },
        plugin = {
                "pretty"
        },
        monochrome = true,
        tags = "@Login001"
)
public class TestRunner extends AbstractTestNGCucumberTests {
        @BeforeTest(alwaysRun = true)
        public void suiteSetup() {
                PropertyUtils.loadConfigProperties();
                AppiumServiceManager.startAppiumService(4725);
        }

        @AfterTest(alwaysRun = true)
        public void suiteTeardown() {
                AppiumServiceManager.stopAppiumService();
        }
}
