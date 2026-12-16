package dev.bytes2gram.core.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.LoadPolicy;
import org.aeonbits.owner.Config.LoadType;
import org.aeonbits.owner.Config.Sources;

/**
 * Typed framework configuration.
 *
 * <p>Precedence (first wins): {@code -Dkey=value} system property, environment variable, {@code
 * classpath:config/<env>.properties}, {@code @DefaultValue}. Obtain it via {@link
 * ConfigProvider#get()}.
 */
@LoadPolicy(LoadType.MERGE)
@Sources({"system:properties", "system:env", "classpath:config/${env}.properties"})
public interface FrameworkConfig extends Config {

  /** Browser used when a test doesn't name one: chrome, firefox, edge or safari. */
  @Key("browser")
  @DefaultValue("chrome")
  String browser();

  @Key("headless")
  @DefaultValue("false")
  boolean headless();

  /** Selenium Grid / Selenoid hub URL; unset or blank means run browsers locally. */
  @Key("gridUrl")
  String gridUrl();

  /** Base URL of the web application under test. */
  @Key("baseUrl")
  String baseUrl();

  /** Base URL of the API under test. */
  @Key("apiBaseUrl")
  String apiBaseUrl();

  @Key("explicitWaitSeconds")
  @DefaultValue("10")
  int explicitWaitSeconds();
}
