package dev.bytes2gram.listeners;

import dev.bytes2gram.annotations.NeedBrowser;
import dev.bytes2gram.drivers.Browser;
import dev.bytes2gram.drivers.DriverFactory;
import dev.bytes2gram.drivers.DriverManager;
import java.lang.reflect.Method;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;

public class DriverListener implements IInvokedMethodListener {

  public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
    if (method.isTestMethod()) {
      ITestNGMethod testMethod = method.getTestMethod();
      Method actualMethod = testMethod.getConstructorOrMethod().getMethod();
      if (testMethod.getXmlTest().getAllParameters().containsKey("browserName")) {
        String browserName = testMethod.getXmlTest().getAllParameters().get("browserName");
        createDriverInstance(browserName);
        return;
      }
      if (actualMethod.isAnnotationPresent(NeedBrowser.class)) {
        NeedBrowser annotation = actualMethod.getAnnotation(NeedBrowser.class);
        String browserName = annotation.name();
        createDriverInstance(browserName);
      }
    }
  }

  public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
    if (method.isTestMethod()) {
      ITestNGMethod testMethod = method.getTestMethod();
      Method actualMethod = testMethod.getConstructorOrMethod().getMethod();
      if (actualMethod.isAnnotationPresent(NeedBrowser.class)
          || testMethod.getXmlTest().getAllParameters().containsKey("browserName")) {
        DriverManager.getDriver().quit();
      }
    }
  }

  private void createDriverInstance(String browserName) {
    if (browserName.equals("")) {
      browserName = Browser.CHROME.toString();
    }
    RemoteWebDriver driver = DriverFactory.createInstance(browserName);
    DriverManager.setDriver(driver);
  }
}
