package dev.bytes2gram.core.api;

import io.restassured.specification.RequestSpecification;
import java.util.Objects;
import java.util.function.Supplier;

/** {@code Authorization: Bearer <token>}, with the token cached in {@link TokenCache}. */
public final class BearerTokenAuth implements AuthProvider {
  private final String cacheKey;
  private final Supplier<Token> fetcher;

  /**
   * @param cacheKey identifies the credential, e.g. {@code env + ":" + user}
   * @param fetcher obtains a fresh token (login / OAuth call) when the cached one is missing or
   *     expiring
   */
  public BearerTokenAuth(String cacheKey, Supplier<Token> fetcher) {
    this.cacheKey = Objects.requireNonNull(cacheKey, "cacheKey");
    this.fetcher = Objects.requireNonNull(fetcher, "fetcher");
  }

  @Override
  public RequestSpecification authenticate(RequestSpecification spec) {
    return spec.auth().oauth2(TokenCache.get(cacheKey, fetcher));
  }
}
