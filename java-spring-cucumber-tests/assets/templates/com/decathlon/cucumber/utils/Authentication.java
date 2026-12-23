package com.decathlon.cucumber.stepDefinitions.auth;

import com.decathlon.cucumber.utils.ApplicationProperties;
import com.github.dzieciou.testing.curl.CurlRestAssuredConfigFactory;
import io.restassured.config.RestAssuredConfig;
import io.cucumber.java.Before;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import static org.hamcrest.Matchers.*;

public class Authentication {

    private final ApplicationProperties properties;

    public static String bearerToken;

    public Authentication(ApplicationProperties properties) {
        this.properties = properties;
    }

    RestAssuredConfig config = RestAssured.config();

    @Before
    public void getBearerToken() throws URISyntaxException, MalformedURLException {
        if (bearerToken == null) {
            URL fedidUrl = new URI(properties.getFedidUrl() + "/token").toURL();
            Response response =
                    RestAssured.given()
                            .config(config)
                            .header("authorization", "Basic " + properties.getBasicAuth())
                            .contentType(ContentType.URLENC)
                            .queryParam("scope", "openid profile")
                            .queryParam("grant_type", "client_credentials")
                            .post(fedidUrl)
                            .then()
                            .body("$", hasKey("access_token"))
                            .extract()
                            .response();
            Authentication.bearerToken = "Bearer " + response.path("access_token");
        }
    }
}

