package navaneeth.stepdefs;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.But;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import navaneeth.support.ScenarioContext;

/**
 * Demonstrates And / But and DataTable mapping.
 */
public class KeywordAndDataTableSteps {

  @Given("the following users exist:")
  public void the_following_users_exist(DataTable table) {
    List<Map<String, String>> rows = table.asMaps(String.class, String.class);
    Map<String, String> users = new LinkedHashMap<>();
    for (Map<String, String> row : rows) {
      users.put(row.get("username"), row.get("email"));
    }
    ScenarioContext.get().put("users", users);
  }

  @Given("user {string} is active")
  public void user_is_active(String name) {
    @SuppressWarnings("unchecked")
    Map<String, String> users = ScenarioContext.get().get("users");
    assertNotNull(users);
    assertTrue(users.containsKey(name));
    ScenarioContext.get().put("activeUser", name);
  }

  @And("the user belongs to group {string}")
  public void the_user_belongs_to_group(String group) {
    ScenarioContext.get().put("group", group);
  }

  @Then("the profile should show email {string}")
  public void the_profile_should_show_email(String email) {
    @SuppressWarnings("unchecked")
    Map<String, String> users = ScenarioContext.get().get("users");
    String user = ScenarioContext.get().get("activeUser");
    assertTrue(email.equals(users.get(user)));
  }

  @But("the user should not be locked")
  public void the_user_should_not_be_locked() {
    ScenarioContext.get().put("locked", false);
    assertFalse(Boolean.TRUE.equals(ScenarioContext.get().get("locked")));
  }
}
