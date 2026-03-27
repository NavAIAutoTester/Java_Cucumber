package navaneeth.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * Cucumber entry point for JUnit 4 via {@link Cucumber} runner.
 * Uses a dedicated feature path so scenarios are not executed twice by TestNG.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features/junit",
    glue = {"navaneeth.stepdefs", "navaneeth.hooks"},
    plugin = {"pretty", "html:target/cucumber-report-junit.html"},
    tags = "@junit-only"
)
public class CucumberJUnitRunner {
}
