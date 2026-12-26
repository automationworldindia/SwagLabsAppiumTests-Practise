package com.swaglabs.tests.controller;

import com.swaglabs.tests.utils.Constants;
import com.swaglabs.tests.utils.JsonUtils;
import com.swaglabs.tests.utils.PlatformType;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;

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
            return Constants.REMOTE_ENABLE ? createRemoteAndroidDriver(profile) : createAndroidDriver(profile, port);
        } else if (platformType == PlatformType.IOS) {
            return Constants.REMOTE_ENABLE ? createRemoteIOSDriver(profile) : createIOSDriver(profile, port);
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

    private static AppiumDriver createRemoteAndroidDriver(String profile) throws MalformedURLException {
        //Device Capabilities
        MutableCapabilities capabilities = new MutableCapabilities();
        capabilities.setCapability("platformName",
                JsonUtils.getDeviceProfileValue(profile, "platform.name").toString());
        capabilities.setCapability("appium:platformVersion",
                JsonUtils.getDeviceProfileValue(profile, "platform.version").toString());
        capabilities.setCapability("appium:deviceName",
                JsonUtils.getDeviceProfileValue(profile, "device.name").toString());
        capabilities.setCapability("appium:automationName",
                JsonUtils.getDeviceProfileValue(profile, "automation_name").toString());
        capabilities.setCapability("appium:app",
                "storage:filename=" + Constants.ANDROID_APP);
        //Every time you run the test, clear all saved data — like login info, settings, cache — and start the app brand new.
        capabilities.setCapability("appium:noReset",
                Boolean.parseBoolean(JsonUtils.getDeviceProfileValue(profile, "automation_name").toString()));
        //Wait until an activity (screen) from the app appears.
        capabilities.setCapability("appium:appWaitActivity",
                "com.swaglabsmobileapp.*");
        //Wait up to 10 seconds for the app to open before giving up.
        capabilities.setCapability("appium:appWaitDuration", 10000);

        // Sauce options
        HashMap<String, Object> sauceOptions = new HashMap<String, Object>();
        sauceOptions.put("username", Constants.REMOTE_USERNAME);
        sauceOptions.put("accessKey", Constants.REMOTE_ACCESSKEY);
        sauceOptions.put("build", "swaglabs_automated_tests");
        sauceOptions.put("name",
                JsonUtils.getDeviceProfileValue(profile, "platform.name").toString() + "-" +
                        JsonUtils.getDeviceProfileValue(profile, "device.name").toString());
        if (JsonUtils.getDeviceProfileValue(profile, "device.type").toString().equals("real"))
            sauceOptions.put("appiumVersion", "latest");

        capabilities.setCapability("sauce:options", sauceOptions);

        AppiumDriver driver = new AndroidDriver(new URL(Constants.REMOTE_URL), capabilities);
        return driver;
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

    private static AppiumDriver createRemoteIOSDriver(String profile) throws MalformedURLException {
        //Device Capabilities
        MutableCapabilities capabilities = new MutableCapabilities();
        capabilities.setCapability("platformName",
                JsonUtils.getDeviceProfileValue(profile, "platform.name").toString());
        capabilities.setCapability("appium:platformVersion",
                JsonUtils.getDeviceProfileValue(profile, "platform.version").toString());
        capabilities.setCapability("appium:deviceName",
                JsonUtils.getDeviceProfileValue(profile, "device.name").toString());
        capabilities.setCapability("appium:automationName",
                JsonUtils.getDeviceProfileValue(profile, "automation_name").toString());
        capabilities.setCapability("appium:app",
                "storage:filename=" + Constants.IOS_APP);
        //Every time you run the test, clear all saved data — like login info, settings, cache — and start the app brand new.
        capabilities.setCapability("appium:noReset",
                Boolean.parseBoolean(JsonUtils.getDeviceProfileValue(profile, "automation_name").toString()));

        // Sauce options
        HashMap<String, Object> sauceOptions = new HashMap<String, Object>();
        sauceOptions.put("username", Constants.REMOTE_USERNAME);
        sauceOptions.put("accessKey", Constants.REMOTE_ACCESSKEY);
        sauceOptions.put("build", "swaglabs_automated_tests");
        sauceOptions.put("name",
                JsonUtils.getDeviceProfileValue(profile, "platform.name").toString() + "-" +
                        JsonUtils.getDeviceProfileValue(profile, "device.name").toString());
        if (JsonUtils.getDeviceProfileValue(profile, "device.type").toString().equals("real"))
            sauceOptions.put("appiumVersion", "latest");

        capabilities.setCapability("sauce:options", sauceOptions);

        AppiumDriver driver = new IOSDriver(new URL(Constants.REMOTE_URL), capabilities);
        return driver;
    }
}
