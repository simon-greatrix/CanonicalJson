package com.pippsford.json.exception;

import com.pippsford.json.primitive.CJString;
import jakarta.json.JsonValue.ValueType;
import java.io.Serial;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Exception thrown when at attempt to retrieve a required datum from a JObject or JArray fails because the datum is missing. The jakarta.json API requires that
 * this extends from NullPointerException.
 */
public class MissingItemException extends NullPointerException {

  private static final Set<ValueType> ALL = Collections.unmodifiableSet(EnumSet.allOf(ValueType.class));

  private static final String MESSAGE = "Item at %s was missing and should have had type %s";

  @Serial
  private static final long serialVersionUID = 1L;

  /** The expected types. */
  private final Set<ValueType> expected;

  /** The object key that was accessed. */
  private final String key;


  /**
   * New instance.
   *
   * @param key the key that was missing.
   */
  public MissingItemException(String key) {
    this(key, ALL);
  }


  /**
   * New instance.
   *
   * @param key      the key that was missing.
   * @param expected the type that was expected
   */
  public MissingItemException(String key, ValueType expected) {
    super(String.format(MESSAGE, key, expected));
    this.key = key;
    this.expected = Collections.unmodifiableSet(EnumSet.of(expected));
  }


  /**
   * New instance.
   *
   * @param key      the key that was missing.
   * @param expected the type that was expected
   */
  public MissingItemException(String key, Set<ValueType> expected) {
    super(String.format(MESSAGE, CJString.format(key), expected));
    this.key = key;
    this.expected = Collections.unmodifiableSet(EnumSet.copyOf(expected));
  }


  /**
   * Get the missing item's expected type.
   *
   * @return the expected type
   */
  public Set<ValueType> getExpected() {
    return expected;
  }


  /**
   * Get the key where the item ought to have been encountered.
   *
   * @return the key (or null if the item was in a JSON Array)
   */
  public String getKey() {
    return key;
  }

}
