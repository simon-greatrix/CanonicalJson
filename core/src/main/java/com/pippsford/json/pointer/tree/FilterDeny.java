package com.pippsford.json.pointer.tree;

import com.pippsford.json.pointer.PathElement;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

/**
 * Filter that denies access to all descendants.
 *
 * @author Simon Greatrix on 17/02/2020.
 */
class FilterDeny implements Filter {

  /** The singleton instance. */
  public static final Filter DENY = new FilterDeny();


  private FilterDeny() {
    // this is a singleton
  }


  @Override
  public void add(@Nonnull PathElement element) {
    throw new UnsupportedOperationException("The DENY filter is immutable.");
  }


  @Override
  public boolean allowValue() {
    return false;
  }


  @Override
  public boolean containsAll(@Nonnull JsonObject jsonObject) {
    return false;
  }


  @Override
  public boolean containsAll(@Nonnull JsonArray jsonArray) {
    return false;
  }

}
