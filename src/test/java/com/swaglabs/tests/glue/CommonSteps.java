package com.swaglabs.tests.glue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class CommonSteps {
    @Given("System reads data from sheet {string} for {string}")
    public void system_reads_data_from_sheet_for(String sheetName, String testCaseId) {

    }

    @Then("User validates the banner {string} is displayed")
    public void user_validates_the_banner_is_displayed(String bannerName) {

    }
}
