package com.pippsford.json.patch.ops;

import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.patch.PatchOperation;
import com.pippsford.json.pointer.JsonExtendedPointer;
import com.pippsford.json.pointer.PointerFactory;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;

/**
 * A "copy" operation.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public class Copy extends PatchOperation {

  private final String from;

  private final JsonExtendedPointer fromPointer;


  /**
   * Create a new copy operation.
   *
   * @param path the path to copy to
   * @param from the path to copy from
   */
  public Copy(
      @Nonnull String path,
      @Nonnull String from
  ) {
    super(path);
    this.from = from;
    fromPointer = PointerFactory.create(from);
  }


  /**
   * New instance from the JSON representation.
   *
   * @param object the representation of the copy operation
   */
  public Copy(@Nonnull CJObject object) {
    super(object);
    from = object.getString("from");
    fromPointer = PointerFactory.create(from);
  }


  @Nonnull
  @Override
  public <T extends JsonStructure> T apply(@Nonnull T target) {
    JsonValue value = fromPointer.getValue(target);
    return pointer.add(target, Canonical.create(value));
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Copy copy)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }

    return from.equals(copy.from);
  }


  /**
   * Get the "from" path.
   *
   * @return the "from" path
   */
  @Nonnull
  public String getFrom() {
    return from;
  }


  /**
   * Get the "from" pointer.
   *
   * @return the "from" pointer
   */
  @Nonnull
  public JsonExtendedPointer getFromPointer() {
    return fromPointer;
  }


  @Nonnull
  @Override
  public Operation getOperation() {
    return Operation.COPY;
  }


  @Override
  public int hashCode() {
    int result = super.hashCode();
    result = 31 * result + from.hashCode();
    return result;
  }


  /**
   * Create a copy of this operation that applies at a different location. The "path" and "from" locations are rebased independently, so if only one of
   * them is equal to, or a descendant of, {@code oldBase}, only that one is changed.
   *
   * @param oldBase the base to replace
   * @param newBase the replacement base
   *
   * @return the rebased operation, or this if it is unchanged
   */
  @Nonnull
  @Override
  public Copy rebase(@Nonnull String oldBase, @Nonnull String newBase) {
    String newPath = rebasePath(getPath(), oldBase, newBase);
    String newFrom = rebasePath(from, oldBase, newBase);
    if (newPath.equals(getPath()) && newFrom.equals(from)) {
      return this;
    }
    return new Copy(newPath, newFrom);
  }


  @Nonnull
  @Override
  public CJObject toJsonObject() {
    return new ObjectBuilder()
        .add("op", getOperation().operationName())
        .add("path", getPath())
        .add("from", from)
        .build();
  }


  @Nonnull
  @Override
  protected Copy withPath(@Nonnull String newPath) {
    return new Copy(newPath, from);
  }

}
