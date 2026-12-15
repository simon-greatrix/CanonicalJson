package com.pippsford.json.primitive.cache;

import jakarta.annotation.Nonnull;
import java.util.function.Function;

/**
 * A cache that does no caching.
 *
 * @author Simon Greatrix on 05/02/2020.
 */
public class NoCache<K, V> implements ICache<K, V> {

  /** New instance. */
  public NoCache() {
    // do nothing
  }


  @Nonnull
  @Override
  public V get(K key, Function<K, V> creator) {
    return creator.apply(key);
  }

}
