package navaneeth.stepdefs;

import static org.testng.Assert.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import navaneeth.support.ScenarioContext;

public class OutlineAndDocStringSteps {

  @Given("product {string} costs {int} cents")
  public void product_costs(String product, int cents) {
    ScenarioContext.get().put("product", product);
    ScenarioContext.get().put("priceCents", cents);
  }

  @Given("promo code is:")
  public void promo_code_is(String docString) {
    String code = docString.trim();
      System.out.println(code);
    ScenarioContext.get().put("promo", code);
  }

  @Then("displayed description should contain {string}")
  public void displayed_description_should_contain(String fragment) {
    String promo = ScenarioContext.get().get("promo");
    assertTrue(promo != null && promo.contains(fragment));
  }
}
