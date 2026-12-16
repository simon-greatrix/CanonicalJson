package com.pippsford.json.pointer;

import com.pippsford.json.exception.PointerIndexException;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonValue;

/**
 * A terminal entry in a path which references an array index, or an object key which looks like a positive integer.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
class ArrayTerminal extends ObjectTerminal {

  private final int index;


  ArrayTerminal(String path, String key) {
    super(path, key);
    index = Integer.parseInt(key);
  }


  @Override
  public void add(@Nonnull JsonArray target, @Nonnull JsonValue value) {
    try {
      target.add(index, value);
    } catch (IndexOutOfBoundsException e) {
      throw badIndex(target.size());
    }
  }


  private PointerIndexException badIndex(int size) {
    return new PointerIndexException("Array index too large.", path, size);
  }


  @Override
  public boolean contains(@Nonnull PathElement other) {
    // indices must match
    return index == other.getIndex();
  }


  @Override
  public boolean containsValue(@Nonnull JsonArray target) {
    return index < target.size();
  }


  @Override
  public void copy(@Nonnull JsonArray source, @Nonnull JsonArray target) {
    while (target.size() <= index) {
      target.add(null);
    }
    if (source.size() <= index) {
      return;
    }

    JsonValue value = source.get(index);
    target.set(index, value);
  }


  @Override
  public int getIndex() {
    return index;
  }


  @Nonnull
  @Override
  public JsonValue getValue(JsonArray target) {
    try {
      return target.get(index);
    } catch (IndexOutOfBoundsException e) {
      throw badIndex(target.size());
    }
  }


  @Override
  public boolean isArrayType() {
    return true;
  }


  @Override
  public JsonValue optValue(JsonArray target) {
    if (0 <= index && index < target.size()) {
      return target.get(index);
    }
    return null;
  }


  @Override
  public void remove(JsonArray target) {
    try {
      target.remove(index);
    } catch (IndexOutOfBoundsException e) {
      throw badIndex(target.size());
    }
  }


  @Override
  public void replace(JsonArray target, JsonValue value) {
    try {
      target.set(index, value);
    } catch (IndexOutOfBoundsException e) {
      throw badIndex(target.size());
    }
  }


  @Nonnull
  @Override
  public ResultOfAdd testAdd(@Nonnull JsonArray target) {
    return (0 < index && index <= target.size()) ? ResultOfAdd.CREATE : ResultOfAdd.FAIL;
  }

}
