package navaneeth.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Primary Cucumber entry point for TestNG. Scenarios appear as TestNG tests at runtime.
 */
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"navaneeth.stepdefs", "navaneeth.hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-report-testng.html",
        "json:target/cucumber-report-testng.json"
    },
    tags = "not @junit-only and not @wip"
)
public class CucumberTestNgRunner extends AbstractTestNGCucumberTests {

  @Override
  @DataProvider(parallel = false)
  public Object[][] scenarios() {
    return super.scenarios();
  }
}
