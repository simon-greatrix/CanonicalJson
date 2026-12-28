package com.pippsford.json.patch.ops;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.patch.PatchOperation;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import java.util.Objects;

/**
 * A "replace" operation.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public class Replace extends PatchOperation {

  private final JsonValue value;


  /**
   * New instance.
   *
   * @param path  the path to replace
   * @param value the value to replace with
   */
  public Replace(
      @Nonnull String path,
      @Nonnull JsonValue value
  ) {
    super(path);
    this.value = value;
  }


  /**
   * New instance from the JSON representation.
   *
   * @param object the representation of the replace operation
   */
  public Replace(@Nonnull CJObject object) {
    super(object);
    value = object.getJsonValue("value");
  }


  @Nonnull
  @Override
  public <T extends JsonStructure> T apply(@Nonnull T target) {
    return pointer.replace(target, value);
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Replace replace)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }

    return Objects.equals(value, replace.value);
  }


  @Nonnull
  @Override
  public Operation getOperation() {
    return Operation.REPLACE;
  }


  /**
   * Get the value to replace with.
   *
   * @return the value
   */
  @Nonnull
  public JsonValue getValue() {
    return value;
  }


  @Override
  public int hashCode() {
    int result = super.hashCode();
    result = 31 * result + (value != null ? value.hashCode() : 0);
    return result;
  }


  @Nonnull
  @Override
  public CJObject toJsonObject() {
    return new ObjectBuilder()
        .add("op", getOperation().operationName())
        .add("path", getPath())
        .add("value", getValue())
        .build();
  }


  @Nonnull
  @Override
  protected Replace withPath(@Nonnull String newPath) {
    return new Replace(newPath, value);
  }

}
