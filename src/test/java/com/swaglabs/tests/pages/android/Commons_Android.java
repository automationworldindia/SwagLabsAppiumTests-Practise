package com.swaglabs.tests.pages.android;

import com.swaglabs.tests.base.BasePage;
import com.swaglabs.tests.pages.interfaces.ICommons;
import com.swaglabs.tests.utils.AndroidGestures;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.testng.Assert;

public class Commons_Android extends BasePage implements AndroidGestures, ICommons {
    private String bannerByName = "new UiSelector().className(\"android.widget.TextView\").text(\"%s\")";

    public Commons_Android(AppiumDriver driver) {
        super(driver);
    }

    @Override
    public void validateNavigationToPage(String bannerByName) {
        By locator = AppiumBy.androidUIAutomator(
                String.format(this.bannerByName, bannerByName));
        Assert.assertTrue(isElementDisplayed(locator),
                String.format("User did not navigate to %s page.", bannerByName));
    }
}
