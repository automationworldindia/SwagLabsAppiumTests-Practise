package com.swaglabs.tests.controller;

import com.swaglabs.tests.utils.DateUtils;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.Scenario;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.net.MalformedURLException;

public class ReportsManager {
    public static void attachScreenshot()  {
        try {
            Thread.sleep(1000);
            AppiumDriver driver = DriverManager.getDriver();
            String screenshotName = DateUtils.getTimeStamp();
            attachScreenshot(driver, screenshotName);
        } catch (MalformedURLException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Attachment(value = "{screenshotName}", type = "image/png")
    private static byte[] attachScreenshot(AppiumDriver driver, String screenshotName){
        return  ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static void updateSaucelabsStatus(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                DriverManager.getDriver().executeScript("sauce:job-result=failed");
            } else {
                DriverManager.getDriver().executeScript("sauce:job-result=passed");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
