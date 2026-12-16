package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.ConfigProvider;
import dev.bytes2gram.core.exceptions.FrameworkException;
import java.util.Optional;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds one WebDriver per test thread. Tests read it with {@link #getDriver()}; the lifecycle
 * ({@link #start}, {@link #quit}) is driven by {@code WebDriverLifecycleListener}.
 */
public final class DriverManager {
  private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
  private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

  private DriverManager() {}

  /** The current thread's driver; fails if none is bound. */
  public static WebDriver getDriver() {
    WebDriver driver = DRIVER.get();
    if (driver == null) {
      throw new FrameworkException(
          "No WebDriver bound to thread '%s'. Is the test method annotated @NeedBrowser?"
              .formatted(Thread.currentThread().getName()));
    }
    return driver;
  }

  /** The current thread's driver, if any. */
  public static Optional<WebDriver> current() {
    return Optional.ofNullable(DRIVER.get());
  }

  /** Starts a driver for the current thread, quitting any driver a previous test leaked. */
  public static WebDriver start(BrowserType browser) {
    if (DRIVER.get() != null) {
      LOG.warn("Thread '{}' still had a driver; quitting it", Thread.currentThread().getName());
      quit();
    }
    WebDriver driver = DriverFactory.create(browser, ConfigProvider.get());
    DRIVER.set(driver);
    return driver;
  }

  /** Quits the current thread's driver (if any) and always clears the thread-local slot. */
  public static void quit() {
    WebDriver driver = DRIVER.get();
    try {
      if (driver != null) {
        driver.quit();
      }
    } finally {
      DRIVER.remove();
    }
  }
}
