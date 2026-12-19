package com.swaglabs.tests.controller;

import com.swaglabs.tests.utils.Constants;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URL;

public class DriverManager {
    private static ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {};

    public static AppiumDriver getDriver() throws MalformedURLException {
        if (DRIVER.get() == null) {
            DRIVER.set(createDriver("android"));
        }
        return DRIVER.get();
    }

    public static void killDriver() {
        if (DRIVER.get() instanceof AndroidDriver)
            ((AndroidDriver)DRIVER.get()).terminateApp(Constants.ANDROID_PKG_NAME);
        else
            ((IOSDriver)DRIVER.get()).terminateApp(Constants.IOS_BUNDLEID);
        DRIVER.get().quit();
        DRIVER.remove();
    }

    private static AppiumDriver createDriver(String platformType) throws MalformedURLException {
        if (platformType.equalsIgnoreCase("android")) {
            return createAndroidDriver();
        } else if (platformType.equalsIgnoreCase("ios")) {
            return createIOSDriver();
        } else {
            throw new RuntimeException("Platform type not supported");
        }
    }

    private static AppiumDriver createAndroidDriver() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setAvd("Pixel_8");
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + Constants.ANDROID_APP);
        options.setAppPackage(Constants.ANDROID_PKG_NAME);
        options.setAppActivity(Constants.ANDROID_ACTIVIY);

        return new AndroidDriver(
                new URL("http://" + Constants.APPIUM_SERVER_ADDRESS +  ":4725"), options);
    }

    private static AppiumDriver createIOSDriver() throws MalformedURLException {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName("iPhone 17");
        options.setPlatformVersion("27.2");
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + Constants.IOS_APP);

        return new IOSDriver(
                new URL("http://" + Constants.APPIUM_SERVER_ADDRESS +  ":4725"), options);
    }
}
