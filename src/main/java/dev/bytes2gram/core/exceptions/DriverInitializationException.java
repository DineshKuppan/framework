package dev.bytes2gram.core.exceptions;

/** A WebDriver session could not be started. */
public class DriverInitializationException extends FrameworkException {
  public DriverInitializationException(String message, Throwable cause) {
    super(message, cause);
  }
}
