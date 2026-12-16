package com.pippsford.json.pointer.tree;

import com.pippsford.json.pointer.PathElement;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

/**
 * Filter for producing views on JSON structures.
 *
 * @author Simon Greatrix on 17/02/2020.
 */
interface Filter {

  /**
   * Add a new path element to this filter.
   *
   * @param element the element to add
   */
  void add(@Nonnull PathElement element);

  /**
   * Does the filter accept a non-structural value at this location?.
   *
   * @return true if a non-structural value is OK
   */
  boolean allowValue();

  /**
   * Check if all elements of the array are accessible by paths in this filter.
   *
   * @param jsonArray array to check
   *
   * @return true if everything is accessible
   */
  boolean containsAll(@Nonnull JsonArray jsonArray);

  /**
   * Check if all elements of the object are accessible by paths in this filter.
   *
   * @param jsonObject the object to check
   *
   * @return true if everything is accessible
   */
  boolean containsAll(@Nonnull JsonObject jsonObject);

}
