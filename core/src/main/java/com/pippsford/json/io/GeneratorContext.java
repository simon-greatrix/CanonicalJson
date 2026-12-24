package com.pippsford.json.io;

import com.pippsford.json.Canonical;
import com.pippsford.json.exception.RecursiveValueException;
import jakarta.annotation.Nullable;

/** The current JSON generation context. */
public abstract class GeneratorContext {

  /** The context for the parent of this context, if any. */
  protected final GeneratorContext parent;

  /** The value that is currently being written. */
  protected Canonical writing;


  /**
   * New instance with the specified parent.
   *
   * @param parent the parent
   */
  protected GeneratorContext(@Nullable GeneratorContext parent) {
    this.parent = parent;
  }


  /**
   * Get the parent context.
   *
   * @return the parent context (null for the root)
   */
  @Nullable
  public GeneratorContext getParent() {
    return parent;
  }


  /**
   * Get the object currently being written. May be null.
   *
   * @return the object currently being written (if set).
   */
  protected Object getWriting() {
    return writing;
  }


  /**
   * Prepare to write another value element by element. This may perform such as tasks as inserting a comma in an array, verify that a key has been written
   * in an object, or throw an exception in a root.
   */
  protected void prepareForValue() {
    // do nothing
  }


  /**
   * Set the object currently being written. May be null.
   *
   * @param writing the object currently being written (or null).
   *
   * @throws RecursiveValueException if recursive self-references are detected
   */
  protected void setWriting(Canonical writing) {
    this.writing = writing;
    if (writing != null) {
      GeneratorContext p = parent;
      while (p != null) {
        if (writing == p.writing) {
          throw new RecursiveValueException(writing.getValueType().name());
        }
        p = p.getParent();
      }

    }
  }


  /**
   * Write the end of the current structure.
   *
   * @return the parent context.
   */
  protected abstract GeneratorContext writeEnd();

  /**
   * Write the key for the current value. Must be in an object.
   *
   * @param key the key
   */
  protected abstract void writeKey(String key);

  /**
   * Write the specified value. This automatically calls {@link #prepareForValue()} and
   * {@link #setWriting(Canonical)}. Some implementations may reject structures with a
   * {@code ClassCastException}.
   *
   * @param canonical the value to write
   */
  protected abstract void writeValue(Canonical canonical);

}
