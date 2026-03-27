package navaneeth.testng;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Demonstrates TestNG method dependencies ({@code dependsOnMethods}).
 */
public class DependentDemoTest {

  @Test
  public void createOrder() {
    Assert.assertTrue(true);
  }

  @Test(dependsOnMethods = "createOrder")
  public void payOrder() {
    Assert.assertTrue(true);
  }

  @Test(dependsOnMethods = "payOrder")
  public void shipOrder() {
    Assert.assertTrue(true);
  }
}
