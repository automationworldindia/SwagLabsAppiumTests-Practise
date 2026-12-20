package com.swaglabs.tests.glue;

import com.swaglabs.tests.controller.DriverManager;
import com.swaglabs.tests.pages.android.LoginPage_Android;
import com.swaglabs.tests.pages.interfaces.ILoginPage;
import com.swaglabs.tests.pages.ios.LoginPage_iOS;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.When;

public class LoginSteps {
    private AppiumDriver driver;
    private ILoginPage loginPage;

    public LoginSteps() {
        try {
            this.driver = DriverManager.getDriver();
            if (driver instanceof AndroidDriver) {
                loginPage = new LoginPage_Android(driver);
            } else {
                loginPage = new LoginPage_iOS(driver);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @When("User logs in with given credentials")
    public void user_logs_in_with_given_credentials() {
        loginPage.login("standard_user", "secret_sauce");
    }
}
