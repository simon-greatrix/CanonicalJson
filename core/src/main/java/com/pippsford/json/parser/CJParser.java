package com.pippsford.json.parser;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;
import jakarta.json.stream.JsonParser;

/** A JsonParser that returns Canonical values. */
public interface CJParser extends JsonParser {

  @Override
  @Nonnull
  CJArray getArray();

  @Override
  @Nonnull
  CJObject getObject();

  @Override
  @Nonnull
  Canonical getValue();

}
