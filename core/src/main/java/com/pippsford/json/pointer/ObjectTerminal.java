package com.pippsford.json.pointer;

import com.pippsford.json.exception.NoSuchValueException;
import com.pippsford.json.exception.PointerMismatchException;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;
import java.util.Objects;

/**
 * A terminal entry in a path which references an object key.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
class ObjectTerminal implements PathElement {

  protected final String key;

  protected final String path;


  public ObjectTerminal(String path, String key) {
    this.path = path;
    this.key = key;
  }


  @Override
  public void add(@Nonnull JsonArray target, @Nonnull JsonValue value) {
    throw needObject();
  }


  @Override
  public void add(@Nonnull JsonObject target, @Nonnull JsonValue value) {
    target.put(key, value);
  }


  @Override
  public boolean contains(@Nonnull PathElement other) {
    // keys must match
    return Objects.equals(key, other.getKey());
  }


  @Override
  public boolean containsValue(@Nonnull JsonArray target) {
    throw needObject();
  }


  @Override
  public boolean containsValue(@Nonnull JsonObject target) {
    return target.containsKey(key);
  }


  @Override
  public void copy(@Nonnull JsonArray source, @Nonnull JsonArray target) {
    // No way this can match.
  }


  @Override
  public void copy(@Nonnull JsonObject source, @Nonnull JsonObject target) {
    JsonValue value = source.get(key);
    if (value != null) {
      target.put(key, value);
    }
  }


  @Override
  public PathElement getChild() {
    return null;
  }


  @Override
  public int getIndex() {
    return -1;
  }


  @Nonnull
  @Override
  public String getKey() {
    return key;
  }


  @Nonnull
  @Override
  public JsonValue getValue(JsonArray target) {
    throw needObject();
  }


  @Nonnull
  @Override
  public JsonValue getValue(@Nonnull JsonObject target) {
    JsonValue jv = target.get(key);
    if (jv == null) {
      throw new NoSuchValueException(path);
    }
    return jv;
  }


  @Override
  public boolean isArrayType() {
    return false;
  }


  private PointerMismatchException needObject() {
    return new PointerMismatchException("JSON object required", path, ValueType.OBJECT, ValueType.ARRAY);
  }


  @Override
  public JsonValue optValue(JsonArray target) {
    return null;
  }


  @Override
  public JsonValue optValue(JsonObject target) {
    return target.get(key);
  }


  @Override
  public void remove(JsonArray target) {
    throw needObject();
  }


  @Override
  public void remove(JsonObject target) {
    JsonValue jv = target.remove(key);
    if (jv == null) {
      throw new NoSuchValueException(path);
    }
  }


  @Override
  public void replace(JsonArray target, JsonValue value) {
    throw needObject();
  }


  @Override
  public void replace(JsonObject target, JsonValue value) {
    JsonValue jv = target.put(key, value);
    if (jv == null) {
      throw new NoSuchValueException(path);
    }
  }


  @Nonnull
  @Override
  public ResultOfAdd testAdd(@Nonnull JsonArray target) {
    return ResultOfAdd.FAIL;
  }


  @Nonnull
  @Override
  public ResultOfAdd testAdd(@Nonnull JsonObject target) {
    return target.containsKey(key) ? ResultOfAdd.UPDATE : ResultOfAdd.CREATE;
  }

}
