package com.swaglabs.tests.listeners;

import com.swaglabs.tests.utils.JsonUtils;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Parameter;
import io.qameta.allure.model.TestResult;
import io.qameta.allure.util.ResultsUtils;
import org.testng.Reporter;
import org.testng.xml.XmlTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Makes each Allure result unique per device, e.g. "... [Android - Pixel 7]".
 * Runs on the scenario's own thread, so the ThreadLocal device profile is the right one.
 */
public class DeviceAllureListener implements TestLifecycleListener {
    /**
     * Enriches the completed Allure test result with the device profile associated with the
     * current TestNG execution. The profile is used to qualify the result name, derive a
     * device-specific history ID, and append platform and device parameters so parallel device
     * runs remain distinguishable in Allure reports.
     *
     * @param result Allure result being finalized before the test lifecycle stops
     */
    @Override
    public void beforeTestStop(TestResult result) {
        XmlTest xmlTest = Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest();
        String profile = xmlTest.getParameter("profile");

        String platform = fetchDeviceProfileValue(profile, "platform.name").toUpperCase();
        String device = fetchDeviceProfileValue(profile, "device.name").replace('_', ' ');
        String label = platform + " - " + device;

        result.setName(result.getName() + " [" + label + "]");

        // Allure groups results by historyId (not by name). The Cucumber adapter builds it from
        // feature path + line only, so both devices would otherwise look like retries of one test.
        result.setHistoryId(ResultsUtils.md5(result.getHistoryId() + ":" + label));

        // Copy first: the adapter can supply an immutable empty list
        List<Parameter> parameters = new ArrayList<>(result.getParameters());
        parameters.add(ResultsUtils.createParameter("Platform", platform));
        parameters.add(ResultsUtils.createParameter("Device", device));
        result.setParameters(parameters);
    }

    /**
     * Resolves a required value from the named device profile and converts it to text.
     *
     * @param profile device profile identifier configured for the current TestNG test
     * @param key     property path to retrieve from the profile
     * @return the profile property's string representation
     * @throws NullPointerException if the profile property is missing or has a null value
     */
    private static String fetchDeviceProfileValue(String profile, String key) {
        return Objects.requireNonNull(JsonUtils.getDeviceProfileValue(profile, key),
                "Missing '" + key + "' in device profile " + profile).toString();
    }
}
