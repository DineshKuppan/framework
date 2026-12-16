package dev.bytes2gram.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import dev.bytes2gram.api.clients.HttpBinClient;
import dev.bytes2gram.api.models.BearerResponse;
import dev.bytes2gram.api.models.Book;
import dev.bytes2gram.api.models.EchoResponse;
import dev.bytes2gram.core.api.BearerTokenAuth;
import dev.bytes2gram.core.api.Token;
import dev.bytes2gram.core.config.ConfigProvider;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("API")
@Feature("httpbin sample service")
public class HttpBinApiTest {
  private final HttpBinClient anonymous = new HttpBinClient();

  @DataProvider(parallel = true)
  public Object[][] books() {
    return new Object[][] {
      {new Book("Dune", "Frank Herbert", 1965)},
      {new Book("Neuromancer", "William Gibson", 1984)},
      {new Book("Hyperion", "Dan Simmons", 1989)},
    };
  }

  @Test(dataProvider = "books")
  @Story("Echo")
  @Severity(SeverityLevel.CRITICAL)
  public void echoReturnsTheJsonBodyThatWasSent(Book book) {
    EchoResponse echo = anonymous.echo(book);

    assertThat(echo.method()).isEqualTo("POST");
    assertThat(echo.json()).isEqualTo(book);
  }

  @Test
  @Story("Authentication")
  @Severity(SeverityLevel.CRITICAL)
  public void bearerTokenIsSentAndFetchedOnlyOnce() {
    AtomicInteger fetches = new AtomicInteger();
    // Sample token issuer: a real suite would call its login/OAuth endpoint here.
    String token = "sample-" + UUID.randomUUID();
    HttpBinClient client =
        new HttpBinClient(
            new BearerTokenAuth(
                ConfigProvider.env() + ":" + token,
                () -> {
                  fetches.incrementAndGet();
                  return new Token(token, Instant.now().plus(1, ChronoUnit.HOURS));
                }));

    BearerResponse first = client.bearer();
    BearerResponse second = client.bearer();

    assertThat(first.authenticated()).isTrue();
    assertThat(first.token()).isEqualTo(token);
    assertThat(second.token()).isEqualTo(token);
    assertThat(fetches).as("token fetches").hasValue(1);
  }

  @Test
  @Story("Authentication")
  public void requestWithoutTokenIsRejected() {
    assertThat(anonymous.get("/bearer").statusCode()).isEqualTo(401);
  }

  @Test
  @Story("Errors")
  public void unknownResourceReturns404() {
    assertThat(anonymous.get("/status/404").statusCode()).isEqualTo(404);
  }
}
