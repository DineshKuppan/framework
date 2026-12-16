package dev.bytes2gram.core.exceptions;

/** Base type for errors caused by the framework itself (setup, configuration, lifecycle). */
public class FrameworkException extends RuntimeException {
  public FrameworkException(String message) {
    super(message);
  }

  public FrameworkException(String message, Throwable cause) {
    super(message, cause);
  }
}
