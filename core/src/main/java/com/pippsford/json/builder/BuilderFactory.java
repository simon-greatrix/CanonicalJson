package com.pippsford.json.builder;

import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonArray;
import jakarta.json.JsonBuilderFactory;
import jakarta.json.JsonObject;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * Factory for creating array and object builders.
 *
 * @author Simon Greatrix on 10/01/2020.
 */
public class BuilderFactory implements JsonBuilderFactory {

  /** New instance. */
  public BuilderFactory() {
    // nothing to do
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder() {
    return new ArrayBuilder();
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder(@Nonnull JsonArray array) {
    ArrayBuilder builder = new ArrayBuilder();
    array.forEach(o -> builder.add(Canonical.cast(o).copy()));
    return builder;
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder(@Nonnull Collection<?> collection) {
    ArrayBuilder builder = new ArrayBuilder();
    collection.forEach(o -> builder.add(Canonical.create(o).copy()));
    return builder;
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder() {
    return new ObjectBuilder();
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder(@Nonnull JsonObject object) {
    ObjectBuilder builder = new ObjectBuilder();
    object.forEach((k, v) -> builder.add(k, Canonical.cast(v).copy()));
    return builder;
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder(@Nonnull Map<String, Object> object) {
    ObjectBuilder builder = new ObjectBuilder();
    object.forEach((k, v) -> builder.add(k, Canonical.create(v).copy()));
    return builder;
  }


  @Override
  @Nonnull
  public Map<String, ?> getConfigInUse() {
    return Collections.emptyMap();
  }

}
