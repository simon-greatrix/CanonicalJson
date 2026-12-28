package com.pippsford.json.primitive;

import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.io.IOException;

/**
 * A special primitive used to represent a fragment of a canonical JSON document that has already been converted to its textual form.
 *
 * @author Simon Greatrix on 08/01/2020.
 */
public class CJJson extends CJBase {

  /** The serialized json. */
  private final String json;

  /** The value type represented by this JSON fragment. */
  private final ValueType valueType;


  /**
   * New instance.
   *
   * @param canonical the JSON
   */
  public CJJson(@Nullable Canonical canonical) {
    json = Canonical.toCanonicalString(canonical);
    valueType = canonical != null ? canonical.getValueType() : ValueType.NULL;
  }


  /**
   * New instance.
   *
   * @param json      the JSON which must be in canonical form.
   * @param valueType the type of this JSON
   */
  public CJJson(@Nonnull String json, @Nonnull ValueType valueType) {
    this.json = json;
    this.valueType = valueType;
  }


  @Override
  @Nonnull
  public String getValue() {
    return json;
  }


  @Override
  @Nonnull
  public ValueType getValueType() {
    return valueType;
  }


  @Override
  public String toString() {
    return json;
  }


  @Override
  public void writeTo(@Nonnull Appendable writer) throws IOException {
    writer.append(json);
  }

}
