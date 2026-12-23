/*
  Template: Step Definitions
 Generated dynamically per applicative functionality


 Naming: <Domain>Steps.java
 Location: src/test/java/com/decathlon/cucumber/stepDefinitions/<domain>/<Domain>Steps.java

 Example output for ProductController:

 */
package com.decathlon.cucumber.stepDefinitions.product;

import com.decathlon.cucumber.domain.product.ProductRequest;
import com.decathlon.cucumber.dto.product.ProductRequestDto;
import com.decathlon.cucumber.utils.ApiHandler;
import com.decathlon.cucumber.utils.ScenarioState;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.io.IOException;

public class ProductSteps {

    private final ApiHandler apiHandler;
    private final ScenarioState state;

    public ProductSteps(ApiHandler apiHandler, ScenarioState state) {
        this.apiHandler = apiHandler;
        this.state = state;
    }

    @When("I can get product for id {string}")
    public void getProductById(String id) {
        Response response = apiHandler.getProductById(id);
        state.put("statusCode", response.getStatusCode());
        state.put("responseBody", response.jsonPath());
        state.put("product_id", response.body().jsonPath().getString("id"));
    }

    @When("I can create a product with :")
    public void createProduct(ProductRequestDto dto) throws IOException {
        // Transform DTO to domain object (applies defaults, builds nested structure)
        ProductRequest request = new ProductRequest(dto);

        // Call API with JSON body
        Response response = apiHandler.postProduct(request.toJson());

        state.put("statusCode", response.getStatusCode());
        state.put("responseBody", response.jsonPath());
        state.put("product_id", response.body().jsonPath().getString("id"));
    }
}

