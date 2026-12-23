# Playwright UI Review Criteria

Use this reference from `test-quality-review` to assess changed Playwright test artifacts. It does not activate this skill's setup, browser automation, or test generation workflow.

| Check | Evidence to look for |
| --- | --- |
| Locator resilience | Prefer role and accessible name, then user-visible text, then test IDs, then justified CSS as a last resort. Check uniqueness and stability against markup, known component semantics, or a trusted snapshot already available. Do not claim a role/name alternative exists without evidence; a stable test ID may be justified. Flag positional or generated identifiers when they can select the wrong element or break on harmless changes. |
| Page objects and reuse | Page objects hold locators and user interactions; specs describe the journey and verify its outcomes. Prefer existing page objects, actions, and setup when they fit. Flag duplicated selectors or abstractions that hide the action the test claims to take, not harmless placement differences. |
| Runner and reporting | Keep UI scenarios in native Playwright Test and use meaningful Given/When/Then `test.step` titles. Flag adding a Cucumber runner just to get BDD phrasing in Playwright. A separate Java/Spring Cucumber API suite is compatible and is not a finding. |
| Isolation and timing | Check browser context, storage state, fixtures, data, retries, and parallel ordering. Prefer built-in action waiting and awaited, retrying assertions for observable state. Flag leakage across tests, arbitrary sleeps, or forced actions when they conceal an unmet readiness condition. |
| Observable assertions | Check what would fail if the changed user journey regressed. Assert the intended result, not only a click, a permissive selector, or the absence of an unrelated error. Look for meaningful negative and boundary cases where they are part of the changed test intent. |
| Environment and readability | Keep credentials and environment-specific data out of source, keep scenarios grouped by journey, and use existing configuration. Do not mistake localized product text used in assertions for inconsistent test naming. |

Sources: [Playwright skill](../SKILL.md) (Guidelines for test plan generation, Guidelines for testcase automation, What to avoid),
[Page Object Model](pageObjectModel.md), [Given/When/Then format](gherkinFormat.md), and [snapshot example](e2eFromSnapshot.md).
