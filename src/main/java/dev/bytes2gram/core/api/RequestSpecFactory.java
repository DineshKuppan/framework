package dev.bytes2gram.core.api;

import dev.bytes2gram.core.config.ConfigProvider;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds request specifications. Each call returns a new instance: {@link RequestSpecification} is
 * mutable, so building one per request is what keeps parallel tests from sharing state — no
 * ThreadLocal needed.
 */
public final class RequestSpecFactory {
  private RequestSpecFactory() {}

  /** JSON request against {@code apiBaseUrl}, recorded in Allure and logged when it fails. */
  public static RequestSpecification base() {
    return new RequestSpecBuilder()
        .setBaseUri(ConfigProvider.require(ConfigProvider.get().apiBaseUrl(), "apiBaseUrl"))
        .setContentType(ContentType.JSON)
        .setAccept(ContentType.JSON)
        .addFilter(new AllureRestAssured())
        .log(LogDetail.URI)
        .build();
  }
}
