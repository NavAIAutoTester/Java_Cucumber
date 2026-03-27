package navaneeth.stepdefs;

import static org.testng.Assert.assertEquals;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import navaneeth.support.ScenarioContext;

public class CalculatorStepDefinitions {

  @Given("calculator is reset")
  public void calculator_is_reset() {
    ScenarioContext.get().setLastResult(0);
  }

  @Given("I have entered {int} into the calculator")
  public void i_have_entered_into_the_calculator(int value) {
    ScenarioContext.get().put("currentOperand", value);
  }

  @When("I press add")
  public void i_press_add() {
    ScenarioContext ctx = ScenarioContext.get();
    Integer a = ctx.get("currentOperand");
    int acc = ctx.getLastResult() + (a == null ? 0 : a);
    ctx.setLastResult(acc);
  }

  @When("I multiply by {int}")
  public void i_multiply_by(int factor) {
    ScenarioContext ctx = ScenarioContext.get();
    Integer a = ctx.get("currentOperand");
    int base = a == null ? ctx.getLastResult() : a;
    ctx.setLastResult(base * factor);
  }

  @Then("the result should be {int} on the screen")
  public void the_result_should_be_on_the_screen(int expected) {
    assertEquals(ScenarioContext.get().getLastResult(), expected);
  }
}
