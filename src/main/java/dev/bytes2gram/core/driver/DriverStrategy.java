package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.config.FrameworkConfig;
import dev.bytes2gram.core.exceptions.DriverInitializationException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates a WebDriver for one browser. Each browser supplies only its options and local driver;
 * whether the session runs locally or on a grid is decided here, once, for all browsers.
 *
 * @param <O> the browser's options type
 */
public abstract class DriverStrategy<O extends MutableCapabilities> {

  /** Browser options built from configuration (headless, window size, logging, ...). */
  protected abstract O options(FrameworkConfig config);

  /** Starts a local driver; Selenium Manager resolves the driver binary. */
  protected abstract WebDriver startLocal(O options);

  public final WebDriver create(FrameworkConfig config) {
    O options = options(config);
    String gridUrl = config.gridUrl();
    try {
      return gridUrl == null || gridUrl.isBlank()
          ? startLocal(options)
          : new RemoteWebDriver(toUrl(gridUrl), options);
    } catch (WebDriverException e) {
      throw new DriverInitializationException(
          "Could not start %s %s"
              .formatted(
                  options.getBrowserName(),
                  gridUrl == null || gridUrl.isBlank() ? "locally" : "on grid " + gridUrl),
          e);
    }
  }

  private static URL toUrl(String gridUrl) {
    try {
      return URI.create(gridUrl).toURL();
    } catch (IllegalArgumentException | MalformedURLException e) {
      throw new DriverInitializationException("Invalid gridUrl '%s'".formatted(gridUrl), e);
    }
  }
}
