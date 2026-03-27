package navaneeth.stepdefs;

import static org.junit.Assert.assertEquals;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import navaneeth.support.ScenarioContext;

/** Steps used only by the JUnit-scoped feature file (JUnit assertion demo). */
public class JUnitOnlySteps {

  @When("JUnit demo adds {int} and {int}")
  public void junit_demo_adds(int a, int b) {
    ScenarioContext.get().setLastResult(a + b);
  }

  @Then("JUnit demo result is {int}")
  public void junit_demo_result_is(int expected) {

    assertEquals(expected, ScenarioContext.get().getLastResult());
  }
}
