package com.swaglabs.tests.utils;

import java.io.FileInputStream;
import java.util.Properties;

public interface PropertyUtils {
    public static final Properties Config = new Properties();

    public static void loadConfigProperties() {
        try {
            FileInputStream fis = new FileInputStream("./Config.properties");
            Config.load(fis);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
