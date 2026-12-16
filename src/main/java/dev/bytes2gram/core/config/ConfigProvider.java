package dev.bytes2gram.core.config;

import dev.bytes2gram.core.exceptions.ConfigurationException;
import org.aeonbits.owner.ConfigFactory;

/**
 * Loads {@link FrameworkConfig} once per JVM. The instance is immutable after loading, so it is
 * safe to share across parallel test threads.
 */
public final class ConfigProvider {
  /** Environment used when {@code -Denv} is not given. */
  public static final String DEFAULT_ENV = "qa";

  private static final String ENV = System.getProperty("env", DEFAULT_ENV);
  private static final FrameworkConfig CONFIG = load();

  private ConfigProvider() {}

  public static FrameworkConfig get() {
    return CONFIG;
  }

  /** The active environment name (dev, qa, stage, ...). */
  public static String env() {
    return ENV;
  }

  /** Returns {@code value}, or fails with a message naming the missing key. */
  public static String require(String value, String key) {
    if (value == null || value.isBlank()) {
      throw new ConfigurationException(
          "Missing configuration '%s' for env '%s': set it in config/%s.properties or pass -D%s=..."
              .formatted(key, ENV, ENV, key));
    }
    return value;
  }

  private static FrameworkConfig load() {
    if (ConfigProvider.class.getClassLoader().getResource("config/" + ENV + ".properties")
        == null) {
      throw new ConfigurationException(
          "No config/%s.properties on the classpath for -Denv=%s".formatted(ENV, ENV));
    }
    ConfigFactory.setProperty("env", ENV);
    return ConfigFactory.create(FrameworkConfig.class);
  }
}
