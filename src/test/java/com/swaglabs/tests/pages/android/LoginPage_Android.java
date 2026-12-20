package com.swaglabs.tests.pages.android;

import com.swaglabs.tests.base.BasePage;
import com.swaglabs.tests.pages.interfaces.ILoginPage;
import com.swaglabs.tests.utils.AndroidGestures;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.testng.Assert;

public class LoginPage_Android extends BasePage implements ILoginPage, AndroidGestures {
    private By userNameField = AppiumBy.accessibilityId("test-Username");
    private By passwordField = AppiumBy.accessibilityId("test-Password");
    private By loginBtn = AppiumBy.accessibilityId("test-LOGIN");
    private By errorMsg = AppiumBy.xpath("//android.view.ViewGroup[@content-desc='test-Error message']//android.widget.TextView");

    private AppiumDriver driver;

    public LoginPage_Android(AppiumDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Override
    public void login(String username, String password) {
        Assert.assertTrue(isElementDisplayed(userNameField), "Username field is not displayed");
        enterText(userNameField, username);
        Assert.assertTrue(isElementDisplayed(passwordField), "Password field is not displayed");
        enterText(passwordField, password);
        Assert.assertTrue(isElementDisplayed(loginBtn), "Login button is not displayed");
        clickGestureByCoords(driver, loginBtn);
    }

    @Override
    public void validateErrorMessage(String expectedMsg) {
        Assert.assertTrue(isElementDisplayed(errorMsg, 5), "No error message found.");
        String actualMsg = getElementAttribute(errorMsg, "text");
        Assert.assertTrue(actualMsg.trim().equals(expectedMsg),
                String.format("Error message does not match. Expected: %s. Actual: %s.", expectedMsg, actualMsg));
    }

    @Override
    public void validateNoErrorMessageDisplayed() {
        Assert.assertFalse(isElementDisplayed(errorMsg, 2), "Error message found during login.");
    }
}
