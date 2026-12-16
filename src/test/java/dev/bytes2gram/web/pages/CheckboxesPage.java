package dev.bytes2gram.web.pages;

import dev.bytes2gram.core.web.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CheckboxesPage extends BasePage {
  private static final By HEADING = By.tagName("h3");

  public CheckboxesPage(WebDriver driver) {
    super(driver);
    visible(HEADING);
  }

  public String heading() {
    return text(HEADING);
  }

  /** 1-based position on the page. */
  public boolean isChecked(int position) {
    return checkbox(position).isSelected();
  }

  @Step("Set checkbox {position} to {checked}")
  public CheckboxesPage setChecked(int position, boolean checked) {
    if (isChecked(position) != checked) {
      click(locator(position));
    }
    return this;
  }

  private WebElement checkbox(int position) {
    return visible(locator(position));
  }

  private static By locator(int position) {
    return By.cssSelector("#checkboxes input[type='checkbox']:nth-of-type(%d)".formatted(position));
  }
}
