package com.swaglabs.tests.utils;

import static com.swaglabs.tests.utils.PropertyUtils.Config;

public abstract class Constants {
    public static final String ANDROID_PKG_NAME = Config.getProperty("apk.app.package");
    public static final String ANDROID_ACTIVIY = Config.getProperty("apk.app.activity");
    public static final String ANDROID_APP = Config.getProperty("apk.app.file");

    public static final String IOS_BUNDLEID = Config.getProperty("app.bundle.id");
    public static final String IOS_APP = Config.getProperty("app.file");

    public static final String APPIUM_JS_PATH = Config.getProperty("appium.js.path");
    public static final String APPIUM_NODE_PATH = Config.getProperty("appium.node.path");
    public static final String APPIUM_SERVER_ADDRESS = Config.getProperty("appium.server.address");
    //private static final int APPIUM_PORT = Integer.parseInt(Config.getProperty("appium.port"));

    //private static final String DEVICE_PROFILE = Config.getProperty("device.profile");

    public static final String TEST_DATA = Config.getProperty("test.data.file");
}
