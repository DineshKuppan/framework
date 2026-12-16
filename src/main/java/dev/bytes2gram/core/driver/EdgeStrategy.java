package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import java.util.Map;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

final class EdgeStrategy extends DriverStrategy<EdgeOptions> {
  @Override
  protected EdgeOptions options(FrameworkConfig config) {
    EdgeOptions options = new EdgeOptions();
    options.addArguments("--window-size=1920,1080");
    if (config.headless()) {
      options.addArguments("--headless=new");
    }
    options.setCapability("ms:loggingPrefs", Map.of("browser", "ALL"));
    return options;
  }

  @Override
  protected WebDriver startLocal(EdgeOptions options) {
    return new EdgeDriver(options);
  }
}
