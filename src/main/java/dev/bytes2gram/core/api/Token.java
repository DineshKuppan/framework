package dev.bytes2gram.core.api;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** An access token and when it stops being valid. */
public record Token(String value, Instant expiresAt) {
  public Token {
    Objects.requireNonNull(value, "value");
    Objects.requireNonNull(expiresAt, "expiresAt");
  }

  /** True if the token is expired or will expire within {@code margin}. */
  public boolean expiresWithin(Duration margin) {
    return Instant.now().plus(margin).isAfter(expiresAt);
  }
}
