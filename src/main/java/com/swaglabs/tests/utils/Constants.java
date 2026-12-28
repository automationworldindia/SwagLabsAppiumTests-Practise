package com.swaglabs.tests.utils;

import static com.swaglabs.tests.utils.PropertyUtils.Config;

public interface Constants {
    public static final String ANDROID_PKG_NAME = Config.getProperty("apk.app.package");
    public static final String ANDROID_ACTIVIY = Config.getProperty("apk.app.activity");
    public static final String ANDROID_APP = Config.getProperty("apk.app.file");

    public static final String IOS_BUNDLEID = Config.getProperty("app.bundle.id");
    public static final String IOS_APP = Config.getProperty("app.file");

    public static final String APPIUM_JS_PATH = Config.getProperty("appium.js.path");
    public static final String APPIUM_NODE_PATH = Config.getProperty("appium.node.path");
    public static final String APPIUM_SERVER_ADDRESS = Config.getProperty("appium.server.address");

    public static final String TEST_DATA = Config.getProperty("test.data.file");

    public static final int MAX_IMPLICIT_TIMEOUT = 5;
    public static final int MAX_DYNAMIC_TIMEOUT = 2;
    public static final int POLLING_TIME = 1;

    public static final Boolean REMOTE_ENABLE = Boolean.parseBoolean(Config.getProperty("remote.enable"));
    public static final String REMOTE_USERNAME = getSystemOrConfigProperties("remote.username");
    public static final String REMOTE_ACCESSKEY = getSystemOrConfigProperties("remote.accessKey");
    public static final String REMOTE_URL = Config.getProperty("remote.url");

    private static String getSystemOrConfigProperties(String key) {
        String value = System.getProperty(key);
        return (value == null) ? Config.getProperty(key).trim() : value.trim();
    }
}
