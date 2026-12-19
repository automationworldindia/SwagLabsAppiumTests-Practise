package com.swaglabs.tests.controller;

import com.swaglabs.tests.utils.Constants;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

import java.io.File;

public class AppiumServiceManager {
    private static final ThreadLocal<AppiumDriverLocalService> service = new ThreadLocal<>();

    private AppiumServiceManager() {}

    public static void startAppiumService(int port) {
        if (service.get() == null) {
            service.set(buildService(port));
        }
        service.get().start();
    }

    public static void stopAppiumService() {
        if (service.get() != null) {
            service.get().stop();
        }
    }

    private static AppiumDriverLocalService buildService(int port) {
        return new AppiumServiceBuilder()
                .withAppiumJS(new File(Constants.APPIUM_JS_PATH))
                .usingDriverExecutable(new File(Constants.APPIUM_NODE_PATH))
                .withIPAddress(Constants.APPIUM_SERVER_ADDRESS)
                .usingPort(port)
                .build();
    }
}
