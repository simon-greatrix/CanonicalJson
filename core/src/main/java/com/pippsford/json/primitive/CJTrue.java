package com.pippsford.json.primitive;

import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.io.Serial;

/**
 * Representation of "true".
 *
 * @author Simon Greatrix on 08/01/2020.
 */
public class CJTrue extends CJBase implements CJBoolean {

  /** The singleton instance. */
  public static final CJTrue TRUE = new CJTrue();


  /**
   * Convert the value into a canonical TRUE, FALSE or NULL.
   *
   * @param value the value to convert
   *
   * @return the corresponding JSON value
   */
  @Nonnull
  public static Canonical valueOf(@Nullable Boolean value) {
    if (value == null) {
      return CJNull.NULL;
    }
    return value ? TRUE : CJFalse.FALSE;
  }


  private CJTrue() {
    // do nothing
  }


  @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
  @Override
  public boolean equals(Object obj) {
    return JsonValue.TRUE.equals(obj);
  }


  @Override
  @Nonnull
  public Boolean getValue() {
    return Boolean.TRUE;
  }


  @Override
  @Nonnull
  public ValueType getValueType() {
    return ValueType.TRUE;
  }


  @Override
  public int hashCode() {
    return JsonValue.TRUE.hashCode();
  }


  /**
   * Ensure the singleton is used on deserialization.
   *
   * @return the singleton
   */
  @Serial
  public Object readResolve() {
    return TRUE;
  }


  public String toString() {
    return "true";
  }


  @Override
  public void writeTo(@Nonnull Appendable writer) throws IOException {
    writer.append("true");
  }

}
