package com.pippsford.json.builder;

import com.pippsford.json.CJArray;
import com.pippsford.json.FormattedJson;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Builder for JSON arrays.
 *
 * @author Simon Greatrix on 10/01/2020.
 */
public class ArrayBuilder implements JsonArrayBuilder, FormattedJson {

  /** The array being built. */
  private final CJArray array = new CJArray();


  /** New instance. */
  public ArrayBuilder() {
    // nothing to do
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nullable JsonValue value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nullable String value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nullable BigDecimal value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nullable BigInteger value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(long value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(double value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(boolean value) {
    array.add(value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nonnull JsonObjectBuilder builder) {
    array.add(builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(@Nonnull JsonArrayBuilder builder) {
    array.add(builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nullable JsonValue value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nullable String value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nullable BigDecimal value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nullable BigInteger value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, int value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, long value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, double value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, boolean value) {
    array.add(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nonnull JsonObjectBuilder builder) {
    array.add(index, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder add(int index, @Nonnull JsonArrayBuilder builder) {
    array.add(index, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder addAll(@Nonnull JsonArrayBuilder builder) {
    array.addAll(builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder addNull() {
    array.addNull();
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder addNull(int index) {
    array.addNull(index);
    return this;
  }


  @Override
  @Nonnull
  public CJArray build() {
    return array;
  }


  @Override
  @Nonnull
  public ArrayBuilder remove(int index) {
    array.remove(index);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nullable JsonValue value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nullable String value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nullable BigDecimal value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nullable BigInteger value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, int value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, long value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, double value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, boolean value) {
    array.set(index, value);
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nonnull JsonObjectBuilder builder) {
    array.set(index, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder set(int index, @Nonnull JsonArrayBuilder builder) {
    array.set(index, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ArrayBuilder setNull(int index) {
    array.setNull(index);
    return this;
  }


  @Nonnull
  @Override
  public String toCanonicalString() {
    return array.toCanonicalString();
  }


  @Nonnull
  @Override
  public String toPrettyString() {
    return array.toPrettyString();
  }


  @Override
  public String toString() {
    return array.toString();
  }

}
