package com.swaglabs.tests.controller;

import com.swaglabs.tests.utils.Constants;
import com.swaglabs.tests.utils.JsonUtils;
import com.swaglabs.tests.utils.PlatformType;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URL;

public class DriverManager {
    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {};

    public static AppiumDriver getDriver(String profile, int port) throws MalformedURLException {
        if (DRIVER.get() == null) {
            DRIVER.set(createDriver(profile, port));
        }
        return DRIVER.get();
    }

    public static AppiumDriver getDriver() throws MalformedURLException {
        if (DRIVER.get() == null) {
            throw new IllegalStateException("Driver is not set yet");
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

    private static AppiumDriver createDriver(String profile, int port) throws MalformedURLException {
        PlatformType platformType = PlatformType.valueOf(
                JsonUtils.getDeviceProfileValue(profile, "platform.name").toString().toUpperCase()
        );
        if (platformType == PlatformType.ANDROID) {
            return createAndroidDriver(profile, port);
        } else if (platformType == PlatformType.IOS) {
            return createIOSDriver(profile, port);
        } else {
            throw new RuntimeException("Platform type not supported");
        }
    }

    private static AppiumDriver createAndroidDriver(String profile, int port) throws MalformedURLException {
        String avdName = JsonUtils.getDeviceProfileValue(profile, "device.name").toString();
        String platfromVersion = JsonUtils.getDeviceProfileValue(profile, "platform.version").toString();

        UiAutomator2Options options = new UiAutomator2Options();
        options.setAvd(avdName);
        options.setPlatformVersion(platfromVersion);
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + Constants.ANDROID_APP);
        options.setAppPackage(Constants.ANDROID_PKG_NAME);
        options.setAppActivity(Constants.ANDROID_ACTIVIY);

        return new AndroidDriver(
                new URL("http://" + Constants.APPIUM_SERVER_ADDRESS +  ":" + port), options);
    }

    private static AppiumDriver createIOSDriver(String profile, int port) throws MalformedURLException {
        String deviceName = JsonUtils.getDeviceProfileValue(
                profile, "device.name").toString();
        String platfromVersion = JsonUtils.getDeviceProfileValue(
                profile, "platform.version").toString();

        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName(deviceName);
        options.setPlatformVersion(platfromVersion);
        options.setApp(System.getProperty("user.dir") + "/src/test/resources/apps/" + Constants.IOS_APP);

        return new IOSDriver(
                new URL("http://" + Constants.APPIUM_SERVER_ADDRESS +  ":" + port), options);
    }
}
