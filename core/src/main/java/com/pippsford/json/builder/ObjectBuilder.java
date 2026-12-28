package com.pippsford.json.builder;

import com.pippsford.json.CJObject;
import com.pippsford.json.FormattedJson;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * A builder for JSON Objects.
 *
 * @author Simon Greatrix on 10/01/2020.
 */
public class ObjectBuilder implements JsonObjectBuilder, FormattedJson {

  private final CJObject object = new CJObject();


  /** New instance. */
  public ObjectBuilder() {
    // default constructor
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nullable JsonValue value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nullable String value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nullable BigInteger value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nullable BigDecimal value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, int value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, long value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, double value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, boolean value) {
    object.put(name, value);
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nonnull JsonObjectBuilder builder) {
    object.put(name, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder add(@Nonnull String name, @Nonnull JsonArrayBuilder builder) {
    object.put(name, builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder addAll(@Nonnull JsonObjectBuilder builder) {
    object.putAll(builder.build());
    return this;
  }


  @Override
  @Nonnull
  public ObjectBuilder addNull(@Nonnull String name) {
    object.put(name);
    return this;
  }


  @Override
  @Nonnull
  public CJObject build() {
    return object;
  }


  @Override
  @Nonnull
  public ObjectBuilder remove(@Nonnull String name) {
    object.remove(name);
    return this;
  }


  @Nonnull
  @Override
  public String toCanonicalString() {
    return object.toCanonicalString();
  }


  @Nonnull
  @Override
  public String toPrettyString() {
    return object.toPrettyString();
  }


  @Override
  public String toString() {
    return object.toString();
  }

}
