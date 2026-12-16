package dev.bytes2gram.web.tests;

import static org.assertj.core.api.Assertions.assertThat;

import dev.bytes2gram.core.annotations.NeedBrowser;
import dev.bytes2gram.core.driver.DriverManager;
import dev.bytes2gram.web.pages.CheckboxesPage;
import dev.bytes2gram.web.pages.HomePage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Web UI")
@Feature("the-internet sample app")
public class HerokuAppTest {

  @Test
  @NeedBrowser
  @Story("Home page")
  @Severity(SeverityLevel.CRITICAL)
  public void homePageShowsWelcomeHeading() {
    HomePage home = new HomePage(DriverManager.getDriver()).open();

    assertThat(home.heading()).isEqualTo("Welcome to the-internet");
  }

  @Test
  @NeedBrowser
  @Story("Checkboxes")
  @Severity(SeverityLevel.NORMAL)
  public void checkboxesCanBeToggled() {
    CheckboxesPage page = new HomePage(DriverManager.getDriver()).open().goToCheckboxes();

    page.setChecked(1, true).setChecked(2, false);

    assertThat(page.heading()).isEqualTo("Checkboxes");
    assertThat(page.isChecked(1)).as("checkbox 1").isTrue();
    assertThat(page.isChecked(2)).as("checkbox 2").isFalse();
  }
}
