package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

/** Safari has no headless mode; {@code headless} is ignored. */
final class SafariStrategy extends DriverStrategy<SafariOptions> {
  @Override
  protected SafariOptions options(FrameworkConfig config) {
    return new SafariOptions();
  }

  @Override
  protected WebDriver startLocal(SafariOptions options) {
    return new SafariDriver(options);
  }
}
