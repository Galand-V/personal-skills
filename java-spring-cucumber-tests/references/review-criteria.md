# Java/Spring Cucumber API Review Criteria

Use this reference from `test-quality-review` to assess changed Java/Spring Cucumber test artifacts. It does not activate this skill's module generation, template copying, dependency installation, or migration workflow.

| Check | Evidence to look for |
| --- | --- |
| Gherkin to glue | Trace each changed Given/When/Then through the real glue configuration. Check feature and examples readability, undefined or ambiguous step bindings, parameter ordering and conversions, and whether `Then` verifies an outcome instead of performing another action. Keep backgrounds and hooks limited to necessary setup. |
| Request and response | Trace the method, path, parameters, headers, and body from the feature through step definitions and the HTTP client. Check DataTable-to-DTO mapping and serialization when applicable. Assert the expected status and relevant response fields for the changed behavior. Verify the assertion reads the response to the intended request, not stale scenario state. |
| Scenario isolation | Verify shared data between steps is scenario-scoped or explicitly reset; check hooks, mocks, and parallel execution where affected. Do not mistake immutable configuration or an intentionally shared, properly scoped auth cache for leaked scenario data. |
| Negative paths and mocks | Within the changed behavior, verify relevant invalid input, not-found, authorization, or downstream failures rather than demanding every status for every endpoint. When WireMock or another local stub is used, check request matching, response variants, and whether an overly broad stub lets a broken request pass. Check expected error details where the contract specifies them. |
| Spring module wiring | Where used or required, check runner discovery, tags, constructor injection, Rest Assured configuration, WireMock isolation, Allure reporting, and FedID setup. Report broken wiring, reliance on real credentials or services, and materially misleading results. Do not require generator-specific package names, reporting, or authentication in a project that intentionally uses a different setup. |

Sources: [Java/Spring Cucumber skill](../SKILL.md) (Workflow: test plan, feature and step definitions; Conventions: state management, feature format, mock format)
and [example feature](../assets/templates/resources/features/product.feature).
