package dev.bytes2gram.api.clients;

import dev.bytes2gram.api.models.BearerResponse;
import dev.bytes2gram.api.models.Book;
import dev.bytes2gram.api.models.EchoResponse;
import dev.bytes2gram.core.api.ApiClient;
import dev.bytes2gram.core.api.AuthProvider;
import dev.bytes2gram.core.api.ResponseSpecs;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/** Sample client for https://httpbin.org (D5). Replace with clients for your own services. */
public class HttpBinClient extends ApiClient {

  public HttpBinClient() {
    super();
  }

  public HttpBinClient(AuthProvider auth) {
    super(auth);
  }

  @Step("POST /anything with {book}")
  public EchoResponse echo(Book book) {
    return request()
        .body(book)
        .post("/anything")
        .then()
        .spec(ResponseSpecs.success())
        .extract()
        .as(EchoResponse.class);
  }

  @Step("GET /bearer")
  public BearerResponse bearer() {
    return request()
        .get("/bearer")
        .then()
        .spec(ResponseSpecs.success())
        .extract()
        .as(BearerResponse.class);
  }

  /** Raw response, for tests that assert on error statuses. */
  @Step("GET {path}")
  public Response get(String path) {
    return request().get(path);
  }
}
