package com.pippsford.json.parser;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.exception.RecursiveValueException;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonNumber;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;
import jakarta.json.stream.JsonParser.Event;
import java.math.BigDecimal;

/**
 * Walk through a parse returning the events.
 *
 * @author Simon Greatrix on 15/01/2020.
 */
abstract class WalkingParser extends BaseIterator<Event> {

  protected final int size;

  private final WalkingParser parent;

  protected int index = -1;

  private boolean doingContent = true;

  private Event finalEvent;


  protected WalkingParser(WalkingParser parent, int size, Event finalEvent) {
    this.parent = parent;
    this.size = size;
    this.finalEvent = finalEvent;
  }


  @Override
  protected boolean checkNext() {
    if (doingContent) {
      if (isRecursing()) {
        throw new RecursiveValueException(primaryObject().getValueType().name());
      }
      doingContent = checkNextImpl();
      return true;
    }
    return finalEvent != null;
  }


  protected abstract boolean checkNextImpl();


  private void checkType(JsonValue value, ValueType expected) {
    if (value.getValueType() != expected) {
      throw new IllegalStateException("Value is of type " + value.getValueType() + " not " + expected);
    }
  }


  protected Event eventForType(JsonValue value) {
    return switch (value.getValueType()) {
      case OBJECT -> Event.START_OBJECT;
      case ARRAY -> Event.START_ARRAY;
      case STRING -> Event.VALUE_STRING;
      case NUMBER -> Event.VALUE_NUMBER;
      case TRUE -> Event.VALUE_TRUE;
      case FALSE -> Event.VALUE_FALSE;
      case NULL -> Event.VALUE_NULL;

      // Retain default branch in-case the enumeration is changed in the future.
      default -> throw new IllegalStateException("Unknown value type: " + value.getValueType());
    };
  }


  @Override
  protected Event fetchNext() {
    if (doingContent) {
      return fetchNextImpl();
    }
    Event event = finalEvent;
    finalEvent = null;
    return event;
  }


  protected abstract Event fetchNextImpl();


  @Nonnull
  public CJArray getArray() {
    Canonical value = getValue();
    checkType(value, ValueType.ARRAY);
    return (CJArray) value;
  }


  @Nonnull
  public BigDecimal getBigDecimal() {
    return getNumber().bigDecimalValue();
  }


  public int getInt() {
    return getNumber().intValue();
  }


  public long getLong() {
    return getNumber().longValue();
  }


  protected JsonNumber getNumber() {
    JsonValue value = getValue();
    checkType(value, ValueType.NUMBER);
    return (JsonNumber) value;
  }


  @Nonnull
  public CJObject getObject() {
    Canonical value = getValue();
    checkType(value, ValueType.OBJECT);
    return (CJObject) value;
  }


  WalkingParser getParent() {
    return parent;
  }


  @Nonnull
  public String getString() {
    JsonValue value = getValue();
    if (value.getValueType() == ValueType.NUMBER) {
      // We have a primitive, and its toString will return the canonical form of the number
      return value.toString();
    }
    checkType(value, ValueType.STRING);
    return ((JsonString) value).getString();
  }


  protected abstract Canonical getValue();


  public boolean isIntegralNumber() {
    return getNumber().isIntegral();
  }


  /**
   * Call this method immediately after a START_OBJECT or START_ARRAY event to detect if the new structure is an ancestor of itself. Continuing into the
   * structure would start an infinite loop, so the parser will throw a {@link RecursiveValueException} if that happens.
   *
   * @return true if a self-referential structure is detected
   */
  public boolean isRecursing() {
    // It is forbidden to walk into a recursive structure, so we can only detect it before we start the walk.
    if (index != -1) {
      return false;
    }

    // Scan up the structure hierarchy looking for a match
    JsonValue v = primaryObject();
    WalkingParser p = parent;
    while (p != null) {
      if (v == p.primaryObject()) {
        // Found a loop
        return true;
      }
      p = p.parent;
    }

    // Not recursing
    return false;
  }


  abstract JsonValue primaryObject();

}
