package com.swaglabs.tests.utils;

import com.codoid.products.fillo.Connection;
import com.codoid.products.fillo.Fillo;
import com.codoid.products.fillo.Recordset;

import java.util.HashMap;
import java.util.Map;

public interface TestDataUtils {
    public static Map<String, String> getTestData(String filename, String sheetName, String testcaseId) {
        Connection conn = null;
        Recordset records = null;
        Map<String, String> data = new HashMap<>();
        try {
            Fillo fillo = new Fillo();
            conn = fillo.getConnection(System.getProperty("user.dir") + "/src/test/resources/data/" + filename);
            String query = String.format("SELECT * FROM %s WHERE TestCaseID = '%s'", sheetName, testcaseId);
            records = conn.executeQuery(query);

            if (records.next()) {
                for (String colName : records.getFieldNames()) {
                    data.put(colName.trim(), records.getField(colName).trim());
                }
            } else {
                throw new RuntimeException(
                        String.format("No records found in %s by the test case id %s", sheetName, testcaseId));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (conn != null) conn.close();
            if (records != null) records.close();
        }
        return data;
    }
}
