package com.swaglabs.tests.glue;

import com.swaglabs.tests.controller.DriverManager;
import com.swaglabs.tests.controller.ReportsManager;
import com.swaglabs.tests.pages.android.Commons_Android;
import com.swaglabs.tests.pages.interfaces.ICommons;
import com.swaglabs.tests.pages.ios.Commons_iOS;
import com.swaglabs.tests.utils.Constants;
import com.swaglabs.tests.utils.ScenarioContext;
import com.swaglabs.tests.utils.TestDataUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class CommonSteps {
    private AppiumDriver driver;
    private ICommons commons;
    private final ScenarioContext scenarioContext;

    public CommonSteps(ScenarioContext scenarioContext) {
        try {
            this.driver = DriverManager.getDriver();
            if (driver instanceof AndroidDriver) {
                this.commons = new Commons_Android(driver);
            } else {
                this.commons = new Commons_iOS(driver);
            }
            this.scenarioContext = scenarioContext;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Given("System reads data from sheet {string} for {string}")
    public void system_reads_data_from_sheet_for(String sheetName, String testCaseId) {
        try {
            scenarioContext.set("DATA",
                    TestDataUtils.getTestData(Constants.TEST_DATA, sheetName, testCaseId));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Then("User validates the banner {string} is displayed")
    public void user_validates_the_banner_is_displayed(String bannerName) {
        commons.validateNavigationToPage(bannerName);
        ReportsManager.attachScreenshot();
    }
}
