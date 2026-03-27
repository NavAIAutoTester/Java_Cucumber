package navaneeth.testng;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Demonstrates TestNG prioritization (independent of Cucumber scenarios).
 */
public class PriorityDemoTest {

  @Test(priority = 2)
  public void runsThird() {
    Assert.assertTrue(true);
  }

  @Test(priority = 0)
  public void runsFirst() {
    Assert.assertTrue(true);
  }

  @Test(priority = 1)
  public void runsSecond() {
    Assert.assertTrue(true);
  }
}
