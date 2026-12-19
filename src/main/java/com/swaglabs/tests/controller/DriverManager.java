package com.swaglabs.tests.controller;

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
            ((AndroidDriver)DRIVER.get()).terminateApp("io.appium.android.apis");
        else
            ((IOSDriver)DRIVER.get()).terminateApp("com.example.apple-samplecode.UICatalog");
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
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + "Android.SauceLabs.Mobile.Sample.app.2.7.1.apk");
        options.setAppPackage("com.swaglabsmobileapp");
        options.setAppActivity("com.swaglabsmobileapp.MainActivity");

        return new AndroidDriver(
                new URL("http://127.0.0.1:4725"), options);
    }

    private static AppiumDriver createIOSDriver() throws MalformedURLException {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName("iPhone 17");
        options.setPlatformVersion("27.2");
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + "iOS.Simulator.SauceLabs.Mobile.Sample.app");

        return new IOSDriver(
                new URL("http://127.0.0.1:4725"), options);
    }
}
