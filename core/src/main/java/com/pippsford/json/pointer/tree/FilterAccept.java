package com.pippsford.json.pointer.tree;

import com.pippsford.json.pointer.PathElement;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

/**
 * Filter that allows access to all descendants.
 *
 * @author Simon Greatrix on 17/02/2020.
 */
class FilterAccept implements Filter {

  /** The singleton instance. */
  public static final Filter ACCEPT_ALL = new FilterAccept();


  private FilterAccept() {
    // this is a singleton
  }


  @Override
  public void add(@Nonnull PathElement element) {
    // do nothing
  }


  @Override
  public boolean allowValue() {
    return true;
  }


  @Override
  public boolean containsAll(@Nonnull JsonObject jsonObject) {
    return true;
  }


  @Override
  public boolean containsAll(@Nonnull JsonArray jsonArray) {
    return true;
  }

}
