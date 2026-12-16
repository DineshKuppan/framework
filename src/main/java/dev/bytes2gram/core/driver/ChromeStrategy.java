package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import java.util.Map;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

final class ChromeStrategy extends DriverStrategy<ChromeOptions> {
  @Override
  protected ChromeOptions options(FrameworkConfig config) {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--window-size=1920,1080");
    if (config.headless()) {
      options.addArguments("--headless=new");
    }
    // Enables driver.manage().logs().get(BROWSER) for console-log attachments on failure.
    options.setCapability("goog:loggingPrefs", Map.of("browser", "ALL"));
    return options;
  }

  @Override
  protected WebDriver startLocal(ChromeOptions options) {
    return new ChromeDriver(options);
  }
}
