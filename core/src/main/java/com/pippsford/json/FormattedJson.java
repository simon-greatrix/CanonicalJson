package com.pippsford.json;

import jakarta.annotation.Nonnull;

/**
 * Marker interface for anything that converted to text in pretty or canonical form.
 */
public interface FormattedJson {

  /**
   * Output the specification of this as a JSON structure in canonical form.
   *
   * @return the JSON structure in canonical form
   */
  @Nonnull
  String toCanonicalString();


  /**
   * Output the specification of this as a JSON structure in pretty form.
   *
   * @return the JSON structure in pretty form
   */
  @Nonnull
  String toPrettyString();

}
