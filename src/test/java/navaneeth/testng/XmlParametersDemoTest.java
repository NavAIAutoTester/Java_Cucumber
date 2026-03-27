package navaneeth.testng;

import org.testng.Assert;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

/**
 * Parameters supplied from {@code testng.xml} ({@code <parameter>}).
 */
public class XmlParametersDemoTest {

  @Test
  @Parameters({"environment", "region"})
  public void runs_with_xml_parameters(
      @Optional("dev") String environment, @Optional("local") String region) {
    Assert.assertNotNull(environment);
    Assert.assertNotNull(region);
  }
}
