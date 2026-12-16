package dev.bytes2gram.web.pages;

import dev.bytes2gram.core.config.ConfigProvider;
import dev.bytes2gram.core.web.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
  private static final By HEADING = By.cssSelector("h1.heading");
  private static final By CHECKBOXES_LINK = By.linkText("Checkboxes");

  public HomePage(WebDriver driver) {
    super(driver);
  }

  @Step("Open the home page")
  public HomePage open() {
    driver.get(ConfigProvider.require(ConfigProvider.get().baseUrl(), "baseUrl"));
    visible(HEADING);
    return this;
  }

  public String heading() {
    return text(HEADING);
  }

  @Step("Go to Checkboxes")
  public CheckboxesPage goToCheckboxes() {
    click(CHECKBOXES_LINK);
    return new CheckboxesPage(driver);
  }
}
