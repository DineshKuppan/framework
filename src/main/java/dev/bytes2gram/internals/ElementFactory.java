package dev.bytes2gram.internals;

import dev.bytes2gram.elements.Element;
import org.openqa.selenium.WebElement;

public interface ElementFactory {
  <E extends Element> E create(Class<E> clazz, WebElement wrappedElement);
}
