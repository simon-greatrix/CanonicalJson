package com.pippsford.json.pointer;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonPointer;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;

/**
 * Extensions to the standard pointer functionality.
 *
 * @author Simon Greatrix on 13/02/2020.
 */
public interface JsonExtendedPointer extends JsonPointer {

  /** The result of an add operation. The add operation will always create items in an array, but may create or update them in an object. */
  enum ResultOfAdd {
    /** The operation will create the item. */
    CREATE,
    /** The operation will update the item. */
    UPDATE,
    /** The operation will fail. */
    FAIL
  }

  /**
   * Compare two pointer paths to ascertain if the {@code parent} path is a prefix or the same as the {@code child} path.
   *
   * @param parent    the parent path
   * @param child     the child path
   * @param allowSame if true match if child and path are identical
   *
   * @return true if {@code parent} is a prefix of {@code child}
   */
  static boolean isPrefixOf(@Nonnull String parent, @Nonnull String child, boolean allowSame) {
    if (allowSame && parent.equals(child)) {
      return true;
    }
    // RFC 6901 escaping is unambiguous, so equal reference tokens always have the same textual representation.
    return child.startsWith(parent + "/");
  }

  /**
   * If the source contains a value for this pointer, copy it into the target. Existing sub-structures are over-written, not combined. Any required parent
   * structures are created in the target. The '-' end-of-array marker is treated as a wildcard in this which matches any array index.
   *
   * @param source the source structure
   * @param target the target, or null if it is to be created
   * @param <T>    the structure type
   *
   * @return the updated (or created) target
   */
  @Nonnull
  <T extends JsonStructure> T copy(@Nonnull T source, @Nullable T target);

  /**
   * Get the path representing this JsonPointer.
   *
   * @return the path
   */
  @Nonnull
  String getPath();

  /**
   * Get the root path element. The empty path has no root element.
   *
   * @return the root element
   */
  @Nullable
  PathElement getPathElement();

  /**
   * Checks if this pointer points at the same location as, or an ancestor of, whatever the other pointer points at. Note that a pointer is considered to be
   * the parent of itself, and that the root pointer is the parent of every pointer.
   *
   * <p>As an extension to RFC 6901, the '-' end-of-array marker is treated as a wildcard which matches any array index. Hence, "/a/-/b" is a parent of
   * "/a/5/b", and "/a/-" is a parent of "/a/5". This is intended for use with pointer trees where "-" means "every element of the array". Note that if the
   * pointer is applied to an object, a '-' token is simply the key "-", so this wildcard matching may report a relationship that does not hold for a
   * particular document. For a strict, RFC-literal test, use {@link #isProperPrefixOf(JsonExtendedPointer)}.</p>
   *
   * @param other the other pointer to compare to this
   *
   * @return true if this is the same as, or an ancestor of, the other pointer
   */
  boolean isParentOf(@Nonnull JsonExtendedPointer other);

  /**
   * Checks if this pointer is a proper prefix of the other pointer. That is, the other pointer references a strict descendant of the location this pointer
   * references. A pointer is not a proper prefix of itself. No special treatment is given to the '-' token, which only matches itself.
   *
   * <p>This is the test required by RFC 6902 for the "move" operation: the "from" location must not be a proper prefix of the "path" location.</p>
   *
   * @param other the other pointer to compare to this
   *
   * @return true if this is a proper prefix of the other pointer
   */
  default boolean isProperPrefixOf(@Nonnull JsonExtendedPointer other) {
    return isPrefixOf(getPath(), other.getPath(), false);
  }

  /**
   * Returns the value at the referenced location in the specified {@code target}, or null if there is no such value.
   *
   * @param target the target referenced by this {@code JsonPointer}
   *
   * @return the referenced value in the target, or null
   * @throws NullPointerException if {@code target} is null
   */
  @Nullable
  JsonValue optValue(@Nonnull JsonStructure target);


  /**
   * Test what an add operation to this pointer would do to the target.
   *
   * @param target the target
   *
   * @return the result
   */
  @Nonnull
  ResultOfAdd testAdd(@Nonnull JsonStructure target);

}
