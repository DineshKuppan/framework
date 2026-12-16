package dev.bytes2gram.core.web;

import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base for page and component objects. Every interaction waits explicitly for the element to be in
 * the right state; locators are plain {@link By} values resolved at use time, so there are no stale
 * proxies.
 */
public abstract class BasePage {
  protected final WebDriver driver;
  protected final WebDriverWait wait;

  protected BasePage(WebDriver driver) {
    this.driver = Objects.requireNonNull(driver, "driver");
    this.wait = Waits.standard(driver);
  }

  protected WebElement visible(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected void click(By locator) {
    wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
  }

  protected void type(By locator, String text) {
    WebElement element = visible(locator);
    element.clear();
    element.sendKeys(text);
  }

  protected String text(By locator) {
    return visible(locator).getText();
  }

  /** Immediate check, no waiting: true if at least one matching element is displayed. */
  protected boolean isDisplayed(By locator) {
    return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
  }

  protected <T> T waitUntil(ExpectedCondition<T> condition) {
    return wait.until(condition);
  }
}
