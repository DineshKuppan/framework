package dev.bytes2gram.core.reporting;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import java.util.stream.Collectors;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Attaches browser state to the current Allure test. Must be called on the test's own thread while
 * the driver is still alive.
 *
 * <p>Each artifact is captured independently and best-effort: a failure to capture one (e.g. a
 * crashed browser) is logged and must not hide the test's real failure or stop the others.
 */
public final class AllureAttachments {
  private static final Logger LOG = LoggerFactory.getLogger(AllureAttachments.class);

  private AllureAttachments() {}

  /** Screenshot, page source and browser console log. */
  public static void attachFailureArtifacts(WebDriver driver) {
    screenshot(driver);
    pageSource(driver);
    consoleLog(driver);
  }

  public static void screenshot(WebDriver driver) {
    try {
      byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
      Allure.attachment(
          "Screenshot",
          "image/png",
          new ByteArrayInputStream(png),
          AttachmentOptions.withFileExtension("png"));
    } catch (WebDriverException | ClassCastException e) {
      LOG.warn("Could not capture screenshot: {}", e.getMessage());
    }
  }

  public static void pageSource(WebDriver driver) {
    try {
      Allure.attachment(
          "Page source",
          "text/html",
          driver.getPageSource(),
          AttachmentOptions.withFileExtension("html"));
    } catch (WebDriverException e) {
      LOG.warn("Could not capture page source: {}", e.getMessage());
    }
  }

  /** Supported by Chromium-based browsers; other browsers are skipped. */
  public static void consoleLog(WebDriver driver) {
    try {
      LogEntries entries = driver.manage().logs().get(LogType.BROWSER);
      String log =
          entries.getAll().stream()
              .map(e -> "%tT %s %s".formatted(e.getTimestamp(), e.getLevel(), e.getMessage()))
              .collect(Collectors.joining(System.lineSeparator()));
      Allure.attachment(
          "Browser console log",
          "text/plain",
          log.isEmpty() ? "(empty)" : log,
          AttachmentOptions.withFileExtension("txt"));
    } catch (WebDriverException | UnsupportedOperationException e) {
      LOG.debug("Browser console log not available: {}", e.getMessage());
    }
  }
}
