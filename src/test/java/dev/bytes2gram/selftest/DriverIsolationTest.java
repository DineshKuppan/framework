package dev.bytes2gram.selftest;

import static org.assertj.core.api.Assertions.assertThat;

import dev.bytes2gram.core.annotations.NeedBrowser;
import dev.bytes2gram.core.driver.DriverManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

/** Guards the per-thread driver lifecycle: every parallel invocation gets its own live session. */
@Epic("Framework")
@Feature("Thread safety")
public class DriverIsolationTest {
  private static final Set<String> SEEN_SESSIONS = ConcurrentHashMap.newKeySet();

  @Test(invocationCount = 6, threadPoolSize = 3)
  @NeedBrowser
  public void eachInvocationGetsItsOwnLiveDriver() {
    RemoteWebDriver driver = (RemoteWebDriver) DriverManager.getDriver();
    String session = driver.getSessionId().toString();

    assertThat(SEEN_SESSIONS.add(session)).as("session %s reused", session).isTrue();
    driver.get("data:text/html,<title>%s</title>".formatted(session));
    assertThat(driver.getTitle()).isEqualTo(session);
  }
}
