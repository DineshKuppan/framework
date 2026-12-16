package dev.bytes2gram.core.api;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

/**
 * Process-wide token cache shared by parallel tests. {@link ConcurrentMap#compute} is atomic per
 * key, so concurrent callers for the same key trigger at most one fetch and different keys never
 * block each other.
 */
public final class TokenCache {
  private static final Duration REFRESH_MARGIN = Duration.ofSeconds(30);
  private static final ConcurrentMap<String, Token> TOKENS = new ConcurrentHashMap<>();

  private TokenCache() {}

  /**
   * Returns a valid token for {@code key} (e.g. {@code "qa:admin"}), fetching a new one if absent
   * or about to expire.
   */
  public static String get(String key, Supplier<Token> fetcher) {
    return TOKENS
        .compute(
            key,
            (k, current) ->
                current == null || current.expiresWithin(REFRESH_MARGIN) ? fetcher.get() : current)
        .value();
  }

  public static void invalidate(String key) {
    TOKENS.remove(key);
  }
}
