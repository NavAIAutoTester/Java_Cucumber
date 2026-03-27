package navaneeth.hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeStep;
import io.cucumber.java.Scenario;
import navaneeth.support.ScenarioContext;

/**
 * Cucumber hooks: run before/after scenarios or steps. Use tags to limit scope.
 */
public class CucumberHooks {

  @Before(order = 0)
  public void beforeScenario(Scenario scenario) {
    ScenarioContext.clear();
    System.out.println("[Hook @Before order=0] Start: " + scenario.getName());
  }

  @Before(value = "@needs_clean_context", order = 1)
  public void beforeTagged(Scenario scenario) {
    System.out.println("I am Before tagged");
    ScenarioContext.get().put("taggedBefore", true);
  }

  @After
  public void afterScenario(Scenario scenario) {
    if (scenario.isFailed()) {
      System.out.println("[Hook @After] FAILED: " + scenario.getName());
    }
    ScenarioContext.clear();
  }

  @BeforeStep
  public void beforeStep(Scenario scenario) {
    System.out.println("I am Before step");
    // Lightweight logging; avoid noise in CI by removing or using a logger
  }

  @AfterStep
  public void afterStep(Scenario scenario) {
    System.out.println("I am After step");
    // Placeholder: attach screenshots here on failure, etc.
  }
}
