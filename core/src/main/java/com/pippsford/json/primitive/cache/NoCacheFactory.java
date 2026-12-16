package com.pippsford.json.primitive.cache;

import jakarta.annotation.Nonnull;

/**
 * A factory that creates "no cache" instances.
 *
 * @author Simon Greatrix on 05/02/2020.
 */
public class NoCacheFactory implements ICacheFactory {

  /** New instance. */
  public NoCacheFactory() {
    // do nothing
  }


  @Override
  @Nonnull
  public <K, V> ICache<K, V> create(@Nonnull CacheType type, int maxSize) {
    return NoCache.newInstance();
  }

}
