package com.pippsford.json.primitive.cache;

import static com.pippsford.json.primitive.cache.CacheType.KEYS;
import static com.pippsford.json.primitive.cache.CacheType.NUMBERS;
import static com.pippsford.json.primitive.cache.CacheType.STRINGS;
import static com.pippsford.json.primitive.cache.CacheType.VALUES;

import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.annotation.Nonnull;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

/**
 * Caching of common immutable values. This limits the number of objects created as similar JSON documents are parsed as shared keys and values are reused.
 *
 * @author Simon Greatrix on 05/02/2020.
 */
public class CacheManager {

  private static ICache<String, String> myKeyCache;

  private static ICache<String, CJNumber> myNumberCache;

  private static ICache<String, CJString> myStringCache;

  private static ICache<Number, CJNumber> myValueCache;


  private static <K, V> ICache<K, V> createCache(CacheType name) {
    int maxSize = Integer.getInteger(CacheManager.class.getPackageName() + "." + name.getPropertyName() + ".maxSize", 1_000);
    String cacheFactory = System.getProperty(
        CacheManager.class.getPackageName() + "." + name + ".factory",
        SimpleLruCacheFactory.class.getName()
    );

    if (maxSize <= 0) {
      return NoCache.newInstance();
    }

    ICacheFactory factory = new SimpleLruCacheFactory();
    try {
      Class<?> cl = Class.forName(cacheFactory);
      Class<? extends ICacheFactory> cl2 = cl.asSubclass(ICacheFactory.class);
      Constructor<? extends ICacheFactory> constructor = cl2.getConstructor();
      factory = constructor.newInstance();
    } catch (ClassNotFoundException | ClassCastException | NoSuchMethodException
             | InstantiationException | IllegalAccessException | InvocationTargetException e) {
      Logger logger = System.getLogger(CacheManager.class.getName());
      logger.log(Level.ERROR, "Cannot create a cache factory from " + cacheFactory, e);
    }

    // A user supplied cache factory might return null.
    ICache<K, V> cache = factory.create(name, maxSize);
    return Objects.requireNonNullElseGet(cache,  NoCache::newInstance);
  }


  /**
   * Cache of object keys to their primary representation. This prevents the creation of duplicate strings for fields.
   *
   * @return the cache
   */
  @Nonnull
  public static ICache<String, String> keyCache() {
    return myKeyCache;
  }


  /**
   * Cache of JSON input to the corresponding numeric canonical.
   *
   * @return the cache.
   */
  @Nonnull
  public static ICache<String, CJNumber> numberCache() {
    return myNumberCache;
  }


  /**
   * Set the cache that maps object keys to a fixed representation.
   *
   * @param newCache the new cache (or null for no caching)
   */
  public static void setKeyCache(@Nonnull ICache<String, String> newCache) {
    myKeyCache = Objects.requireNonNullElseGet(newCache, NoCache::newInstance);
  }


  /**
   * Set the cache that maps the textual representation of numerical values to a fixed representation.
   *
   * @param newNumberCache the new cache (or null for no caching)
   */
  public static void setNumberCache(@Nonnull ICache<String, CJNumber> newNumberCache) {
    myNumberCache = Objects.requireNonNullElseGet(newNumberCache, NoCache::newInstance);
  }


  /**
   * Set the cache that maps string values to a fixed representation.
   *
   * @param newCache the new cache (or null for no caching)
   */
  public static void setStringCache(@Nonnull ICache<String, CJString> newCache) {
    myStringCache = Objects.requireNonNullElseGet(newCache, NoCache::newInstance);
  }


  /**
   * Set the cache that maps numeric values to a fixed representation.
   *
   * @param newCache the new cache (or null for no caching)
   */
  public static void setValueCache(@Nonnull ICache<Number, CJNumber> newCache) {
    myValueCache = Objects.requireNonNullElseGet(newCache, NoCache::newInstance);
  }


  /**
   * Cache of JSON input to the corresponding text canonical.
   *
   * @return the cache.
   */
  @Nonnull
  public static ICache<String, CJString> stringCache() {
    return myStringCache;
  }


  /**
   * Cache of numbers to their encapsulated JSON representation. A representation is almost always a CJNumber, but it could be a CJString for a non-finite
   * value.
   *
   * @return the cache.
   */
  @Nonnull
  public static ICache<Number, CJNumber> valueCache() {
    return myValueCache;
  }


  static {
    myNumberCache = createCache(NUMBERS);
    myKeyCache = createCache(KEYS);
    myStringCache = createCache(STRINGS);
    myValueCache = createCache(VALUES);
  }


  private CacheManager() {
    // do nothing
  }
}
