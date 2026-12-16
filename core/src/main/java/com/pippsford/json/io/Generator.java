package com.pippsford.json.io;

import com.pippsford.json.Canonical;
import com.pippsford.json.primitive.CJNull;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonValue;
import jakarta.json.stream.JsonGenerator;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * A JSON generator implementation that directs the convenience methods to the necessary ones.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
public interface Generator<GeneratorType extends Generator<GeneratorType>> extends JsonGenerator {

  /**
   * Write the end of a JSON structure.
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType end() {
    return writeEnd();
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, @Nullable String value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, @Nullable BigInteger value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, @Nullable BigDecimal value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, int value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, long value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, double value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, boolean value) {
    return write(name, value);
  }

  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, @Nullable JsonValue value) {
    return write(name, value);
  }


  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the key
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entry(@Nonnull String name, @Nullable Canonical value) {
    return write(name, value);
  }


  /**
   * Write a null entry with the given key.
   *
   * @param name the key
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType entryNull(@Nonnull String name) {
    return writeNull(name);
  }


  /**
   * Write an object key.
   *
   * @param name the key
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType key(@Nonnull String name) {
    return writeKey(name);
  }


  /**
   * Write the start of an array with the given key.
   *
   * @param name the key
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType startArray(@Nonnull String name) {
    return writeStartArray(name);
  }


  /**
   * Write the start of an array.
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType startArray() {
    return writeStartArray();
  }


  /**
   * Write the start of an object with the give key.
   *
   * @param name the key
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType startObject(@Nonnull String name) {
    return writeStartObject(name);
  }


  /**
   * Write the start of an object.
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType startObject() {
    return writeStartObject();
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(@Nullable JsonValue value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(@Nullable String value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(@Nullable BigDecimal value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(@Nullable BigInteger value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(int value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(long value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(double value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(boolean value) {
    return write(value);
  }

  /**
   * Write a value.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType value(@Nullable Canonical value) {
    return write(value);
  }


  /**
   * Write a null value.
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType valueNull() {
    return writeNull();
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nullable JsonValue value) {
    return write(Canonical.cast(value));
  }


  /**
   * Write the specified JSON value in the current context.
   *
   * @param value the value to write
   *
   * @return this generator
   */
  @Nonnull
  GeneratorType write(@Nullable Canonical value);


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, @Nullable String value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, @Nullable BigInteger value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, @Nullable BigDecimal value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, int value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, long value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, double value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, boolean value) {
    return writeKey(name).write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nullable String value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nullable BigDecimal value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nullable BigInteger value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(int value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(long value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(double value) {
    return write(Canonical.create(value));
  }


  @Override
  @Nonnull
  default GeneratorType write(@Nonnull String name, @Nullable JsonValue value) {
    return writeKey(name).write(value);
  }


  /**
   * Write a JSON name/value pair in the current object context.
   *
   * @param name  the name
   * @param value the value
   *
   * @return this generator
   */
  @Nonnull
  default GeneratorType write(@Nonnull String name, @Nullable Canonical value) {
    return writeKey(name).write(value);
  }


  @Nonnull
  @Override
  default GeneratorType write(boolean value) {
    return write(Canonical.create(value));
  }


  @Nonnull
  @Override
  GeneratorType writeEnd();


  @Nonnull
  @Override
  GeneratorType writeKey(@Nonnull String name);


  @Nonnull
  @Override
  default GeneratorType writeNull(@Nonnull String name) {
    return writeKey(name).write(CJNull.NULL);
  }


  @Nonnull
  @Override
  default GeneratorType writeNull() {
    return write(CJNull.NULL);
  }


  @Nonnull
  @Override
  GeneratorType writeStartArray();


  @Nonnull
  @Override
  default GeneratorType writeStartArray(@Nonnull String name) {
    return writeKey(name).writeStartArray();
  }


  @Nonnull
  @Override
  GeneratorType writeStartObject();


  @Nonnull
  @Override
  default GeneratorType writeStartObject(@Nonnull String name) {
    return writeKey(name).writeStartObject();
  }

}
