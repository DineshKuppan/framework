package dev.bytes2gram.core.reporting;

import dev.bytes2gram.core.config.ConfigProvider;
import dev.bytes2gram.core.config.FrameworkConfig;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import org.openqa.selenium.BuildInfo;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Writes {@code environment.properties} into the Allure results directory so the report shows what
 * the run was executed against. Registered via {@code META-INF/services}.
 */
public class EnvironmentWriter implements ISuiteListener {

  @Override
  public void onStart(ISuite suite) {
    FrameworkConfig config = ConfigProvider.get();
    Properties env = new Properties();
    env.setProperty("Environment", ConfigProvider.env());
    env.setProperty("Browser", System.getProperty("browser", config.browser()));
    env.setProperty("Headless", String.valueOf(config.headless()));
    env.setProperty(
        "Grid",
        config.gridUrl() == null || config.gridUrl().isBlank() ? "local" : config.gridUrl());
    env.setProperty("Base URL", Objects.toString(config.baseUrl(), ""));
    env.setProperty("API base URL", Objects.toString(config.apiBaseUrl(), ""));
    env.setProperty("Selenium", new BuildInfo().getReleaseLabel());
    env.setProperty("Java", System.getProperty("java.version"));
    env.setProperty("OS", System.getProperty("os.name") + " " + System.getProperty("os.arch"));

    Path dir = resultsDirectory();
    try {
      Files.createDirectories(dir);
      try (Writer out = Files.newBufferedWriter(dir.resolve("environment.properties"))) {
        env.store(out, null);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Could not write Allure environment.properties", e);
    }
  }

  /** Same lookup Allure uses: system property, then classpath allure.properties. */
  private static Path resultsDirectory() {
    String key = "allure.results.directory";
    String dir = System.getProperty(key);
    if (dir == null) {
      Properties allure = new Properties();
      try (InputStream in =
          EnvironmentWriter.class.getClassLoader().getResourceAsStream("allure.properties")) {
        if (in != null) {
          allure.load(in);
        }
      } catch (IOException e) {
        throw new UncheckedIOException("Could not read allure.properties", e);
      }
      dir = allure.getProperty(key, "allure-results");
    }
    return Path.of(dir);
  }
}
