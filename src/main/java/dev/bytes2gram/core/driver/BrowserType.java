package dev.bytes2gram.core.driver;

import dev.bytes2gram.core.exceptions.ConfigurationException;
import java.util.Arrays;
import java.util.Locale;

public enum BrowserType {
  CHROME,
  FIREFOX,
  EDGE,
  SAFARI;

  /** Parses a browser name case-insensitively, failing fast on unknown names. */
  public static BrowserType from(String name) {
    if (name == null || name.isBlank()) {
      throw new ConfigurationException("Browser name is empty");
    }
    try {
      return valueOf(name.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new ConfigurationException(
          "Unknown browser '%s'; expected one of %s"
              .formatted(name, Arrays.toString(values()).toLowerCase(Locale.ROOT)),
          e);
    }
  }
}
