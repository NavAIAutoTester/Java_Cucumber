# java_cucumber

Maven project (**`groupId`**: `navaneeth`, **`artifactId`**: `java_cucumber`, **`version`**: `1.0-SNAPSHOT`) created from **`maven-archetype-quickstart`**, extended with **Cucumber-JVM**, **TestNG**, and **JUnit 4** so you can compare execution styles and reporting in one place.

## Prerequisites

- **JDK 17+**
- **Apache Maven 3.9+**

## Quick start

```bash
mvn test
```

Runs:

- **Cucumber via TestNG** (`CucumberTestNgRunner`: `AbstractTestNGCucumberTests`)
- **Cucumber via JUnit 4** (`CucumberJUnitRunner`: `@RunWith(Cucumber.class)`)
- **Pure TestNG tests** (priority, dependencies, XML parameters, `@DataProvider`)

## Project layout

| Path | Purpose |
|------|---------|
| `src/main/java/navaneeth/App.java` | Default `main` from the quickstart archetype |
| `src/test/java/navaneeth/runners/CucumberTestNgRunner.java` | TestNG Cucumber runner (`@CucumberOptions`) |
| `src/test/java/navaneeth/runners/CucumberJUnitRunner.java` | JUnit 4 Cucumber runner |
| `src/test/java/navaneeth/hooks/CucumberHooks.java` | `@Before` / `@After` / `@BeforeStep` / `@AfterStep` |
| `src/test/java/navaneeth/stepdefs/*.java` | Step definitions (glue code) |
| `src/test/java/navaneeth/support/ScenarioContext.java` | Simple `ThreadLocal` world object for steps |
| `src/test/java/navaneeth/testng/*.java` | TestNG-only demos (priority, depends-on, parameters) |
| `src/test/resources/features/**/*.feature` | Gherkin features |
| `src/test/resources/testng.xml` | Suite file: parallel execution, `<parameter>` values |
| `src/test/resources/cucumber.properties` | Optional Cucumber core settings |

## Cucumber and TestNG: how they fit together

1. **Gherkin** in `.feature` files describes behavior in plain language.
2. **Step definitions** (Java methods annotated with `@Given`, `@When`, `@Then`, etc.) map steps to code.
3. **`AbstractTestNGCucumberTests`** (from `cucumber-testng`) registers each **scenario** as a **TestNG test method** at runtime, so TestNG tools (XML suites, parallelism, reports) see **one test per scenario** (more precisely: one invocation per scenario row for outlines).

**Important distinction**

- **TestNG annotations on your _own_ classes** (`@Test(priority=…)`, `dependsOnMethods`, `@DataProvider`) apply to normal TestNG tests (see `navaneeth.testng`).
- They do **not** automatically assign order between **Cucumber scenarios** the way they do for hand-written `@Test` methods. For ordering or skipping scenarios, prefer **tags** (`@CucumberOptions.tags`) and **hooks**, or keep setup in **Background** / **hooks**.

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

## Hooks (`CucumberHooks`)

- **`@Before` / `@After`**: run once per **scenario** (unless scoped by tag expression).
- **`@BeforeStep` / `@AfterStep`**: run around each **step** (place for logging, screenshots on failure).
- **`order`**: lower numbers run first among hooks of the same type.
- Tag-scoped example: `@Before(value = "@needs_clean_context", order = 1)` runs only for scenarios tagged `@needs_clean_context`.

## Assertions

- **TestNG**: `org.testng.Assert` (used in several step definitions and in `BackgroundRuleSteps`).
- **JUnit**: `org.junit.Assert` (used in `JUnitOnlySteps` for the JUnit-only feature).

You can add **AssertJ** or **Hamcrest** in `pom.xml` if you prefer fluent matchers.

## TestNG-only examples (not Cucumber)

| Class | Demonstrates |
|-------|----------------|
| `PriorityDemoTest` | `@Test(priority = …)` — in TestNG, **lower** priority values run **before** higher ones (`0` → `1` → `2`) |
| `DependentDemoTest` | `dependsOnMethods` — chain **`createOrder` → `payOrder` → `shipOrder`** |
| `XmlParametersDemoTest` | `@Parameters` with `@Optional` defaults; **`testng.xml`** overrides when you use the suite profile |
| `DataProviderDemoTest` | `@DataProvider` driving a classic TestNG parameterized `@Test` |

### Parameterized **Cucumber** runs

- Prefer **`Scenario Outline` + `Examples`** in Gherkin (see `calculator.feature`, `outline_and_docstring.feature`). Each example row is an independent scenario instance.
- TestNG **`@DataProvider`** is natural for **non-Cucumber** tests; combining it with Cucumber is uncommon compared to outlines.

## Parallel execution

### Via `testng.xml`

`suite parallel="methods" thread-count="4"` runs eligible **TestNG methods** in parallel. Use with care: shared **static** state in step classes will race unless guarded (here **`ScenarioContext`** uses **`ThreadLocal`**).

### Via Cucumber’s `scenarios` `DataProvider`

In `CucumberTestNgRunner`, **`parallel = false`** is set on the **`scenarios()`** data provider for stable local defaults. To experiment, override:

```java
@DataProvider(parallel = true)
public Object[][] scenarios() {
  return super.scenarios();
}
```

and tune **`thread-count`** in `testng.xml` / TestNG docs. Always validate thread safety of your glue code.

## XML-based execution (TestNG suite)

```bash
mvn test -Ptestng-suite
```

This uses `src/test/resources/testng.xml`, which:

- Runs **`CucumberTestNgRunner`** with suite-level **parallelism**.
- Runs **`PriorityDemoTest`** and **`DependentDemoTest`** in a second `<test>` block.
- Supplies **`environment`** and **`region`** to **`XmlParametersDemoTest`** (`qa`, `ap-south-1`).

## Running subsets from the command line (Maven / Surefire)

Run a single class:

```bash
mvn -Dtest=CucumberTestNgRunner test
mvn -Dtest=CucumberJUnitRunner test
```

Run a single **pure TestNG** class:

```bash
mvn -Dtest=PriorityDemoTest test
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

TestNG may also write **`test-output/`** at the working directory when suites are used (layout depends on TestNG version and listeners). For CI, many teams rely on **Surefire XML** plus Cucumber JSON consumed by Jenkins / GitLab / reporting dashboards.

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
- [Cucumber + TestNG](https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-testng)
- [TestNG documentation](https://testng.org/doc/documentation-main.html)
- [Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/)
