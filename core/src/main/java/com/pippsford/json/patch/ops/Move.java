package com.pippsford.json.patch.ops;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.patch.PatchOperation;
import com.pippsford.json.pointer.JsonExtendedPointer;
import com.pippsford.json.pointer.PointerFactory;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;

/**
 * A "move" operation.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public class Move extends PatchOperation {

  private final String from;

  private final JsonExtendedPointer fromPointer;


  /**
   * New instance.
   *
   * @param path the path to move to
   * @param from the path to move from
   */
  public Move(
      @Nonnull String path,
      @Nonnull String from
  ) {
    super(path);
    this.from = from;
    fromPointer = PointerFactory.create(from);
    checkNotMovingIntoChild();
  }


  /**
   * New instance from its JSON representation.
   *
   * @param object the representation
   */
  public Move(@Nonnull CJObject object) {
    super(object);
    from = object.getString("from");
    fromPointer = PointerFactory.create(from);
    checkNotMovingIntoChild();
  }


  @Nonnull
  @Override
  public <T extends JsonStructure> T apply(@Nonnull T target) {
    JsonValue value = fromPointer.getValue(target);
    target = fromPointer.remove(target);
    return pointer.add(target, value);
  }


  /**
   * RFC 6902 section 4.4: The "from" location MUST NOT be a proper prefix of the "path" location; i.e., a location cannot be moved into one of its children.
   *
   * @throws InvalidPatchException if the "from" location is a proper prefix of the "path" location
   */
  private void checkNotMovingIntoChild() {
    if (fromPointer.isProperPrefixOf(pointer)) {
      throw new InvalidPatchException("Cannot move a location into one of its children. From \"" + from + "\" to \"" + getPath() + "\"");
    }
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Move move)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }

    return from.equals(move.from);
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
    return Operation.MOVE;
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
  public Move rebase(@Nonnull String oldBase, @Nonnull String newBase) {
    String newPath = rebasePath(getPath(), oldBase, newBase);
    String newFrom = rebasePath(from, oldBase, newBase);
    if (newPath.equals(getPath()) && newFrom.equals(from)) {
      return this;
    }
    return new Move(newPath, newFrom);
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
  protected Move withPath(@Nonnull String newPath) {
    return new Move(newPath, from);
  }

}
