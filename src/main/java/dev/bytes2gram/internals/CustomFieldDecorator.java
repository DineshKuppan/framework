package dev.bytes2gram.internals;

import dev.bytes2gram.elements.Element;
import java.lang.reflect.Field;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.DefaultElementLocatorFactory;
import org.openqa.selenium.support.pagefactory.DefaultFieldDecorator;
import org.openqa.selenium.support.pagefactory.ElementLocator;

public class CustomFieldDecorator extends DefaultFieldDecorator {
  private ElementFactory elementFactory = new CustomElementFactory();

  public CustomFieldDecorator(SearchContext context) {
    super(new DefaultElementLocatorFactory(context));
  }

  @Override
  public Object decorate(ClassLoader loader, Field field) {
    ElementLocator locator = factory.createLocator(field);
    WebElement wrappedElement = proxyForLocator(loader, locator);
    if (Element.class.isAssignableFrom(field.getType())) {
      return decorateElement(field, wrappedElement);
    }
    return super.decorate(loader, field);
  }

  private Object decorateElement(final Field field, final WebElement wrappedElement) {
    return elementFactory.create((Class<? extends Element>) field.getType(), wrappedElement);
  }
}
