package com.pippsford.json.primitive.cache;

import jakarta.annotation.Nonnull;
import java.util.function.Function;

/**
 * A cache that does no caching.
 *
 * @author Simon Greatrix on 05/02/2020.
 */
public class NoCache<K, V> implements ICache<K, V> {

  private static final NoCache<Object, Object> INSTANCE = new NoCache<>();


  /**
   * Create a new instance of a {@link NoCache}. (Implementation note: this actually returns a singleton.)
   *
   * @param <K1> the key type
   * @param <V1> the value type
   *
   * @return the new instance
   */
  @SuppressWarnings("unchecked")
  public static <K1, V1> NoCache<K1, V1> newInstance() {
    return (NoCache<K1, V1>) INSTANCE;
  }


  /** New instance. */
  private NoCache() {
    // do nothing
  }


  @Nonnull
  @Override
  public V get(@Nonnull K key, @Nonnull Function<K, V> creator) {
    return creator.apply(key);
  }

}
