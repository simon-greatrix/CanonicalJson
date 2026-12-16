package com.pippsford.json;

import com.pippsford.json.exception.IncorrectTypeException;
import com.pippsford.json.io.CJReader;
import com.pippsford.json.io.ReaderFactory;
import com.pippsford.json.io.Utf8Appendable;
import com.pippsford.json.io.WriterFactory;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.numbers.NumberParser;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.json.JsonWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * JSON values in canonical form.
 *
 * @author Simon Greatrix on 08/01/2020.
 */
@SuppressWarnings("checkstyle:OverloadMethodsDeclarationOrder")
public interface Canonical extends JsonValue, FormattedJson, Serializable {

  /**
   * Test for whether a value is a Boolean. The ValueType enumeration distinguishes between true and false, but there are times we want either.
   */
  Set<ValueType> IS_BOOLEAN = Collections.unmodifiableSet(EnumSet.of(ValueType.TRUE, ValueType.FALSE));

  /**
   * Set of structure types.
   */
  Set<ValueType> IS_STRUCTURE = Collections.unmodifiableSet(EnumSet.of(ValueType.OBJECT, ValueType.ARRAY));

  /**
   * Create a Canonical from a JsonValue. If at all possible, the original object is returned.
   *
   * @param value the value
   *
   * @return the Canonical
   */
  @Nonnull
  static Canonical cast(@Nullable JsonValue value) {
    return CanonicalCreator.cast(value);
  }

  /**
   * Create a Canonical from a JsonValue. If at all possible, the original object is returned.
   *
   * @param value the value
   *
   * @return the Canonical
   */
  @Nonnull
  static Canonical cast(@Nullable Object value) {
    if (value == null) {
      return CJNull.NULL;
    }
    if (value instanceof Canonical) {
      return (Canonical) value;
    }
    if (value instanceof JsonValue) {
      return cast((JsonValue) value);
    }
    return create(value);
  }

  /**
   * Do the best effort conversion of any object to a Canonical, creating a new Primitive to represent the values where appropriate.
   *
   * @param value the value
   *
   * @return the Canonical
   */
  @Nonnull
  static Canonical create(@Nullable Object value) {
    return CanonicalCreator.create(value);
  }

  /**
   * Return an empty structure of the same type is the example.
   *
   * @param example the example
   * @param <T>     the desired type
   *
   * @return the empty structure
   */
  @SuppressWarnings("unchecked")
  @Nonnull
  static <T extends JsonStructure> T createEmpty(@Nonnull T example) {
    //noinspection ConstantValue
    if (example == null) {
      throw new IncorrectTypeException(IS_STRUCTURE, ValueType.NULL);
    }
    return switch (example.getValueType()) {
      case ARRAY -> (T) EMPTY_JSON_ARRAY;
      case OBJECT -> (T) EMPTY_JSON_OBJECT;
      default -> throw new IncorrectTypeException(IS_STRUCTURE, example.getValueType());
    };
  }

  /**
   * Extract the contained value from a JsonValue. Note: arrays and objects are fully converted.
   *
   * @param jv the JSON value
   *
   * @return the contained value
   */
  @Nullable
  static Object getValue(@Nullable JsonValue jv) {
    return CanonicalCreator.getValue(jv);
  }

  /**
   * Get the value enclosed in a JSON value.
   *
   * @param reqType      the required type
   * @param jv           the JSON value
   * @param defaultValue the default value to return if the value is missing or not the correct type
   * @param <T>          the required type
   *
   * @return the value if possible, otherwise the default
   */
  @Nullable
  static <T> T getValue(@Nonnull Class<T> reqType, @Nullable JsonValue jv, @Nullable T defaultValue) {
    Object value = getValue(jv);
    if (reqType.isInstance(value)) {
      return reqType.cast(value);
    }
    return defaultValue;
  }

  /**
   * Get the value enclosed in a JSON value.
   *
   * @param reqType the required type
   * @param jv      the JSON value
   * @param <T>     the required type
   *
   * @return the value if possible (will be null if jv is null)
   * @throws ClassCastException if the value is not of the required type
   */
  @Nullable
  static <T> T getValue(@Nonnull Class<T> reqType, @Nullable JsonValue jv) {
    return reqType.cast(getValue(jv));
  }

  /**
   * Test if the value is an array.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is an array
   */
  static boolean isArray(@Nullable JsonValue jv) {
    return jv != null && jv.getValueType() == ValueType.ARRAY;
  }

  /**
   * Test if the value is a Boolean.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is an array
   */
  static boolean isBoolean(@Nullable JsonValue jv) {
    return (jv != null) && (jv.getValueType() == ValueType.TRUE || jv.getValueType() == ValueType.FALSE);
  }

  /**
   * Test if the value is a JSON null.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is a JSON null
   */
  static boolean isNull(@Nullable JsonValue jv) {
    return jv != null && jv.getValueType() == ValueType.NULL;
  }

  /**
   * Test if the value is a number.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is a number
   */
  static boolean isNumber(@Nullable JsonValue jv) {
    return jv != null && jv.getValueType() == ValueType.NUMBER;
  }

  /**
   * Test if the value is a JSON object.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is an array
   */
  static boolean isObject(@Nullable JsonValue jv) {
    return jv != null && jv.getValueType() == ValueType.OBJECT;
  }

  /**
   * Test if the value is a string.
   *
   * @param jv the value
   *
   * @return true if the value is not null and is an array
   */
  static boolean isString(@Nullable JsonValue jv) {
    return jv != null && jv.getValueType() == ValueType.STRING;
  }

  /**
   * Convert any number to a BigDecimal.
   *
   * @param n the number
   *
   * @return the BigDecimal (or null if n is null)
   */
  @Nullable
  static BigDecimal toBigDecimal(@Nullable Number n) {
    if (n == null) {
      return null;
    }
    if (n instanceof BigDecimal) {
      return (BigDecimal) n;
    }
    if (n instanceof BigInteger) {
      return new BigDecimal((BigInteger) n);
    }
    if (NumberParser.isPrimitiveIntegerType(n)) {
      return BigDecimal.valueOf(n.longValue());
    }
    if (n instanceof Double || n instanceof Float) {
      return BigDecimal.valueOf(n.doubleValue());
    }

    // unknown numeric type
    return new BigDecimal(n.toString());
  }

  /**
   * Convert any number to a BigInteger, possibly losing precision in the conversion.
   *
   * @param n the number
   *
   * @return the BigInteger, or null if n is null.
   */
  @Nullable
  static BigInteger toBigInteger(@Nullable Number n) {
    if (n == null) {
      return null;
    }
    if (n instanceof BigInteger) {
      return (BigInteger) n;
    }
    if (n instanceof BigDecimal) {
      return ((BigDecimal) n).toBigInteger();
    }
    if (NumberParser.isPrimitiveIntegerType(n)) {
      return BigInteger.valueOf(n.longValue());
    }
    return new BigDecimal(n.toString()).toBigInteger();
  }

  /**
   * Get the canonical JSON representation of the specified value.
   *
   * @param value the value
   *
   * @return the canonical JSON
   */
  @Nonnull
  static String toCanonicalString(@Nullable Canonical value) {
    return (value != null) ? value.toCanonicalString() : CJNull.NULL.toCanonicalString();
  }

  /**
   * Convert text to a JSON Array.
   *
   * @param text the text to convert
   *
   * @return the JSON
   */
  @Nonnull
  static CJArray toJsonArray(@Nonnull String text) {
    try (
        CJReader reader = ReaderFactory.STANDARD.createReader(new StringReader(text))
    ) {
      return reader.readArray();
    }
  }

  /**
   * Convert text to a JSON Object.
   *
   * @param text the text to convert
   *
   * @return the JSON
   */
  @Nonnull
  static CJObject toJsonObject(@Nonnull String text) {
    try (
        CJReader reader = ReaderFactory.STANDARD.createReader(new StringReader(text))
    ) {
      return reader.readObject();
    }
  }

  /**
   * Get a pretty JSON representation of the specified value.
   *
   * @param value the value
   *
   * @return the pretty JSON
   */
  @Nonnull
  static String toPrettyString(@Nullable Canonical value) {
    return (value != null) ? value.toPrettyString() : CJNull.NULL.toPrettyString();
  }

  /**
   * Convert any JSON to text.
   *
   * @param value the JSON value
   *
   * @return the textual representation
   */
  @Nonnull
  static String toText(@Nullable JsonValue value) {
    if (value == null) {
      return CJNull.NULL.toCanonicalString();
    }

    StringWriter sw = new StringWriter();
    try (
        JsonWriter jw = WriterFactory.STANDARD.createWriter(sw)
    ) {
      jw.write(value);
    }
    return sw.toString();
  }

  @Override
  @Nonnull
  default CJArray asJsonArray() {
    try {
      return (CJArray) this;
    } catch (ClassCastException c) {
      IncorrectTypeException e = new IncorrectTypeException(ValueType.ARRAY, getValueType());
      e.initCause(c);
      throw e;
    }
  }


  @Override
  @Nonnull
  default CJObject asJsonObject() {
    try {
      return (CJObject) this;
    } catch (ClassCastException c) {
      IncorrectTypeException e = new IncorrectTypeException(ValueType.OBJECT, getValueType());
      e.initCause(c);
      throw e;
    }
  }


  /**
   * Get a copy of this. If this is immutable, then returns this. Otherwise, returns a deep copy.
   *
   * @return a copy of this
   */
  @Nonnull
  Canonical copy();


  /**
   * Get the value encapsulated by this instance.
   *
   * @return the value
   */
  @SuppressWarnings("checkstyle:OverloadMethodsDeclarationOrder")
  @Nullable
  Object getValue();


  /**
   * Get the value encapsulated by this instance.
   *
   * @param <T>          required type
   * @param reqType      the required type
   * @param defaultValue default value if type is not correct
   *
   * @return the value
   */
  @SuppressWarnings("checkstyle:OverloadMethodsDeclarationOrder")
  @Nullable
  <T> T getValue(@Nonnull Class<T> reqType, @Nullable T defaultValue);


  /**
   * Get the value encapsulated by this primitive. Throws a ClassCastException if the type is incorrect.
   *
   * @param <T>     required type
   * @param reqType the required type
   *
   * @return the value
   */
  @Nullable
  <T> T getValueSafe(@Nonnull Class<T> reqType);


  /**
   * Create the canonical textual JSON representation of this.
   *
   * @return the canonical JSON.
   */
  @Nonnull
  default String toCanonicalString() {
    return toString();
  }


  /**
   * Create the pretty JSON representation of this.
   *
   * @return the pretty JSON
   */
  @Nonnull
  default String toPrettyString() {
    return toString();
  }


  /**
   * Write this to the specified stream in UTF-8.
   *
   * @param out the stream
   *
   * @throws IOException if the write fails
   */
  default void writeTo(@Nonnull OutputStream out) throws IOException {
    Utf8Appendable utf8Appendable = new Utf8Appendable(out);
    writeTo(utf8Appendable);
    utf8Appendable.finish();
  }


  /**
   * Write this to the specified writer.
   *
   * @param writer the writer
   *
   * @throws IOException if writing fails
   */
  void writeTo(@Nonnull Appendable writer) throws IOException;

}
