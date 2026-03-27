# java_cucumber

Maven project (**`groupId`**: `navaneeth`, **`artifactId`**: `java_cucumber`, **`version`**: `1.0-SNAPSHOT`) created from **`maven-archetype-quickstart`**, extended with **Cucumber-JVM**, **TestNG**, and **JUnit 4** so you can compare execution styles and reporting in one place.

## Prerequisites

- **JDK 21** (or newer LTS)
- **Apache Maven 3.9+**

## Quick start

```bash
mvn test
```

Runs:

- **Cucumber via TestNG** (`CucumberTestNgRunner`: `AbstractTestNGCucumberTests`)
- **Cucumber via JUnit 4** (`CucumberJUnitRunner`: `@RunWith(Cucumber.class)`)

## Project layout

| Path | Purpose |
|------|---------|
| `src/main/java/navaneeth/App.java` | Default `main` from the quickstart archetype |
| `src/test/java/navaneeth/runners/CucumberTestNgRunner.java` | TestNG Cucumber runner (`@CucumberOptions`) |
| `src/test/java/navaneeth/runners/CucumberJUnitRunner.java` | JUnit 4 Cucumber runner |
| `src/test/java/navaneeth/hooks/CucumberHooks.java` | `@Before` / `@After` / `@BeforeStep` / `@AfterStep` |
| `src/test/java/navaneeth/stepdefs/*.java` | Step definitions (glue code) |
| `src/test/java/navaneeth/support/ScenarioContext.java` | Simple `ThreadLocal` world object for steps |
| `src/test/resources/features/**/*.feature` | Gherkin features |
| `src/test/resources/cucumber.properties` | Optional Cucumber core settings |

---

## Execution flow (where it starts, who calls whom)

Both runners end up in the same **Cucumber execution engine** (parse Gherkin → build **pickles** / runnable scenarios → match steps to glue → run hooks and step definitions). What differs is **how Maven reaches that engine**: TestNG schedules one `@Test` per scenario; JUnit’s `ParentRunner` schedules one child runner per scenario (conceptually “one JUnit leaf” per scenario).

### Phase 0 — Maven Surefire (common entry)

When you run `mvn test`, Surefire starts a JVM worker process and delegates to a provider:

1. `org.apache.maven.surefire.booter.ForkedBooter` runs the test run.
2. **`maven-surefire-plugin`** discovers classes under `src/test/java` (see `pom.xml` `includes`: `**/*Test.java`, `**/*Tests.java`, `**/*Runner.java`).
3. For this project, **TestNG** and **JUnit 4** tests are both on the classpath; Surefire runs **both** `CucumberTestNgRunner` (TestNG) and `CucumberJUnitRunner` (JUnit), one after the other (order is not guaranteed—treat them as independent runs).

So execution **does not** start from `App.main`; it starts from **Surefire’s test runner process**.

---

### Flow A — `CucumberTestNgRunner` (TestNG + Cucumber)

**1. Class picked up**

- Surefire uses the TestNG provider → TestNG creates an instance of `navaneeth.runners.CucumberTestNgRunner` (subclass of `io.cucumber.testng.AbstractTestNGCucumberTests`).

**2. Suite / class lifecycle (conceptual call stack)**

Before any scenario runs, TestNG invokes configuration and initialization on the runner class (annotations are on the base class `AbstractTestNGCucumberTests`; your subclass supplies `@CucumberOptions` on `CucumberTestNgRunner`):

```text
…
at org.testng.internal.invokers.TestInvoker.invokeMethod(…)
at org.testng.internal.invokers.MethodRunner.runInSequence(…)
→ io.cucumber.testng.AbstractTestNGCucumberTests.setUpClass(org.testng.ITestContext)
   → builds internal io.cucumber.testng.TestNGCucumberRunner( Class<?> /* your runner */ )
   → reads @CucumberOptions on that class (features, glue, tags, plugins)
   → loads/parses .feature files, applies tag filters ("not @junit-only and not @wip")
   → discovers glue (step defs + hooks) on the classpath
   → prepares the list of scenarios (pickles) TestNG will feed to @Test methods
```

**3. One row per scenario — DataProvider**

- TestNG calls your overridden `scenarios()` (which delegates to `super.scenarios()`), backed by `TestNGCucumberRunner.provideScenarios()` internally.
- Each **row** in the returned `Object[][]` corresponds to **one executable scenario** (for a `Scenario Outline`, each `Examples` row is its own scenario).

**4. Each scenario — `@Test` method**

- For each row, TestNG invokes:

```text
at org.testng.internal.TestNGMethod.run(…)
→ io.cucumber.testng.AbstractTestNGCucumberTests.runScenario(
       io.cucumber.testng.PickleWrapper,
       io.cucumber.testng.FeatureWrapper)
   → unwraps to a Pickle / feature reference
   → io.cucumber.testng.TestNGCucumberRunner.runScenario(io.cucumber.testng.Pickle)
      → … Cucumber core runner …
```

**5. Inside one scenario (same stack idea for both runners)**

Order of work for **one pickle** (one scenario instance):

1. Run all matching scenario **`@Before`** hooks (sorted by `order`, then tie-breaker as Cucumber defines)—e.g. `CucumberHooks.beforeScenario`.
2. For **each step** in the scenario:
   1. Run matching **`@BeforeStep`** hooks.
   2. Execute the matched **step definition** (glue method).
   3. Run matching **`@AfterStep`** hooks (still run if the step failed; check `scenario.isFailed()` if needed).
3. Run all matching scenario **`@After`** hooks—e.g. `CucumberHooks.afterScenario`.

(Separately, **`@BeforeAll` / `@AfterAll`** run once per test run; see [Cucumber hooks](#cucumber-hooks-detailed) below.)

So when a step fails, a **stack trace** often looks like “your step at the top”, then Cucumber’s glue invocation, then the runner that invoked it:

```text
at navaneeth.stepdefs.CalculatorStepDefinitions.the_result_should_be_on_the_screen(int)
at … io.cucumber.java … (reflective / lambda glue invocation)
at … io.cucumber.core.runner … (step execution)
at … io.cucumber.testng.TestNGCucumberRunner.runScenario(…)
at … io.cucumber.testng.AbstractTestNGCucumberTests.runScenario(…)
at org.testng.internal.invokers.TestInvoker.invokeMethod(…)
```

**6. After all scenarios**

- TestNG eventually calls `AbstractTestNGCucumberTests.tearDownClass()` so Cucumber can flush plugins (reports) and release resources.

---

### Flow B — `CucumberJUnitRunner` (JUnit 4 + Cucumber)

**1. Class picked up**

- Surefire uses the JUnit 4 provider → builds an `org.junit.runner.Runner` for `navaneeth.runners.CucumberJUnitRunner`.
- `@RunWith(io.cucumber.junit.Cucumber.class)` makes JUnit use **`io.cucumber.junit.Cucumber`**, which extends `org.junit.runners.ParentRunner`.

**2. Runner construction**

- `io.cucumber.junit.Cucumber.<init>(Class<?> testClass)` reads **`@CucumberOptions`** on `CucumberJUnitRunner` (here: only `features/junit`, `tags = "@junit-only"`).
- It parses features, applies tags, discovers glue, and builds **child runners** (one child per runnable scenario — JUnit sees these as `ParentRunner` children).

**3. JUnit “run” phase (conceptual call stack)**

```text
at org.junit.runner.JUnitCore.run(…)
→ io.cucumber.junit.Cucumber.run(org.junit.runner.notification.RunNotifier)
   → org.junit.runners.ParentRunner.run(…)
   → for each child scenario runner: runChild(…)
      → … Cucumber’s JUnit child runner invokes the same Cucumber core as TestNG …
```

So unlike the TestNG path, you do **not** see `AbstractTestNGCucumberTests.runScenario` in the trace; you see **JUnit’s `ParentRunner` / `runChild`** leading into Cucumber’s JUnit adapter, then the same **core step + hook** sequence as in Flow A.

**4. Inside one scenario**

Same hook and step-definition order as in **Flow A, section 5** (only the *outer* test-framework calls differ: TestNG vs JUnit).

```text
at navaneeth.stepdefs.JUnitOnlySteps.junit_demo_result_is(int)
at … io.cucumber.java …
at … io.cucumber.core.runner …
at … io.cucumber.junit … (scenario / feature runner run path)
at org.junit.runners.ParentRunner.runLeaf(…)
```

---

### Quick comparison

| Aspect | TestNG (`CucumberTestNgRunner`) | JUnit (`CucumberJUnitRunner`) |
|--------|----------------------------------|-------------------------------|
| Who starts the class | TestNG engine | JUnit `JUnitCore` / Surefire JUnit provider |
| Outer “one scenario” API | `AbstractTestNGCucumberTests.runScenario(…)` + `scenarios()` `DataProvider` | `ParentRunner` children; `runChild` per scenario |
| `@CucumberOptions` location | On `CucumberTestNgRunner` | On `CucumberJUnitRunner` |
| Inner step execution | Cucumber Java backend (hooks + glue) | Same backend |

---

## Cucumber concepts (short)

1. **Gherkin** in `.feature` files describes behavior in plain language.
2. **Step definitions** (Java methods annotated with `@Given`, `@When`, `@Then`, etc.) map steps to code.
3. **Pickle** — one runnable scenario instance after tag filtering and `Examples` expansion.

**Important distinction**

- **`@Test(priority=…)`**, **`dependsOnMethods`**, and **`@DataProvider`** on hand-written TestNG classes do **not** order Cucumber scenarios in this setup. Use **`tags`** in `@CucumberOptions`, **hooks**, or **Background** instead.

---

## Feature files in this repo (keyword samples)

| Feature | Topics |
|---------|--------|
| `calculator.feature` | `Scenario`, `Scenario Outline`, `Examples`, `Given`/`When`/`Then`/`And` |
| `keywords_and_datatable.feature` | `And`, `But`, **Data tables** (`DataTable` in Java) |
| `outline_and_docstring.feature` | **`Doc String`** (`"""`), outline placeholders inside text |
| `background_and_rule.feature` | **`Background`**, **`Rule`** |
| `tags_and_hooks.feature` | **Tags** (`@smoke`, `@wip`), hook filtering with `@Before("@needs_clean_context")` |
| `features/junit/junit_runner_demo.feature` | **`@junit-only`**: only the JUnit runner executes this file |

Tag expression on the TestNG runner (see `CucumberTestNgRunner`): by default **`not @junit-only and not @wip`**, so JUnit-only and work-in-progress scenarios are excluded from TestNG and do not run twice.

---

## Cucumber hooks (detailed)

Hooks live in **glue** packages (this project: `navaneeth.hooks`). They are ordinary methods annotated in the **`io.cucumber.java`** package. Cucumber discovers them the same way as step definitions.

### Hook types and when they run

| Annotation | Scope | Typical use |
|------------|--------|-------------|
| **`@Before`** | Once per **scenario** (pickle), **before** any step | Reset state, open browser, seed data; see `CucumberHooks.beforeScenario` |
| **`@After`** | Once per **scenario**, **after** all steps (pass or fail) | Teardown, logs on failure; see `CucumberHooks.afterScenario` |
| **`@BeforeStep`** | Before **each** step | Fine-grained logging, highlight UI |
| **`@AfterStep`** | After **each** step | Screenshot on failure, timing |
| **`@BeforeAll`** | Once for the whole run (all scenarios), **before** the first scenario | Expensive one-time setup; method must be **`static`** |
| **`@AfterAll`** | Once after the last scenario | Global teardown; **`static`** |

Scenario hooks (`@Before` / `@After`) run **outside** the per-step loop. Step hooks wrap **each** glue invocation. That order matches **Flow A → section 5** earlier in this README.

### Tag expressions (`value`)

Optional **`value`** on a hook is a **tag expression** (same idea as `@CucumberOptions.tags`). The hook runs only if the **scenario**’s tags satisfy the expression.

Examples:

- `@Before(value = "@smoke")` — only scenarios tagged `@smoke`.
- `@Before(value = "@needs_clean_context", order = 1)` — used in this repo together with `tags_and_hooks.feature`.
- Combine with **`and` / `or` / `not`**: e.g. `@After(value = "@ui and not @wip")`.

If **`value`** is omitted, the hook applies to **every** scenario (subject to runner-level tag filters in `@CucumberOptions`—the scenario must still be executed).

### `order`

**`order = n`** (integer) makes ordering **deterministic** when several hooks of the **same** type (and same tag filter) apply. For **`@Before`** / **`@BeforeStep`**, **lower `order` runs first**. For **`@After`** / **`@AfterStep`**, Cucumber-JVM uses the inverse convention so teardown tends to mirror setup (see [cucumber-java hooks](https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-java) for the exact sort rules in your version).

### `Scenario` parameter

Hook methods may take **`io.cucumber.java.Scenario`** (optional but useful). You can call:

- **`scenario.getName()`**, **`getUri()`**, **`getLine()`** — identify the scenario in logs.
- **`getSourceTagNames()`** — tags on the scenario.
- **`isFailed()`** — in `@After` / `@AfterStep`, branch for failures.
- **`log(String)`** — add text to reports (with plugins that support it).
- **`attach(byte[], String, String)`** — attach data (e.g. PNG screenshot) to reports.

### Failure behavior

- If a **`@Before`** or **`@BeforeStep`** throws, remaining steps in that scenario are **skipped** (marked as skipped by Cucumber).
- **`@After`** / **`@AfterStep`** still run after failures so you can capture diagnostics—wrap risky cleanup in `try`/`catch` if it must not mask the original failure.

### Reference in this repo

See `src/test/java/navaneeth/hooks/CucumberHooks.java` for a concrete pattern: global `@Before` (order `0`), tag-scoped `@Before` (`@needs_clean_context`, order `1`), `@After`, and empty `@BeforeStep` / `@AfterStep` placeholders.

---

## Step definition annotations (detailed)

Step definitions map **Gherkin steps** to Java methods. They use annotations from **`io.cucumber.java.en`** (English; other languages exist under `io.cucumber.java.<lang>`).

### Primary step keywords

| Annotation | Role |
|------------|------|
| **`@Given`** | Arrange context (“the world is in state X”). |
| **`@When`** | Trigger an action. |
| **`@Then`** | Assert an outcome. |

### `And` and `But` in Java

In feature files, **`And`** / **`But`** are syntactic sugar. In Java you still annotate the method with **`@Given`**, **`@When`**, or **`@Then`** according to the **step’s role**, or you may use **`@And`** / **`@But`** from `io.cucumber.java.en` for readability—they do **not** force a Gherkin keyword at runtime; Cucumber matches the **text pattern** only. This repo uses `@And` / `@But` in `KeywordAndDataTableSteps`.

### Step pattern (the string attribute)

Each annotation takes a **pattern** string that matches the Gherkin step (after removing the keyword):

- **Cucumber expressions**: `{int}`, `{string}`, `{float}`, etc.
- **Regex**: prefix with `^` and suffix with `$` to use regular expressions instead of Cucumber expressions.

Examples from this project: `I have entered {int} into the calculator`, `the following users exist:`.

### Common parameter types (Cucumber expressions)

- **`{int}`**, **`{long}`**, **`{byte}`**, **`{short}`**, **`{float}`**, **`{double}`**, **`{biginteger}`**, **`{bigdecimal}`** — parsed numbers.
- **`{string}`** — quoted or unquoted single-line text in Gherkin.
- **`{word}`** — single word without spaces.

Custom types can be registered with **`@ParameterType`** (advanced).

### `DataTable` and doc strings

- If the step has a **table** under it in the feature file, add a **`io.cucumber.datatable.DataTable`** parameter (see `KeywordAndDataTableSteps.the_following_users_exist`).
- If the step has a **doc string** (`"""` … `"""`), add a **`String`** (or `DocString`) parameter (see `OutlineAndDocStringSteps.promo_code_is`).

### Glue discovery

Classes with hook or step annotations must live in a package listed in **`@CucumberOptions.glue`** (here: `navaneeth.stepdefs`, `navaneeth.hooks`). Cucumber instantiates glue classes with a **package-private or public no-arg constructor** (or dependency injection if configured).

### Not TestNG / JUnit `@Test`

**`@Given` / `@When` / `@Then` / hooks are not `@Test`.** TestNG and JUnit only see the **runner** classes (`CucumberTestNgRunner`, `CucumberJUnitRunner`); they invoke Cucumber, which then calls your glue methods by reflection.

---

## Assertions

- **TestNG**: `org.testng.Assert` (used in several step definitions and in `BackgroundRuleSteps`).
- **JUnit**: `org.junit.Assert` (used in `JUnitOnlySteps` for the JUnit-only feature).

You can add **AssertJ** or **Hamcrest** in `pom.xml` if you prefer fluent matchers.

### Parameterized **Cucumber** runs

Prefer **`Scenario Outline` + `Examples`** in Gherkin (see `calculator.feature`, `outline_and_docstring.feature`). Each example row is an independent scenario instance.

## Parallel execution

Use with care: shared **static** state in step classes will race unless guarded (here **`ScenarioContext`** uses **`ThreadLocal`**).

In `CucumberTestNgRunner`, **`parallel = false`** is set on the **`scenarios()`** data provider for stable local defaults. To experiment, override:

```java
@DataProvider(parallel = true)
public Object[][] scenarios() {
  return super.scenarios();
}
```

See [TestNG DataProvider parallel](https://testng.org/doc/documentation-main.html) and validate thread safety of your glue code.

## Running subsets from the command line (Maven / Surefire)

```bash
mvn -Dtest=CucumberTestNgRunner test
mvn -Dtest=CucumberJUnitRunner test
```

## JUnit Cucumber runner

`CucumberJUnitRunner` uses **`@RunWith(Cucumber.class)`** and points at **`src/test/resources/features/junit`** with **`tags = "@junit-only"`**, so **`mvn test`** executes that small feature **once** under JUnit, while TestNG runs the rest without duplication.

## Cucumber HTML / JSON reports

`CucumberTestNgRunner` registers plugins:

- **HTML**: `target/cucumber-report-testng.html`
- **JSON**: `target/cucumber-report-testng.json`

`CucumberJUnitRunner`:

- **HTML**: `target/cucumber-report-junit.html`

## TestNG reports (Surefire / output directory)

After `mvn test`:

- **Surefire**: `target/surefire-reports/` (`*.txt`, XML, optional HTML depending on setup).

TestNG may also write **`test-output/`** at the working directory (layout depends on TestNG version and listeners). For CI, many teams rely on **Surefire XML** plus Cucumber JSON consumed by Jenkins / GitLab / reporting dashboards.

## CLI-style Cucumber (without surefire test class)

After `mvn test-compile` (compiles `test` sources), you can invoke the Cucumber CLI main class on the **test** classpath (paths adjusted for your OS):

```bash
mvn -q test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt
```

Then (Windows **PowerShell**, semicolon classpath separator):

```powershell
java -cp "target/test-classes;$(Get-Content target/cp.txt -Raw)" io.cucumber.core.cli.Main `
  --glue navaneeth.stepdefs `
  --glue navaneeth.hooks `
  src/test/resources/features/calculator.feature
```

Use **`tags`** on the CLI with `--tags` (see [Cucumber CLI](https://github.com/cucumber/cucumber-jvm) documentation for your version).

## Dependencies (test scope)

- **`io.cucumber:cucumber-java`** — step API and Gherkin execution
- **`io.cucumber:cucumber-testng`** — `AbstractTestNGCucumberTests`
- **`io.cucumber:cucumber-junit`** — JUnit 4 `Cucumber` runner
- **`org.testng:testng`**
- **`junit:junit`** (4.x)

## Archetype note

The project was initially generated with:

```bash
mvn archetype:generate -B ^
  -DgroupId=navaneeth ^
  -DartifactId=java_cucumber ^
  -DarchetypeArtifactId=maven-archetype-quickstart ^
  -DarchetypeVersion=1.4 ^
  -Dpackage=navaneeth
```

The **`artifactId`** in `pom.xml` is **`java_cucumber`**; sources live at the repository root for convenience.

## References

- [Cucumber JVM](https://github.com/cucumber/cucumber-jvm)
- [cucumber-java (hooks & step definitions)](https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-java)
- [Cucumber + TestNG](https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-testng)
- [Cucumber tag expressions](https://cucumber.io/docs/cucumber/api/#tag-expressions)
- [TestNG documentation](https://testng.org/doc/documentation-main.html)
- [Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/)
