package com.swaglabs.tests.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

public interface JsonUtils {
    public static Object getDeviceProfileValue(String fileName, String key) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String filePath = "src/test/resources/device-profiles/" + fileName;
            // Read the JSON file into a JsonNode tree
            JsonNode rootNode = mapper.readTree(new File(filePath));

            // Handle nested keys using dot notation (e.g., "platform.name")
            JsonNode valueNode = rootNode;
            String[] keys = key.split("\\.");

            for (String k : keys) {
                valueNode = valueNode.get(k);
                if (valueNode == null) {
                    return null;
                }
            }

            return mapper.treeToValue(valueNode, Object.class);
        } catch (IOException e) {
            return null;
        }
    }
}
