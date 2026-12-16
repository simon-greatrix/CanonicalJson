package com.pippsford.json.exception;

import java.io.Serial;

/** Exception when an CJArray is accessed with a bad index. */
public class BadIndexException extends IndexOutOfBoundsException {

  @Serial
  private static final long serialVersionUID = 1L;

  /** The referenced index in the array. */
  private final int index;

  /** The maximum allowed index (inclusive). */
  private final int max;


  /**
   * New instance.
   *
   * @param max   The maximum allowed index (inclusive)
   * @param index The index
   */
  public BadIndexException(int max, int index) {
    super("Index out of range [0, " + max + "] : " + index);
    this.index = index;
    this.max = max;
  }


  /**
   * Get the referenced index.
   *
   * @return the index
   */
  public int getIndex() {
    return index;
  }


  /**
   * Get the maximum valid index.
   *
   * @return the maximum valid index
   */
  public int getMax() {
    return max;
  }
}
