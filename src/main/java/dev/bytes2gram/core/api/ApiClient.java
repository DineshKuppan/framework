package dev.bytes2gram.core.api;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import java.util.Objects;

/**
 * Base for service clients. Subclasses expose one method per endpoint, return POJOs or {@code
 * Response}, and contain no assertions. Clients are stateless and safe to share across threads.
 */
public abstract class ApiClient {
  private final AuthProvider auth;

  protected ApiClient() {
    this(AuthProvider.NONE);
  }

  protected ApiClient(AuthProvider auth) {
    this.auth = Objects.requireNonNull(auth, "auth");
  }

  /** A fresh, authenticated request built from {@link RequestSpecFactory#base()}. */
  protected RequestSpecification request() {
    return auth.authenticate(RestAssured.given().spec(RequestSpecFactory.base()));
  }
}
