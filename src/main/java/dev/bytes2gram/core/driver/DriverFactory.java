package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import java.util.Map;
import org.openqa.selenium.WebDriver;

/**
 * Maps a {@link BrowserType} to its {@link DriverStrategy}. Adding a browser means adding one
 * strategy class and one entry here; callers don't change.
 */
public final class DriverFactory {
  private static final Map<BrowserType, DriverStrategy<?>> STRATEGIES =
      Map.of(
          BrowserType.CHROME, new ChromeStrategy(),
          BrowserType.FIREFOX, new FirefoxStrategy(),
          BrowserType.EDGE, new EdgeStrategy(),
          BrowserType.SAFARI, new SafariStrategy());

  private DriverFactory() {}

  public static WebDriver create(BrowserType browser, FrameworkConfig config) {
    return STRATEGIES.get(browser).create(config);
  }
}
