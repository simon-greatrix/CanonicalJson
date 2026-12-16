package com.pippsford.json.primitive;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.io.Serial;

/**
 * Representation of "null".
 *
 * @author Simon Greatrix on 08/01/2020.
 */
public class CJNull extends CJBase {

  /** The singleton instance. */
  public static final CJNull NULL = new CJNull();


  private CJNull() {
    // do nothing
  }


  @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
  @Override
  public boolean equals(Object obj) {
    return JsonValue.NULL.equals(obj);
  }


  @Override
  @Nullable
  public Object getValue() {
    return null;
  }


  @Override
  @Nonnull
  public ValueType getValueType() {
    return ValueType.NULL;
  }


  @Override
  public int hashCode() {
    return JsonValue.NULL.hashCode();
  }


  /**
   * Ensure the singleton is used on deserialization.
   *
   * @return the singleton
   */
  @Serial
  public Object readResolve() {
    return NULL;
  }


  @Override
  public String toString() {
    return "null";
  }


  @Override
  public void writeTo(@Nonnull Appendable writer) throws IOException {
    writer.append("null");
  }

}
