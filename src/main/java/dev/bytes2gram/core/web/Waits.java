package dev.bytes2gram.core.web;

import dev.bytes2gram.core.config.ConfigProvider;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Explicit-wait factory. The framework never uses implicit waits or {@code Thread.sleep}. */
public final class Waits {
  private Waits() {}

  /** A wait using the configured {@code explicitWaitSeconds}. */
  public static WebDriverWait standard(WebDriver driver) {
    return of(driver, Duration.ofSeconds(ConfigProvider.get().explicitWaitSeconds()));
  }

  public static WebDriverWait of(WebDriver driver, Duration timeout) {
    return new WebDriverWait(driver, timeout);
  }
}
