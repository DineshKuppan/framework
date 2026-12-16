package dev.bytes2gram.core.api;

import io.restassured.specification.RequestSpecification;

/** Applies authentication to a request. Clients depend on this abstraction, not a scheme. */
@FunctionalInterface
public interface AuthProvider {
  AuthProvider NONE = spec -> spec;

  RequestSpecification authenticate(RequestSpecification spec);
}
