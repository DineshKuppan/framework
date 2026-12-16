package dev.bytes2gram.core.listeners;

import dev.bytes2gram.core.annotations.NeedBrowser;
import dev.bytes2gram.core.config.ConfigProvider;
import dev.bytes2gram.core.driver.BrowserType;
import dev.bytes2gram.core.driver.DriverManager;
import dev.bytes2gram.core.reporting.AllureAttachments;
import java.lang.reflect.Method;
import java.util.Optional;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

/**
 * Starts a WebDriver before each {@link NeedBrowser} test method and quits it afterwards.
 *
 * <p>Runs on the test method's own thread under every TestNG {@code parallel} mode, so the driver
 * it binds in {@link DriverManager} is visible to exactly that test. Failure artifacts are attached
 * here, before {@code quit()}, because TestNG calls {@code afterInvocation} before {@code
 * ITestListener.onTestFailure} — this is the last point the browser is guaranteed to be alive.
 * Registered via {@code META-INF/services}, so tests need no base class or {@code @Listeners}.
 */
public class WebDriverLifecycleListener implements IInvokedMethodListener {

  @Override
  public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
    if (method.isTestMethod()) {
      needBrowser(method).ifPresent(annotation -> DriverManager.start(resolveBrowser(annotation)));
    }
  }

  @Override
  public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
    if (!method.isTestMethod() || needBrowser(method).isEmpty()) {
      return;
    }
    try {
      if (testResult.getStatus() == ITestResult.FAILURE) {
        DriverManager.current().ifPresent(AllureAttachments::attachFailureArtifacts);
      }
    } finally {
      DriverManager.quit();
    }
  }

  private static Optional<NeedBrowser> needBrowser(IInvokedMethod method) {
    Method javaMethod = method.getTestMethod().getConstructorOrMethod().getMethod();
    return Optional.ofNullable(javaMethod.getAnnotation(NeedBrowser.class));
  }

  /** {@code -Dbrowser} beats the annotation, which beats the configured default. */
  private static BrowserType resolveBrowser(NeedBrowser annotation) {
    String explicit = System.getProperty("browser");
    if (explicit != null && !explicit.isBlank()) {
      return BrowserType.from(explicit);
    }
    if (!annotation.name().isBlank()) {
      return BrowserType.from(annotation.name());
    }
    return BrowserType.from(ConfigProvider.get().browser());
  }
}
