package com.decathlon.cucumber.stepDefinitions.common;

import com.decathlon.cucumber.utils.ScenarioState;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.restassured.path.json.JsonPath;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

public class Common {

    private final ScenarioState state;

    public Common(ScenarioState state) {
        this.state = state;
    }

    @Then("the status code returned is {int}")
    public void verifyStatusCodeReturned(Integer status) {
        assertThat(state.get("statusCode")).isEqualTo(status);
    }

    @Then("the status code returned is {int} and error message is {string}")
    public void verifyErrorReturned(Integer status, String errorMessage) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        assertThat(state.get("statusCode")).isEqualTo(status);
        assertThat(responseBody.getString("")).contains(errorMessage);
    }

    @Then("the error description is {string}")
    public void verifyErrorReturned(String errorDescription) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        assertThat((String) responseBody.getJsonObject("error_description")).isEqualTo(errorDescription);
    }

    @Then("the response field {string} the following value")
    public void verifyResponseKeyValue(String checkType, Map<String, String> data) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        for (Map.Entry<String, String> entry : data.entrySet()) {
            String path = entry.getKey();
            String expectedValue = entry.getValue();
            String actualValue = responseBody.getString(path);

            switch (checkType) {
                case "isEqualTo":
                    assertThat(actualValue).isEqualTo(expectedValue);
                    break;
                case "contains":
                    assertThat(actualValue).contains(expectedValue);
                    break;
                case "isNotEqualTo":
                    assertThat(actualValue).isNotEqualTo(expectedValue);
                    break;
                case "notContains":
                    assertThat(actualValue).doesNotContain(expectedValue);
                    break;
                case "hasSize":
                    List<?> jsonArray = responseBody.getList(path);
                    assertThat(jsonArray).hasSize(Integer.parseInt(expectedValue));
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported check type: " + checkType);
            }
        }
    }

    @Then("the response field {string} contains all values {string}")
    public void verifyFieldContainsAllValues(String field, String expectedValues) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        List<String> actualValues = responseBody.getList(field, String.class);
        List<String> expectedList = Arrays.asList(expectedValues.split("\\s*,\\s*"));
        assertThat(actualValues).containsExactlyInAnyOrderElementsOf(expectedList);
    }

    @Then("the field {string} have this value : {string}")
    public void verifyFieldValue(String path, String value) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        assertThat(responseBody.getString(path)).isEqualTo(value);
    }

    @Then("the response is equal to {string}")
    public void verifyResponseStringEqual(String value) {
        String responseString = (String) state.get("responseString");
        assertThat(responseString).isEqualTo(value);
    }

    @Then("the response contains this values")
    public void verifyDataFromJson(List<String> data) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        for (String str : data)
            assertThat(responseBody.getString("")).contains(str);
    }

    @Then("the response does not contains these values")
    public void verifyDataNotPresentFromJson(List<String> data) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        for (String str : data)
            assertThat(responseBody.getString("")).doesNotContain(str);
    }

    @Then("the {string} and the {string} have the same values")
    public void verifyValuesFromState(String property1, String property2) {
        String value1 = state.get(property1).toString();
        String value2 = state.get(property2).toString();
        assertThat(value1).isEqualTo(value2);
    }

    @And("wait for {int} milliseconds")
    public void waitingForCompletion(int millisec) {
        try {
            System.out.println("Waiting for " + millisec + " milliseconds..");
            Thread.sleep(millisec);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Then("the response body {string} the following attributes")
    public void verifyResponseAttributes(String checkType, List<String> data) {
        JsonPath responseBody = (JsonPath) state.get("responseBody");
        for (String entry : data) {
            if (Objects.equals(checkType, "contains"))
                assertThat(responseBody.getMap("$")).containsKey(entry);
            else if (Objects.equals(checkType, "notContains"))
                assertThat(responseBody.getMap("$")).doesNotContainKey(entry);
        }
    }
}

