package dev.bytes2gram.core.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a test method as needing a WebDriver. The framework starts one before the method and quits
 * it afterwards.
 *
 * <p>Browser choice, first wins: {@code -Dbrowser=...}, then {@link #name()}, then the {@code
 * browser} configuration value.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface NeedBrowser {
  /** Browser for this test (chrome, firefox, edge, safari); empty means use configuration. */
  String name() default "";
}
