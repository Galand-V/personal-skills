---
name: java-spring-cucumber-tests
description: create a Spring Boot Cucumber module from controllers and services, with automated baseline test cases following testing good practices and optional mocks. This module will integrate Allure Report. This Skill can also be used to migrate a legacy test framework into a native cucumber module.
license: Apache-2.0
metadata:
  owner: quality-sig
  version: "1.0.0"
  last-updated: "2026-07-21"
---

# Cucumber + Rest Assured Module Generator

For read-only assessments, `test-quality-review` uses this skill's [Java/Spring Cucumber API review criteria](references/review-criteria.md)
without generating or migrating a test module.

## Description

This skill generates Spring Boot Cucumber tests based on Gherkin feature files and existing Spring Boot controllers and
services from the repository.
In case the Cucumber module has not been initialized, it creates a Spring Boot test suite with clean
bootstrap/configuration classes, constructor-injected utilities, allure report and WireMock mocks for local testing.

## Inputs

| Input                | Required | Description                                                     |
|----------------------|----------|-----------------------------------------------------------------|
| `source_module_path` | Yes      | Path to the module containing the Spring controllers to test    |
| `module_name`        | Yes      | Name of the generated cucumber module (e.g., `my-api-cucumber`) |
| `groupId`            | No       | Maven groupId (default: `com.decathlon.common`)                 |
| `artifactId`         | No       | Maven artifactId (default: `<module_name>`)                     |
| `java_version`       | No       | Java version (default: `25`)                                    |
| `spring_boot_version` | No      | `spring-boot-starter-parent` version (default: `4.1.0`)          |
| `cucumber_version`   | No       | Cucumber version (default: `7.21.1`)                            |
| `io.rest-assured`    | No       | Cucumber version (default: `6.0.0`)                             |
| `io.qameta.allure`   | No       | Cucumber version (default: `2.29.1`)                            |

## Outputs

```
tests/<module_name>/
├── pom.xml
├── mocks/
│   ├── docker-compose.yml
│   ├── fedid/
│   │   └── mappings/
│   │       └── token.json
│   └── <domain>/
│       └── mappings/
│           ├── <method>-<resource>.json
│           └── <method>-<resource>-<error>.json
└── src/
    └── test/
        ├── java/com/decathlon/cucumber/
        │   ├── CucumberApplication.java
        │   ├── CucumberSpringConfiguration.java
        │   ├── RunCucumberTest.java
        │   ├── config/
        │   ├── hooks/
        │   ├── domain/
        │   │   └── <domain>/
        │   │       └── <Domain>Request.java
        │   ├── dto/
        │   │   └── <domain>/
        │   │       └── <Domain>RequestDto.java
        │   ├── stepDefinitions/
        │   │   ├── auth/
        │   │   │   └── Authentication.java
        │   │   ├── common/
        │   │   │   └── Common.java
        │   │   └── <domain>/
        │   │       └── <Domain>Steps.java
        │   └── utils/
        │       ├── ApiHandler.java
        │       ├── ApplicationProperties.java
        │       ├── CampaignState.java
        │       ├── CurlLoggingFilter.java
        │       ├── DataTableTransformer.java
        │       ├── ScenarioState.java
        │       └── VariableResolver.java
        └── resources/
            ├── allure.properties
            ├── application.properties
            ├── cucumber.properties
            ├── logback-spring.xml
            └── features/
                └── <domain>.feature
```

## Conventions

### Constraints
- **Authentication**: FedID (basic-auth → bearer token) is always included
- **Reporting**: Allure is always included
- **Mocks**: WireMock stubs are always generated for local execution
- **Spring Boot parent version**: use `spring-boot-starter-parent` `4.1.0` or later. Version `4.0.7` has a known
  security vulnerability and must not be used.

### Package Structure
- Base package: `com.decathlon.cucumber`
- Step definitions: `com.decathlon.cucumber.stepDefinitions.<domain>`
- DTOs: `com.decathlon.cucumber.dto.<domain>`
- Domain classes: `com.decathlon.cucumber.domain.<domain>`
- Utils: `com.decathlon.cucumber.utils`
- Auth: `com.decathlon.cucumber.stepDefinitions.auth`
- Common steps: `com.decathlon.cucumber.stepDefinitions.common`

### Naming
- Feature files: `<domain>.feature` (lowercase, hyphen-separated if multi-word)
- Step definition classes: `<Domain>Steps.java` (PascalCase)
- DTO classes: `<Domain>RequestDto.java` (PascalCase, for POST/PUT request bodies)
- Domain classes: `<Domain>Request.java` (PascalCase, transforms DTO to JSON)
- Mock files: `<method>-<resource>.json` (lowercase, e.g., `get-products.json`, `post-product-400.json`)

### Authentication
- FedID is always configured
- `Authentication.java` retrieves bearer token in a `@Before` hook (runs once, cached in static field)
- All API calls use `Authentication.bearerToken` in the `Authorization` header
- Take the File `Authentication.java` as an exact template, do not modify it

### application.properties Generation
- Bind all generated settings under the `cucumber` prefix for Spring Boot configuration properties
- One property per API base URL detected (pattern: `cucumber.<api-name>-url=http://localhost:<port>`)
- Always include:
  ```
  cucumber.basic-auth=xxx
  cucumber.fedid-url=http://localhost:8082
  ```
- Ports allocation: use the docker compose file to determine which port to use for each API (e.g., if the API is available on localhost:8080, set `cucumber.<api-name>-url=http://localhost:8080`)

### ApplicationProperties.java Generation
- Use `@ConfigurationProperties(prefix = "cucumber")` with Lombok getters/setters
- Use `@Getter` and `@Setter` from Lombok
- Annotate with `@Component`
- Prefer one field per detected API URL plus `fedidUrl` and `basicAuth`

### ApiHandler.java Generation
- One method per endpoint detected
- Method signature: `public Response <methodName>(<parameters>)`
- Always use `RestAssuredConfig` from `CurlRestAssuredConfigFactory`
- Prefer constructor injection with `final` dependencies
- Always set headers: `authorization` (bearer), `Content-Type` (application/json), `Accept-Language` if relevant
- Use `ApplicationProperties` for base URLs and secrets

### WireMock Mock Format
```json
{
  "request": {
    "method": "<METHOD>",
    "urlPath": "<path>"
  },
  "response": {
    "status": <statusCode>,
    "jsonBody": { ... },
    "headers": {
      "Content-Type": "application/json"
    }
  },
  "priority": 0
}
```

### Step Definition Pattern

**POST endpoint with request body (DTO + DataTable):**
```java
package com.decathlon.cucumber.stepDefinitions.<domain>;

import com.decathlon.cucumber.dto.<domain>.<Domain>RequestDto;
import com.decathlon.cucumber.domain.<domain>.<Domain>Request;
import com.decathlon.cucumber.utils.ApiHandler;
import com.decathlon.cucumber.utils.ScenarioState;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.io.IOException;

public class <Domain>Steps {

    private final ApiHandler apiHandler;
    private final ScenarioState state;

    public <Domain>Steps(ApiHandler apiHandler, ScenarioState state) {
        this.apiHandler = apiHandler;
        this.state = state;
    }

    @When("I create a <resource> for store {int}")
    public void createResourceForStore(Integer storeId, <Domain>RequestDto dto) throws IOException {
        // Transform DTO to domain object (applies defaults, builds nested structure)
        <Domain>Request request = new <Domain>Request(dto);

        // Call API with JSON body
        Response response = apiHandler.post<Domain>("/v1/stores/" + storeId + "/<resource>", request.toJson());

        JsonPath responseAsJson = response.jsonPath();

        state.put("statusCode", response.statusCode());
        state.put("responseBody", responseAsJson);
    }
}
```

**Key points for POST with body:**
- The DTO is the **last parameter** in the step method signature (after path variables)
- Cucumber's `DataTableTransformer` auto-converts the DataTable to the DTO type
- The Domain class constructor takes the DTO and builds the JSON structure with defaults
- Call `request.toJson()` to serialize to JSON string for the ApiHandler



## POST Body Construction

For POST, PUT, and PATCH endpoints with request bodies, use a **3-layer pattern** to construct JSON payloads from
Cucumber DataTables:

### Layer 1 — DTO (Data Transfer Object)

Create a flat POJO in `dto/<domain>/<Domain>RequestDto.java` that maps directly to DataTable columns:

```java
package com.decathlon.cucumber.dto.<domain>;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class <Domain>RequestDto extends RequestDto {
    @NonNull
    private String requiredField;
    private String optionalField;
    // Fields match DataTable headers exactly
}
```

- Extend `RequestDto` for common fields (applicationOrigin, userId, country, language, etc.)
- Use `@NonNull` for required fields
- Field names must match DataTable column headers (case-sensitive)

### Layer 2 — Domain (Request Builder)

Create a domain class in `domain/<domain>/<Domain>Request.java` that transforms the flat DTO into the actual API JSON
structure:

```java
package com.decathlon.cucumber.domain.<domain>;

import com.decathlon.cucumber.dto.<domain>.<Domain>RequestDto;
import lombok.*;

@Getter
@Setter
public class <Domain>Request extends Request {
    private List<Item> items;

    public <Domain>Request(<Domain>RequestDto dto) {
        super(dto);  // Handles common fields with defaults

        // Transform flat DTO fields into nested structure
        Item item = Item.builder()
                .id(dto.getRequiredField())
                .option(dto.getOptionalField() != null ? dto.getOptionalField() : "DEFAULT")
                .build();

        this.items = new ArrayList<>();
        this.items.add(item);
    }

    @Getter
    @Setter
    @Builder
    private static class Item {
        private String id;
        private String option;
    }
}
```

- Extend `Request` which provides `toJson()` method via Jackson ObjectMapper
- Apply default values for optional fields
- Build nested structures (lists, objects) from flat DTO fields

### Layer 3 — Feature File with DataTable

Define body parameters in Gherkin using a DataTable:

```gherkin
@<domain>
Feature: <Domain> API

  Scenario: POST <resource> - Success
    When I create a <resource> for store 118
      | requiredField | optionalField |
      | value1        | value2        |
    Then the status code returned is 200
```

**DataTable formats:**

- **Horizontal** (single entry): headers in first row, values in second row
- **Vertical** (multiple fields): key-value pairs, one per row

### Step Definition with Typed DTO Parameter

The `DataTableTransformer` automatically converts the DataTable into the DTO:

```java
@When("I create a <resource> for store {int}")
public void createResource(Integer storeId, <Domain>RequestDto dto) throws IOException {
    <Domain>Request request = new <Domain>Request(dto);
    Response response = apiHandler.post<Domain>("/v1/stores/" + storeId + "/<resource>", request.toJson());

    state.put("statusCode", response.statusCode());
    state.put("responseBody", response.jsonPath());
}
```

**Key points:**

- Cucumber injects the DTO as the last parameter (after any path variables)
- The `DataTableTransformer` uses Jackson to map DataTable entries to the DTO type
- Call `request.toJson()` to serialize the domain object to JSON string
- Pass the JSON string to `ApiHandler` methods

## Workflow

### Step 1 - Module Generation

In case the Cucumber module has not been initialized, the skill will generate a new Spring Boot Cucumber module with the structure mentioned above. Use all files mentioned in the `templates/` folder of this skill to generate the module.

1. Create `tests/<module_name>/` with Maven structure
2. Copy fixed templates as-is (only rename package/module references where noted):
    - `templates/pom.xml` → `pom.xml`
    - `templates/resources/allure.properties` → `src/test/resources/allure.properties`
    - `templates/resources/cucumber.properties` → `src/test/resources/cucumber.properties`
    - `templates/resources/logback-spring.xml` → `src/test/resources/logback-spring.xml`
    - `templates/com/decathlon/cucumber/mocks/docker-compose.yml` → `mocks/docker-compose.yml`
    - `templates/com/decathlon/cucumber/mocks/fedid/mappings/token.json` → `mocks/fedid/mappings/token.json` (FedID auth mock)
    - `templates/com/decathlon/cucumber/utils/CucumberApplication.java` → `src/test/java/com/decathlon/cucumber/CucumberApplication.java`
    - `templates/com/decathlon/cucumber/utils/CucumberSpringConfiguration.java` → `src/test/java/com/decathlon/cucumber/CucumberSpringConfiguration.java`
    - `templates/com/decathlon/cucumber/utils/RunCucumberTest.java` → `src/test/java/com/decathlon/cucumber/RunCucumberTest.java`
    - `templates/com/decathlon/cucumber/utils/ScenarioState.java` → `src/test/java/com/decathlon/cucumber/utils/ScenarioState.java`
    - `templates/com/decathlon/cucumber/utils/CampaignState.java` → `src/test/java/com/decathlon/cucumber/utils/CampaignState.java`
    - `templates/com/decathlon/cucumber/utils/VariableResolver.java` → `src/test/java/com/decathlon/cucumber/utils/VariableResolver.java`
    - `templates/com/decathlon/cucumber/utils/CurlLoggingFilter.java` → `src/test/java/com/decathlon/cucumber/utils/CurlLoggingFilter.java`
    - `templates/com/decathlon/cucumber/utils/DataTableTransformer.java` → `src/test/java/com/decathlon/cucumber/utils/DataTableTransformer.java`
    - `templates/com/decathlon/cucumber/utils/Authentication.java` → `src/test/java/com/decathlon/cucumber/stepDefinitions/auth/Authentication.java` (package `stepDefinitions.auth`)
    - `templates/com/decathlon/cucumber/utils/Common.java` → `src/test/java/com/decathlon/cucumber/stepDefinitions/common/Common.java` (package `stepDefinitions.common`)
3. Generate dynamically from these template *patterns* (do not copy verbatim — they document the expected structure/comments to follow):
    - `templates/com/decathlon/cucumber/utils/ApplicationProperties.java` — `@ConfigurationProperties(prefix = "cucumber")` bean with one field per detected
      base URL + `fedidUrl` + `basicAuth`
    - `templates/resources/features/product.feature` → `src/test/resources/features/product.feature` (sample/reference feature)
    - `templates/resources/application.properties` — `cucumber.<api-name>-url` entries pointing to localhost (WireMock ports) + FedID config
    - `templates/com/decathlon/cucumber/utils/ApiHandler.java` — one method per endpoint using Rest Assured
    - `templates/com/decathlon/cucumber/stepDefinitions/StepDefinition.java` — pattern for `<Domain>Steps.java` (one per applicative functionality, see Step 4)
    - `templates/com/decathlon/cucumber/mocks/README.md` — naming convention for generated WireMock mapping files (see Step 4)

### Step 2 — API Detection

Scan the source module for classes annotated with `@RestController` or `@Controller` based on the given Gherkin test to automate. For each controller, extract:

- Base path from `@RequestMapping` on the class
- Endpoints from `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- Parameters: `@PathVariable`, `@RequestParam`, `@RequestBody` (with their types)
- Response types from method return types

### Step 3 — Test Plan Generation

Produce a `TEST_PLAN.md` file listing scenarios per endpoint:

- **Happy path** (200/201): valid request with expected response
- **Bad request** (400): missing/invalid parameters
- **Not found** (404): resource does not exist
- **Unauthorized** (401/403): missing or invalid token
- **Server error** (5XX): simulate server failure

### Step 4 — Feature & Step Definition Generation

For each applicative functionality, generate:

1. Create `features/<functionality>.feature` with scenarios from the test plan. Use [product.feature](assets/templates/resources/features/product.feature) for Gherkin syntax and DataTable formatting.
2. Create `stepDefinitions/<functionality>/<Functionality>Steps.java` with step implementations. Use [StepDefinition.java](assets/templates/com/decathlon/cucumber/stepDefinitions/StepDefinition.java) as a template. Implement the following:
3. **For POST/PUT/PATCH endpoints with request bodies:**
    - Create `dto/<functionality>/<Functionality>RequestDto.java` — flat POJO for DataTable mapping
    - Create `domain/<functionality>/<Functionality>Request.java` — transforms DTO to API JSON structure
    - Step definitions accept the DTO as a typed parameter (auto-converted by `DataTableTransformer`)
4. Create WireMock mock files in `mocks/<functionality>/mappings/` (one per endpoint per response status)
5. Always create `mocks/fedid/mappings/token.json` for authentication mock

## Conventions

### Package Structure
- Base package: `com.decathlon.cucumber`
- Step definitions: `com.decathlon.cucumber.stepDefinitions.<domain>`
- DTOs: `com.decathlon.cucumber.dto.<domain>`
- Domain classes: `com.decathlon.cucumber.domain.<domain>`
- Utils: `com.decathlon.cucumber.utils`
- Auth: `com.decathlon.cucumber.stepDefinitions.auth`
- Common steps: `com.decathlon.cucumber.stepDefinitions.common`

### Naming
- Feature files: `<domain>.feature` (lowercase, hyphen-separated if multi-word)
- Step definition classes: `<Domain>Steps.java` (PascalCase)
- DTO classes: `<Domain>RequestDto.java` (PascalCase, for POST/PUT request bodies)
- Domain classes: `<Domain>Request.java` (PascalCase, transforms DTO to JSON)
- Mock files: `<method>-<resource>.json` (lowercase, e.g., `get-products.json`, `post-product-400.json`)

### State Management
- Use `ScenarioState` to pass data between steps within a scenario
- Store `statusCode` (Integer) and `responseBody` (JsonPath) in state after each API call
- It can be any variable needed for the purpose of the test, but these two are mandatory for assertions

### Authentication
- FedID is always configured
- `Authentication.java` retrieves bearer token in a `@Before` hook (runs once, cached in static field)
- All API calls use `Authentication.bearerToken` in the `Authorization` header
- Take the File `Authentication.java` as an exact template, do not modify it

### application.properties Generation
- Bind all generated settings under the `cucumber` prefix for Spring Boot configuration properties
- One property per API base URL detected (pattern: `cucumber.<api-name>-url=http://localhost:<port>`)
- Always include:
  ```
  cucumber.basic-auth=xxx
  cucumber.fedid-url=http://localhost:8082
  ```
- Ports allocation: use the docker compose file to determine which port to use for each API (e.g., if the API is available on localhost:8080, set `cucumber.<api-name>-url=http://localhost:8080`)

### ApplicationProperties.java Generation
- Use `@ConfigurationProperties(prefix = "cucumber")` with Lombok getters/setters
- Use `@Getter` and `@Setter` from Lombok
- Annotate with `@Component`
- Prefer one field per detected API URL plus `fedidUrl` and `basicAuth`

### ApiHandler.java Generation
- One method per endpoint detected
- Method signature: `public Response <methodName>(<parameters>)`
- Always use `RestAssuredConfig` from `CurlRestAssuredConfigFactory`
- Prefer constructor injection with `final` dependencies
- Always set headers: `authorization` (bearer), `Content-Type` (application/json), `Accept-Language` if relevant
- Use `ApplicationProperties` for base URLs and secrets

### Feature File Format
```gherkin
@<domain>
Feature: <Domain> API

  @happy-path
  Scenario: I can get/create/modify/delete <resource>
    Given ...
    When ...
    Then the status code returned is 200

  @error
  Scenario: I cannot get/create/modify/delete <resource> <reason> - Not Found
    Given ...
    When ...
    Then the status code returned is <statusCode 4XX or 5XX>
    And the response body contains <error message>
```

### WireMock Mock Format
```json
{
  "request": {
    "method": "<METHOD>",
    "urlPath": "<path>"
  },
  "response": {
    "status": <statusCode>,
    "jsonBody": { ... },
    "headers": {
      "Content-Type": "application/json"
    }
  },
  "priority": 0
}
```

### Step Definition Pattern

**GET endpoint (simple parameters):**
```java
package com.decathlon.cucumber.stepDefinitions.<domain>;

import com.decathlon.cucumber.utils.ApiHandler;
import com.decathlon.cucumber.utils.ScenarioState;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

public class <Domain>Steps {

    private final ApiHandler apiHandler;
    private final ScenarioState state;

    public <Domain>Steps(ApiHandler apiHandler, ScenarioState state) {
        this.apiHandler = apiHandler;
        this.state = state;
    }

    @When("I can get <resource> with id {string}")
    public void iCallGetResource(String id) {
        Response response = apiHandler.getResourceById(id);
        state.put("statusCode", response.getStatusCode());
        state.put("responseBody", response.jsonPath());
    }
}
```

**POST endpoint with request body (DTO + DataTable):**
```java
package com.decathlon.cucumber.stepDefinitions.<domain>;

import com.decathlon.cucumber.dto.<domain>.<Domain>RequestDto;
import com.decathlon.cucumber.domain.<domain>.<Domain>Request;
import com.decathlon.cucumber.utils.ApiHandler;
import com.decathlon.cucumber.utils.ScenarioState;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.io.IOException;

public class <Domain>Steps {

    private final ApiHandler apiHandler;
    private final ScenarioState state;

    public <Domain>Steps(ApiHandler apiHandler, ScenarioState state) {
        this.apiHandler = apiHandler;
        this.state = state;
    }

    @When("I create a <resource> for store {int}")
    public void createResourceForStore(Integer storeId, <Domain>RequestDto dto) throws IOException {
        // Transform DTO to domain object (applies defaults, builds nested structure)
        <Domain>Request request = new <Domain>Request(dto);

        // Call API with JSON body
        Response response = apiHandler.post<Domain>("/v1/stores/" + storeId + "/<resource>", request.toJson());

        JsonPath responseAsJson = response.jsonPath();

        state.put("statusCode", response.statusCode());
        state.put("responseBody", responseAsJson);
    }
}
```

**Feature file with DataTable for POST body:**
```gherkin
@<domain>
Feature: <Domain> API

  @happy-path
  Scenario: POST <resource> - Success
    When I create a <resource> for store 118
      | requiredField | optionalField |
      | value1        | value2        |
    Then the status code returned is 200
```

**Key points for POST with body:**
- The DTO is the **last parameter** in the step method signature (after path variables)
- Cucumber's `DataTableTransformer` auto-converts the DataTable to the DTO type
- The Domain class constructor takes the DTO and builds the JSON structure with defaults
- Call `request.toJson()` to serialize to JSON string for the ApiHandler
