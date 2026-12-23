/* Template: ApiHandler.java
Generated dynamically based on detected endpoints

Pattern: one method per endpoint, using constructor injection, a final
RestAssuredConfig, and ApplicationProperties for base URLs.

Example output:

 */

 package com.decathlon.cucumber.utils;

 import com.decathlon.cucumber.stepDefinitions.auth.Authentication;
 import com.github.dzieciou.testing.curl.CurlRestAssuredConfigFactory;
 import io.restassured.RestAssured;
 import io.restassured.config.RestAssuredConfig;
 import io.restassured.response.Response;
 import org.springframework.stereotype.Component;

 @Component
 public class ApiHandler {

     private final ApplicationProperties properties;
     private final RestAssuredConfig config = CurlRestAssuredConfigFactory.createConfig();

     public ApiHandler(ApplicationProperties properties) {
         this.properties = properties;
     }

     // Generated for: GET /api/v1/products/{id}
     public Response getProductById(String id) {
         return RestAssured.given()
                 .config(config)
                 .headers("authorization", Authentication.bearerToken,
                          "Content-Type", "application/json")
                 .when().get(properties.getProductUrl() + "/api/v1/products/" + id)
                 .then().extract().response();
     }

     // Generated for: POST /api/v1/product
     public Response postProduct(String body) {
         return RestAssured.given()
                 .config(config)
                 .body(body)
                 .headers("authorization", Authentication.bearerToken,
                         "Content-Type", "application/json")
                 .when().post(properties.getProductUrl() + "/api/v1/product")
                 .then().extract().response();
     }
 }
