package com.swaglabs.tests.controller;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

import java.io.File;

public class AppiumServiceManager {
    private static ThreadLocal<AppiumDriverLocalService> service = new ThreadLocal<>();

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
                .withAppiumJS(new File("/opt/homebrew/lib/node_modules/appium/build/lib/main.js"))
                .usingDriverExecutable(new File("/opt/homebrew/bin/node"))
                .withIPAddress("127.0.0.1")
                .usingPort(port)
                .build();
    }
}
