---
name: playwright-mcp-ui-testing
description: Use the Playwright MCP server to enable AI agents to create test plans, automate browsers, navigate pages, click elements, fill forms, take screenshots, and generate end-to-end tests directly from natural language prompts in VS Code.
license: Apache-2.0
metadata:
  owner: quality-sig
  version: 1.0.0
  last-updated: 2026-05-05
---

# E2E UI Test Automation with Playwright MCP

Use the **Playwright MCP server** (`@playwright/mcp`) to give AI agents direct control over a real browser, enabling
test generation, UI exploration, and automated interactions through natural language.

For read-only assessments, `test-quality-review` uses this skill's [Playwright UI review criteria](references/review-criteria.md)
without starting browser automation or code generation.

## Description

The [Playwright MCP server](https://github.com/microsoft/playwright-mcp) is a Model Context Protocol (MCP) server
maintained by Microsoft that exposes Playwright's browser automation capabilities as MCP tools. Once configured, AI
agents such as GitHub Copilot can navigate pages, interact with UI elements, capture screenshots, and generate
end-to-end tests, all from a natural language prompt, without requiring the user to write automation code manually.

It operates in two complementary modes:

| Mode           | How it works                                                                | Best for                                               |
|----------------|-----------------------------------------------------------------------------|--------------------------------------------------------|
| **Snapshot**   | Uses the browser's accessibility tree (structured text, no vision required) | Fast interactions, test generation, form filling       |
| **Screenshot** | Captures rendered images of the page                                        | Visual debugging, verifying layout, pixel-level checks |

## When to use this skill

Apply this skill when:

- Generating end-to-end tests for web applications using Playwright
- Automating repetitive browser interactions (form filling, navigation flows)
- Debugging a UI by letting the agent visually inspect a rendered page
- Exploring an unfamiliar web application to understand its structure and generate test plans
- Verifying that a newly developed UI feature behaves correctly in the browser
- Creating visual regression baselines (screenshots)

Do NOT use this skill when:

- Replacing unit or integration tests, Playwright MCP is for browser-level E2E automation

## Setup

> The instructions below focus on VS Code, which is the primary agent environment at Decathlon. Playwright MCP is also
> compatible with other MCP clients (Cursor, Claude Desktop, Goose, Windsurf, etc.). For installation instructions
> specific to those clients, refer to
> the [official Getting started guide](https://github.com/microsoft/playwright-mcp?tab=readme-ov-file#getting-started).

### 1. Installation

Install the package globally or as a dev dependency in your project:

```bash
# Global (recommended for VS Code agent use)
npm install -g @playwright/mcp

# Or as a dev dependency
npm install --save-dev @playwright/mcp
```

### 2. VS Code configuration

Add the MCP server to your VS Code workspace or user settings. In `.vscode/mcp.json`:

```json
{
  "servers": {
    "playwright": {
      "type": "stdio",
      "command": "npx",
      "args": [
        "@playwright/mcp@latest"
      ]
    }
  }
}
```

> **Note:** The server runs in **headed mode by default** — a visible browser window opens when the agent interacts with
> the page. This is the recommended mode for development and test generation.

For **headless mode** (no visible window, recommended for CI):

```json
{
  "servers": {
    "playwright": {
      "type": "stdio",
      "command": "npx",
      "args": [
        "@playwright/mcp@latest",
        "--headless"
      ]
    }
  }
}
```

For a **specific browser** (chromium, firefox, webkit):

```json
{
  "servers": {
    "playwright": {
      "type": "stdio",
      "command": "npx",
      "args": [
        "@playwright/mcp@latest",
        "--browser",
        "firefox"
      ]
    }
  }
}
```

### 3. Verify the connection

In VS Code, open the Copilot Chat panel in **Agent mode**. The Playwright tools should appear in the available tool
list. You can verify by asking:

> "List all available MCP tools"

## Available tools

The server exposes the following tools to the AI agent:

| Tool                       | Description                                                        |
|----------------------------|--------------------------------------------------------------------|
| `browser_navigate`         | Navigate to a URL                                                  |
| `browser_snapshot`         | Capture the accessibility tree of the current page (snapshot mode) |
| `browser_take_screenshot`  | Capture a screenshot of the current page or a specific element     |
| `browser_click`            | Click on an element identified by its accessible role or text      |
| `browser_type`             | Type text into a focused input field                               |
| `browser_fill_form`        | Fill multiple form fields at once                                  |
| `browser_hover`            | Hover over an element                                              |
| `browser_select_option`    | Select a value in a `<select>` dropdown                            |
| `browser_press_key`        | Press a keyboard shortcut or key (e.g., `Enter`, `Tab`, `Escape`)  |
| `browser_wait_for`         | Wait for text to appear or disappear, or a specified time to pass  |
| `browser_drag`             | Drag and drop an element to a target position                      |
| `browser_evaluate`         | Execute JavaScript in the browser context (use sparingly)          |
| `browser_file_upload`      | Upload one or multiple files to a file input                       |
| `browser_navigate_back`    | Go back to the previous page in the browser history                |
| `browser_network_requests` | Inspect network requests made by the page                          |
| `browser_console_messages` | Retrieve browser console logs                                      |
| `browser_close`            | Close the browser                                                  |
| `browser_resize`           | Resize the browser viewport                                        |
| `browser_handle_dialog`    | Accept or dismiss browser dialogs (alert, confirm, prompt)         |
| `browser_tabs`             | List, create, close, or select browser tabs                        |

## Guidelines for test plan generation

### 1. Headed by default

The Playwright MCP server runs in **headed mode by default**: a visible browser window opens when the agent interacts
with the page. This is the recommended mode for development and test generation.

### 2. Always use English for test plan generation

Use English for test plan generation.

### 3. Using Gherkin syntax for test plans is mandatory

When asking the agent to generate test plans, always instruct it to structure the plan using Gherkin syntax (
Given/When/Then). This format provides a clear, human-readable description of the test scenario that can be easily
understood by both technical and non-technical stakeholders.

Example for gherkin syntax in test plan generation:

```
  ScenarioName : As a user, I want to verify that the quick inventory process works well with a specific supplier and item
  
  Given I go to Smart Supply login page
  And I login to Smart Supply by default user
  And I click on Supply Process menu
  And I select supplier "Decathlon" via combobox for background
  And I select item "767767" via filter for background
  And I select industrial process "quickInventory" via filter for background
```

### 4. Negative testing

Negative testing is aimed at detecting possible crashes, errors in different situations.

Complete the test plan with negative scenarios, for example:

```
  ScenarioName : As a user, I cannot verify that the quick inventory process works well when the item does not exists 
  
  Given I go to Smart Supply login page
  And I login to Smart Supply by default user
  When I click on Supply Process menu
  And I select supplier "Decathlon" via combobox for background
  And I select item "999999" via filter for background
  And I select industrial process "quickInventory" via filter for background
  Then I should see the error message "No data available"
```

### 5. Always create a new Markdown file

Always ask the agent to create a new Markdown file for each test plan, do not generate multiple test plans in the same
file. This way, we can easily maintain and update the test plans when needed. The file created should be located in the
`specs` folder and named with the following format: `applicationName_specs.md`. For example, `supportPriceUi_specs.md`.

## Guidelines for testcase automation

### 1. Prefer snapshot mode for test generation

Snapshot mode reads the accessibility tree, which is faster, more stable, and does not require visual analysis. Use it
by default when asking the agent to generate tests or interact with forms.

```
# Good prompt
"Navigate to https://playwright.dev, take a snapshot, then generate a Playwright test that searches for 'locators' using the search bar."
```

### 2. Use screenshot mode for visual verification

When you need to verify layout, visual regressions, or elements that are not accessible via the DOM tree (e.g., canvas,
custom renderers), ask for a screenshot explicitly.

```
# Good prompt
"Navigate to https://playwright.dev and take a screenshot to verify the homepage layout."
```

### 3. Keep the browser context clean between test sessions

Each MCP session reuses the same browser context. If a test leaves the browser in a dirty state (authenticated, cookies
set), the next test may be affected. Ask the agent to close the browser or navigate to a neutral page between sessions.

### 4. Headed by default

The Playwright MCP server runs in **headed mode by default**: a visible browser window opens when the agent interacts
with the page. This is the recommended mode for development and test generation. For automated or CI runs, `--headless`
mode is available.

### 5. Scope automation to your own applications

Only automate pages you own or have explicit authorization to test. Never use Playwright MCP to scrape or interact with
external services, third-party APIs, or production systems without authorization.

### 6. Structure generated tests using the Page Object Model (POM)

Always ask the agent to generate tests following the **Page Object Model** pattern: selectors and interactions are
encapsulated in a dedicated class per page, and test files only call methods on those objects.

**Why it matters:**

- **Maintainability**: a selector change only needs to be fixed in one place, not across every test file
- **Readability**: tests read like user journeys, not DOM queries
- **Reusability**: multiple tests can share the same page interactions without duplication
- **Separation of concerns**: test intent (what) is decoupled from implementation (how)

When prompting the agent:

```
# Good prompt
"Navigate to https://playwright.dev, take a snapshot, then generate a Playwright test
using the Page Object Model pattern: create a PlaywrightHomePage class with methods
for the actions you identify, and a separate test file that uses it."
```

Expected file structure:

```
tests/
├── pages/
│   └── PlaywrightHomePage.ts   # Page Object: selectors + actions
│   └── Utils.ts                # Initialization functions, common utilities
└── scenarios/
    └── search.spec.ts          # Test file
```

The initialization function is responsible for setting up the browser context, creating page instances, and returning
the necessary objects for the test. It should be reusable across multiple tests that require the same setup.

see reference for the initialisation function : [references/initialization.md](references/initialization.md)

### 7. Prioritize ARIA roles and accessible names in Page Objects

**Always use ARIA roles and accessible names as the primary selector strategy** when they are available. This approach
prioritizes accessibility best practices and ensures your tests validate the actual user experience, as ARIA roles
describe semantic intent and won't break when internal test IDs change.

**Selector priority order:**

1. **ARIA roles and accessible names** (highest priority): `page.getByRole('button', { name: 'Submit' })`
2. **Text content**: `page.getByText('Submit')`
3. **`data-testid`** attributes (fallback): `page.getByTestId('submit-button')`
4. **CSS selectors** (lowest priority, only when above options unavailable and you can not modify the application):
   `page.locator('.submit-button')`

When building Page Objects, **inspect the application's DOM first** to identify available ARIA roles and accessible
names, then structure your locators accordingly:

**Example Page Object with ARIA roles prioritization:**

see reference here : [references/pageObjectModel.md](references/pageObjectModel.md)

**When prompting the agent:**

```
# Good prompt
"Navigate to https://example-app.com/login, take a snapshot, then generate a Page Object
that prioritizes ARIA roles and accessible names for all locators. Inspect the DOM first and use
getByRole() whenever role-based selectors are available, falling back to getByTestId() 
only when no suitable role exists."
```

**Benefits of ARIA roles prioritization:**

- **Accessibility**: Validates that elements are properly marked up for screen readers and assistive technologies
- **User-centric**: Tests reflect how real users interact with the application via accessible names and roles
- **Resilience**: ARIA semantics remain stable even when internal test IDs or CSS classes change
- **Standard compliance**: Aligns with web accessibility standards (WCAG, ARIA specifications)

### 8. Use `test.step` with Given/When/Then for readable test reports

Structure test actions inside named `test.step()` blocks following the **Given / When / Then** convention. Step titles
appear in the HTML test report and CI logs, making failures immediately understandable without reading the code.

> **Do not use Cucumber for BDD syntax.** `test.step()` provides the same human-readable Given/When/Then structure
> natively, without introducing a second test runner. See [What to avoid](#what-to-avoid) for details.

The two patterns POM and `test.step` complement each other: the Page Object encapsulates *how* to interact with the
page, while `test.step` titles describe *what* the test is doing from a business perspective.
See [Example 1](#example-1-generate-an-end-to-end-test-from-a-snapshot) for a full illustration of both patterns
combined.

A `test.step` block looks like this:

see reference here [references/gerkinFormat.md](references/gherkinFormat.md)

When prompting the agent, combine both instructions explicitly:

```
# Good prompt
"Generate the test using the Page Object Model pattern (one class per page),
prioritize ARIA roles and accessible names for all locators when available,
and structure the test file with test.step() Given/When/Then titles
so that the HTML report is human-readable."
```

### 9. Always review generated code before committing

The Playwright MCP agent generates code based on what it observes in the accessibility tree at a given moment. This code
must be treated as a **first draft**, not a finished artifact.

Before committing any generated test:

- **Run the test locally** and verify it passes (`npx playwright test`)
- **Read every selector** confirm it follows the ARIA roles and accessible names prioritization strategy and is stable (
  not based on auto-generated `id`, index-based locator, etc.)
- **Check assertions** ensure `expect()` calls reflect the actual intent, not just what happened to be true at
  generation time
- **Remove any hardcoded data** that should be parameterized (URLs, user data, environment-specific values)
- **Open a Pull Request** even for test files a peer reviewer can spot brittle selectors, missing edge cases, or logic
  that the agent misunderstood

> Generated tests that are never reviewed accumulate technical debt faster than manually written ones, because the agent
> optimizes for passing the current page state, not for long-term stability.

### 10. Always use english for code generation, test names and steps titles

The agent is trained primarily on English language data, so prompts, step titles, and any text used for selectors should
be in English to ensure the highest quality code generation and test reports for the greater people.

```typescript
  test('As a user, I can use the the search by email', async ({page}) => {
    const {homepage} = await openHomePageAndLoginByRole(page, 'user')
    await homepage.openAdvancedSearch()
    await homepage.searchByEmail('email@gmail.com')
    await homepage.verifySearchResultsDisplayed()
})
  ```

Steps titles should always be used for any actions and should also be used in English:

```typescript
  await test.step('Given I am logged in as a user', async () => {
    // ...
});
```

### 11. Use dotenv library to manage credentials and environment variables

Never hardcode sensitive information in the prompts or generated code. Use a `.env` file to store usernames, passwords,
URLs, and other configuration values, and reference them in your test code using `process.env.VARIABLE_NAME` with dotenv
library.

```typescript
import * as dotenv from 'dotenv';

dotenv.config({
    path: '.env',
    override: true,
});

const username = process.env.username!;
const password = process.env.password!;
```

### 12. One spec file per functionality or user journey

For each distinct functionality or user journey, create a separate test spec file. This keeps tests organized, makes it
easier to find and maintain tests related to specific features and allows for more focused test suites.

For example, if you are testing a retail price support UI, you might have separate spec files for authentication, price
checking, and form validation

The scenarios files are located in the `scenarios` folder and named with the following format: `functionality.spec.ts`.
For example, `authentication.spec.ts`, `priceChecking.spec.ts`, etc.

## Always check the presence of existing function or pages

Before asking the agent to generate a new Page Object class, test file or Playwright component, check if a relevant one
already exists in the codebase. If it does, ask the agent to reuse it instead of creating a new one. This promotes code
reuse, reduces duplication, and keeps the test suite maintainable.

Example 1 : If you already have a `LoginPage` class in your `pages` folder, and you want to generate a test that
requires logging, you should ask the agent to use the existing `LoginPage` instead of generating a new one.

Example 2 : If you already have a playwright.config.ts file, you should ask the agent to use the existing file.

## Examples

### Example 1: Generate an end-to-end test from a snapshot

**Prompt to Copilot:**
> "Navigate to https://playwright.dev, take a snapshot of the page, then write a Playwright test in TypeScript using the
> Page Object Model pattern that opens the search bar, types 'locators', and clicks the first result. Prioritize ARIA
> roles and accessible names in locators when available, falling back to data-testid only when no suitable role exists."

**Expected agent behavior:**

1. Calls `browser_navigate` to open the page
2. Calls `browser_snapshot` to read the accessibility tree
3. Identifies the search button and input from the tree
4. Generates a Playwright test file

**Resulting test example** (with POM + `test.step` Given/When/Then + ARIA roles prioritization):

see reference here : [references/e2eFromSnapshot.md](references/e2eFromSnapshot.md)

### Example 2: Visual verification of a page

**Prompt to Copilot:**
> "Navigate to https://playwright.dev and take a screenshot to verify the homepage renders correctly."

**Expected agent behavior:**

1. Calls `browser_navigate`
2. Calls `browser_take_screenshot`
3. Returns the image for visual inspection

### Example 3: Explore a page and debug network activity

**Prompt to Copilot:**
> "Navigate to https://playwright.dev/docs/intro, click on the 'Installation' link in the sidebar, then show me the
> network requests and any console errors."

**Expected agent behavior:**

1. Calls `browser_navigate`
2. Calls `browser_snapshot` to identify the sidebar link
3. Calls `browser_click` on the link
4. Calls `browser_network_requests` and `browser_console_messages`
5. Reports the results in chat

### Example 4: Explore an unknown page and generate tests from its structure

**Prompt to Copilot:**
> "Navigate to https://playwright.dev/docs/api/class-page, take a snapshot, identify the main sections, then generate a
> Playwright test using the Page Object Model and test.step() Given/When/Then titles that verifies the page heading and
> checks that the page.goto method link is visible."

**Expected agent behavior:**

1. Calls `browser_navigate`
2. Calls `browser_snapshot` to explore the page structure
3. Identifies the heading and method links from the accessibility tree
4. Generates a Page Object class and a spec file with `test.step` blocks

**Resulting test example:**

see reference here : [references/generateFromStructure.md](references/generateFromStructure.md)

### Example 5: Generate a complete Page Object class from source code analysis

**Prompt to Copilot:**

> "Create a Page Object class for the 'Shopping Cart' page with all locators needed for automated testing by analyzing
> the source code of this page."

**Expected agent behavior:**

1. **Analyze the source code files** related to the Shopping Cart page (React/Vue components, HTML templates)
2. **Extract all testable elements** that have `data-testid` attributes or are interaction targets
3. **Generate a comprehensive Page Object class** with all identified locators organized by functionality
4. **Include helper methods** for common actions on that page
5. **Provide documentation** for each locator explaining its purpose

**Example source code analysis result:**

see reference here : [references/classFromSourceCode.md](references/classFromSourceCode.md)

**Key benefits of this approach:**

- **Complete coverage**: All testable elements identified automatically from source code
- **Organized structure**: Locators grouped by functional sections
- **Rich helper methods**: Common actions pre-implemented
- **Type safety**: Full TypeScript support with proper return types
- **Maintainable**: Single point of change when UI evolves

## What to avoid

- **Automating external or third-party sites**: Only use on applications you own or are authorized to test. This is both
  a legal and security requirement.
- **Storing credentials in MCP config files**: Never put usernames, passwords, or tokens in `.vscode/mcp.json`. Use
  environment variables or a secrets manager.
- **Using `browser_evaluate` as a workaround**: Executing arbitrary JavaScript bypasses the accessibility model; prefer
  the dedicated interaction tools.
- **Leaving the browser open between unrelated sessions**: This can cause state leakage between test scenarios.
- **Using screenshot mode for test selectors**: Vision-based selectors are fragile; always use snapshot mode to derive
  stable, accessibility-based selectors.
- **Generating flat tests without POM**: Avoid tests where selectors are inlined directly. Always ask the agent to use
  the Page Object Model so the test suite remains maintainable as the UI evolves.
- **Omitting `test.step` titles**: Unnamed steps make HTML reports and CI logs hard to read. Always structure steps with
  Given/When/Then titles.
- **Combining Playwright with Cucumber**: Do not add Cucumber (`cucumber-js`, `@cucumber/cucumber`) to a Playwright
  project to achieve BDD-style tests. Playwright has its own test runner (`@playwright/test`) that is tightly integrated
  with its fixtures, parallel execution engine, auto-waiting, trace viewer, and HTML reporter. Introducing Cucumber
  means running two incompatible runners side by side, which breaks Playwright's fixture system, disables parallelism
  controls, and loses the trace viewer and built-in reports. Use `test.step()` with Given/When/Then titles instead, it
  gives the same business-readable output in Playwright's native HTML report with zero extra dependencies.
- **Committing generated tests without review**: Never commit MCP-generated test code without reading it first. The
  agent generates based on the current page state: selectors may be fragile, assertions may be incomplete, and hardcoded
  values may break in other environments. Always run the tests locally, review each selector and assertion, and submit
  the code via Pull Request so a peer can catch what you might have missed.

## References

- [Playwright MCP GitHub repository](https://github.com/microsoft/playwright-mcp) Official source, changelog, and issue
  tracker
- [Page Object Models — Playwright docs](https://playwright.dev/docs/pom) Official guide on structuring tests with POM
- [test.step API — Playwright docs](https://playwright.dev/docs/api/class-test#test-step) API reference for`test.step()`
- [Playwright documentation](https://playwright.dev) Full Playwright API reference and guides
- [Model Context Protocol specification](https://modelcontextprotocol.io) MCP protocol documentation
- [VS Code MCP server configuration](https://code.visualstudio.com/docs/copilot/chat/mcp-servers) How to configure MCP
  servers in VS Code
- [Agent Skills specification](https://agentskills.io/specification) Agent Skills format reference