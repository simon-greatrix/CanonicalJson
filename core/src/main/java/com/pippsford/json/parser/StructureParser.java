package com.pippsford.json.parser;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.io.Location;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;
import jakarta.json.stream.JsonLocation;
import jakarta.json.stream.JsonParser.Event;
import java.math.BigDecimal;
import java.util.Map.Entry;
import java.util.stream.Stream;

/**
 * Parse a JSON structure.
 *
 * @author Simon Greatrix on 15/01/2020.
 */
public class StructureParser extends BaseIterator<Event> implements CJParser {

  private WalkingParser delegate;

  private Event firstEvent;

  /** The last event returned by next(). */
  private Event lastEvent = null;

  /** Tag for the current structure. */
  private StructureTag structureTag = new StructureTag(null);


  /**
   * New instance generating events from walking a JSON object.
   *
   * @param obj the object to walk
   */
  public StructureParser(JsonObject obj) {
    delegate = new ObjectWalker(null, obj);
    firstEvent = Event.START_OBJECT;
  }


  /**
   * New instance generating events from walking a JSON array.
   *
   * @param array the array to walk
   */
  public StructureParser(JsonArray array) {
    delegate = new ArrayWalker(null, array);
    firstEvent = Event.START_ARRAY;
  }


  /**
   * New instance generating events from walking a JSON structure.
   *
   * @param structure the structure to walk
   */
  public StructureParser(JsonStructure structure) {
    switch (structure.getValueType()) {
      case OBJECT:
        delegate = new ObjectWalker(null, (JsonObject) structure);
        firstEvent = Event.START_OBJECT;
        break;
      case ARRAY:
        delegate = new ArrayWalker(null, (JsonArray) structure);
        firstEvent = Event.START_ARRAY;
        break;
      default:
        throw new IllegalArgumentException("Invalid structure type " + structure.getValueType());
    }
  }


  @Override
  protected boolean checkNext() {
    if (firstEvent != null) {
      return true;
    }
    return (delegate != null) && delegate.hasNext();
  }


  private void checkState(Event required) {
    if (required != lastEvent) {
      throw new IllegalStateException("State must be " + required + ", not " + lastEvent);
    }
  }


  @Override
  public void close() {
    hasNextCalled = true;
    nextExists = false;
    delegate = null;
  }


  @Override
  protected Event fetchNext() {
    if (firstEvent != null) {
      Event event = firstEvent;
      lastEvent = event;
      firstEvent = null;
      return event;
    }
    Event event = delegate.next();
    switch (event) {
      case END_ARRAY: // falls through
      case END_OBJECT:
        structureTag = structureTag.parent();
        delegate = delegate.getParent();
        break;
      case START_ARRAY: {
        CJArray array = delegate.getArray();
        delegate = new ArrayWalker(delegate, array);
        structureTag = new StructureTag(structureTag);
        break;
      }
      case START_OBJECT: {
        CJObject object = delegate.getObject();
        delegate = new ObjectWalker(delegate, object);
        structureTag = new StructureTag(structureTag);
        break;
      }
      default:
        // do nothing
        break;
    }
    lastEvent = event;
    return event;
  }


  @Nonnull
  @Override
  public CJArray getArray() {
    checkState(Event.START_ARRAY);
    delegate = delegate.getParent();
    return delegate.getArray();
  }


  @Override
  @Nonnull
  public Stream<JsonValue> getArrayStream() {
    checkState(Event.START_ARRAY);
    return new ArrayIterator(this::getTag, this).asStream();
  }


  @Override
  @Nonnull
  public BigDecimal getBigDecimal() {
    return delegate.getBigDecimal();
  }


  @Override
  public int getInt() {
    return delegate.getInt();
  }


  @Override
  @Nonnull
  public JsonLocation getLocation() {
    return Location.UNSET;
  }


  @Override
  public long getLong() {
    return delegate.getLong();
  }


  @Nonnull
  @Override
  public CJObject getObject() {
    checkState(Event.START_OBJECT);
    delegate = delegate.getParent();
    return delegate.getObject();
  }


  @Override
  @Nonnull
  public Stream<Entry<String, JsonValue>> getObjectStream() {
    checkState(Event.START_OBJECT);
    return new ObjectIterator(this::getTag, this).asStream();
  }


  @Override
  @Nonnull
  public String getString() {
    return delegate.getString();
  }


  StructureTag getTag() {
    return structureTag;
  }


  @Nonnull
  @Override
  public Canonical getValue() {
    return delegate.getValue();
  }


  @Override
  @Nonnull
  public Stream<JsonValue> getValueStream() {
    if (firstEvent != null) {
      return Stream.<JsonValue>builder().add(delegate.primaryObject()).build();
    }
    throw new IllegalStateException("Not in root context");
  }


  @Override
  public boolean isIntegralNumber() {
    return delegate.isIntegralNumber();
  }


  @Override
  public void skipArray() {
    if (delegate.primaryObject().getValueType() == ValueType.ARRAY) {
      delegate = delegate.getParent();
      structureTag = structureTag.parent();
    }
  }


  @Override
  public void skipObject() {
    if (delegate.primaryObject().getValueType() == ValueType.OBJECT) {
      delegate = delegate.getParent();
      structureTag = structureTag.parent();
    }
  }

}
