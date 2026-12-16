package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

final class FirefoxStrategy extends DriverStrategy<FirefoxOptions> {
  @Override
  protected FirefoxOptions options(FrameworkConfig config) {
    FirefoxOptions options = new FirefoxOptions();
    options.addArguments("--width=1920", "--height=1080");
    if (config.headless()) {
      options.addArguments("-headless");
    }
    return options;
  }

  @Override
  protected WebDriver startLocal(FirefoxOptions options) {
    return new FirefoxDriver(options);
  }
}
