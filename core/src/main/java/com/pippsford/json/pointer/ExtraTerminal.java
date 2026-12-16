package com.pippsford.json.pointer;

import com.pippsford.json.exception.PointerIndexException;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonValue;

/**
 * Special handling for the '-' terminal.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
class ExtraTerminal extends ObjectTerminal {

  ExtraTerminal(String path) {
    super(path, "-");
  }


  @Override
  public void add(@Nonnull JsonArray target, @Nonnull JsonValue value) {
    target.add(value);
  }


  private PointerIndexException bad(int size) {
    return new PointerIndexException("Array index not yet created.", path, size);
  }


  @Override
  public boolean contains(@Nonnull PathElement other) {
    if (other.isArrayType()) {
      // this is a wildcard match
      return true;
    }

    // keys must match
    return "-".equals(other.getKey());
  }


  @Override
  public boolean containsValue(@Nonnull JsonArray target) {
    return false;
  }


  @Override
  public void copy(@Nonnull JsonArray source, @Nonnull JsonArray target) {
    // works as a wildcard
    int s = source.size();
    while (target.size() < s) {
      target.add(null);
    }
    for (int i = 0; i < s; i++) {
      JsonValue value = source.get(i);
      target.set(i, value);
    }
  }


  @Override
  public int getIndex() {
    return -2;
  }


  @Nonnull
  @Override
  public JsonValue getValue(JsonArray target) {
    throw bad(target.size());
  }


  @Override
  public void remove(JsonArray target) {
    throw bad(target.size());
  }


  @Override
  public void replace(JsonArray target, JsonValue value) {
    throw bad(target.size());
  }


  @Nonnull
  @Override
  public ResultOfAdd testAdd(@Nonnull JsonArray target) {
    return ResultOfAdd.CREATE;
  }

}
