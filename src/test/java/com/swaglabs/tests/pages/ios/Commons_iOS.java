package com.swaglabs.tests.pages.ios;

import com.swaglabs.tests.base.BasePage;
import com.swaglabs.tests.pages.interfaces.ICommons;
import com.swaglabs.tests.utils.iOSGestures;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.testng.Assert;

public class Commons_iOS extends BasePage implements iOSGestures, ICommons {
    private String bannerByName = "type == \"XCUIElementTypeStaticText\" AND name == \"%s\"";

    public Commons_iOS(AppiumDriver driver) {
        super(driver);
    }

    @Override
    public void validateNavigationToPage(String bannerByName) {
        By locator = AppiumBy.iOSNsPredicateString(
                String.format(this.bannerByName, bannerByName));
        Assert.assertTrue(isElementDisplayed(locator),
                String.format("User did not navigate to %s page.", bannerByName));
    }
}
