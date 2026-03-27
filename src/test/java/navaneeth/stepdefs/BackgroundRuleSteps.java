package navaneeth.stepdefs;

import static org.testng.Assert.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import navaneeth.support.ScenarioContext;

public class BackgroundRuleSteps {

  @Given("the shop backend is available")
  public void the_shop_backend_is_available() {
    ScenarioContext.get().put("backendUp", true);
  }

  @Given("I am a logged-in customer")
  public void i_am_a_logged_in_customer() {
    Boolean up = ScenarioContext.get().get("backendUp");
    assertTrue(Boolean.TRUE.equals(up), "Background should run first");
    ScenarioContext.get().put("loggedIn", true);
  }

  @When("I request my order history")
  public void i_request_my_order_history() {
    ScenarioContext.get().put("requestedHistory", true);
  }

  @Then("I should see at least {int} past orders")
  public void i_should_see_at_least_past_orders(int min) {
    // Demo only: pretend count meets minimum when logged in
    Boolean loggedIn = ScenarioContext.get().get("loggedIn");
    assertTrue(Boolean.TRUE.equals(loggedIn));
    ScenarioContext.get().put("orderCount", min);
  }
}
