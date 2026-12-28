package com.pippsford.json.primitive;

import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;

/**
 * Marker interface for the JTrue and JFalse Canonicals.
 *
 * @author Valerio Trigari, 23/03/2020
 */
public interface CJBoolean extends Canonical {

  /**
   * Get the raw value of this, which is always a Boolean.
   *
   * @return the boolean value of this
   */
  @Nonnull
  Boolean getValue();

}
