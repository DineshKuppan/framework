package dev.bytes2gram.core.api;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

/**
 * Transport-level response checks used by clients before deserializing. Business assertions belong
 * in tests, not here.
 */
public final class ResponseSpecs {
  private ResponseSpecs() {}

  /** Any 2xx status. */
  public static ResponseSpecification success() {
    return new ResponseSpecBuilder()
        .expectStatusCode(allOf(greaterThanOrEqualTo(200), lessThan(300)))
        .build();
  }
}
