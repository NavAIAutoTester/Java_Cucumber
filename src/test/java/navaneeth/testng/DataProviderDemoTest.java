package navaneeth.testng;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Classic TestNG data-driven test (complements Cucumber Scenario Outline / Examples). */
public class DataProviderDemoTest {

  @DataProvider(name = "amounts")
  public Object[][] amounts() {
    return new Object[][] {{1, 1}, {3, 9}, {5, 25}};
  }

  @Test(dataProvider = "amounts")
  public void square_matches(int input, int expectedSquare) {
    Assert.assertEquals(input * input, expectedSquare);
  }
}
