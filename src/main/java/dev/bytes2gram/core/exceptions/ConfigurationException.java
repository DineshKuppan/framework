package dev.bytes2gram.core.exceptions;

/** A configuration value is missing or invalid. */
public class ConfigurationException extends FrameworkException {
  public ConfigurationException(String message) {
    super(message);
  }

  public ConfigurationException(String message, Throwable cause) {
    super(message, cause);
  }
}
