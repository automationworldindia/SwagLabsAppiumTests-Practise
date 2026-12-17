package com.swaglabs.tests.runner;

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
                System.out.println("In Suite Setup");
        }

        @AfterTest(alwaysRun = true)
        public void suiteTeardown() {
                System.out.println("In Suite Teardown");
        }
}
