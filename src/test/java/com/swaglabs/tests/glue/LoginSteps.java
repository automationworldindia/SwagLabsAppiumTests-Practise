package com.swaglabs.tests.glue;

import com.swaglabs.tests.controller.DriverManager;
import com.swaglabs.tests.controller.ReportsManager;
import com.swaglabs.tests.pages.android.LoginPage_Android;
import com.swaglabs.tests.pages.interfaces.ILoginPage;
import com.swaglabs.tests.pages.ios.LoginPage_iOS;
import com.swaglabs.tests.utils.ScenarioContext;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.When;

import java.util.Map;

public class LoginSteps {
    private AppiumDriver driver;
    private ILoginPage loginPage;
    private final ScenarioContext scenarioContext;
    private Map<String, String> dataMap;

    public LoginSteps(ScenarioContext scenarioContext) {
        try {
            this.driver = DriverManager.getDriver();
            if (driver instanceof AndroidDriver) {
                loginPage = new LoginPage_Android(driver);
            } else {
                loginPage = new LoginPage_iOS(driver);
            }
            this.scenarioContext = scenarioContext;
            this.dataMap = (Map<String, String>) this.scenarioContext.get("DATA");
            ReportsManager.attachScreenshot();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @When("User logs in with given credentials")
    public void user_logs_in_with_given_credentials() {
        loginPage.login(dataMap.get("UserName"), dataMap.get("Password"));
    }
}
