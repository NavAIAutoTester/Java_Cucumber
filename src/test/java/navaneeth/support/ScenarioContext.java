package navaneeth.support;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple test-world object shared across steps (replace with DI in larger projects).
 */
public final class ScenarioContext {

  private static final ThreadLocal<ScenarioContext> LOCAL = ThreadLocal.withInitial(ScenarioContext::new);

  private final Map<String, Object> bag = new HashMap<>();
  private int lastResult;

  public static ScenarioContext get() {
    return LOCAL.get();
  }

  public static void clear() {
    LOCAL.remove();
  }

  @SuppressWarnings("unchecked")
  public <T> T get(String key) {
    return (T) bag.get(key);
  }

  public void put(String key, Object value) {
    bag.put(key, value);
  }

  public int getLastResult() {
    return lastResult;
  }

  public void setLastResult(int lastResult) {
    this.lastResult = lastResult;
  }
}
