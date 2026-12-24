package com.pippsford.json.patch.key;

import com.pippsford.json.pointer.Pointer;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * An object property name as part of a pointer.
 */
public class ObjectKey extends Key {

  private final String escaped;


  /**
   * New instance.
   *
   * @param parent the parent key
   * @param key    the object key
   */
  public ObjectKey(@Nullable Key parent, @Nonnull String key) {
    super(parent);
    escaped = Pointer.escapeKey(key);
  }


  @Override
  protected String getEscapedKey() {
    return escaped;
  }

}
