package com.pippsford.json;

import com.pippsford.json.CJArray.MySpliterator;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.IncorrectTypeException;
import com.pippsford.json.exception.MissingItemException;
import com.pippsford.json.exception.NotJsonException;
import com.pippsford.json.io.Generator;
import com.pippsford.json.primitive.CJBoolean;
import com.pippsford.json.primitive.CJFalse;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.CJTrue;
import com.pippsford.json.primitive.CodePointOrder;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.AbstractMap.SimpleEntry;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Representation of an object in JSON.
 *
 * <p>No value in the object can be null. If you try to add one, it will be replaced by a Canonical instance holding a
 * null.
 *
 * <p>As JSON objects can contain mixed content, this class provides type-checking accessors to the object members.
 * There are multiple varieties of each
 * accessor which obey these contracts:
 *
 * <dl>
 * <dt><code>opt<i>Type</i>(key)</code></dt>
 * <dd>
 * <ul>
 * <li>If the key is not present, returns null.</li>
 * <li>If the entry is not the required type, returns null.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 *
 * <dt><code>get<i>Type</i>(key, default)</code></dt>
 * <dd>
 * <ul>
 * <li>If the key is not present, returns the default.
 * <li>If the entry is not the required type, returns the default.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * <dt><code>get<i>Type</i>(key, function)</code></dt>
 * <dd>
 * <ul>
 * <li>If the key is not present, invokes the function to derive a suitable value.
 * <li>If the entry is not the required type, invokes the function to derive a suitable value.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * <dt><code>get<i>Type</i>(key)</code></dt>
 * <dd>
 * <ul>
 * <li>If the key is not present, throws a {@link MissingItemException}.
 * <li>If the entry is not the required type, throws an {@link IncorrectTypeException}.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * </dl>
 *
 * <p>The numeric accessors follow the normal Java rules for primitive type conversions and consider any number to be the correct type. For example, if you
 * call {@link #getInt(String)} and the value is the Long value 1L&lt;&lt;50, then the call returns the value of Integer.MAX_VALUE, as would be expected
 * for a narrowing primitive conversion, rather than throwing a {@link IncorrectTypeException}.
 */
public class CJObject implements NavigableMap<String, JsonValue>, JsonObject, CJStructure, Canonical {

  /** An unmodifiable empty object. */
  public static final CJObject EMPTY = new CJObject().unmodifiable();



  /**
   * Set which converts JsonValue to Canonicals.
   */
  static class MyEntries implements Set<Entry<String, JsonValue>> {

    private final Set<Entry<String, Canonical>> mySet;


    MyEntries(Set<Entry<String, Canonical>> mySet) {
      this.mySet = mySet;
    }


    @Override
    public boolean add(Entry<String, JsonValue> entry) {
      throw new UnsupportedOperationException("Cannot add to the entry set of a Java Map.");
    }


    @Override
    public boolean addAll(@Nonnull Collection<? extends Entry<String, JsonValue>> c) {
      throw new UnsupportedOperationException("Cannot add to the entry set of a Java Map.");
    }


    @Override
    public void clear() {
      mySet.clear();
    }


    @Override
    public boolean contains(Object o) {
      if (!(o instanceof Entry<?, ?> e)) {
        return false;
      }
      if (!(e.getKey() instanceof String)) {
        return false;
      }
      Object v = e.getValue();
      if (v instanceof Canonical) {
        return mySet.contains(e);
      }
      if (v != null && !(v instanceof JsonValue)) {
        return false;
      }
      return mySet.contains(new SimpleEntry<>(e.getKey(), Canonical.cast((JsonValue) e.getValue())));
    }


    @Override
    public boolean containsAll(@Nonnull Collection<?> c) {
      for (Object o : c) {
        if (!contains(o)) {
          return false;
        }
      }
      return true;
    }


    @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
    @Override
    public boolean equals(Object o) {
      return mySet.equals(o);
    }


    @Override
    public int hashCode() {
      return mySet.hashCode();
    }


    @Override
    public boolean isEmpty() {
      return mySet.isEmpty();
    }


    @Override
    @Nonnull
    public Iterator<Entry<String, JsonValue>> iterator() {
      final Iterator<Entry<String, Canonical>> myIterator = mySet.iterator();
      return new Iterator<>() {

        @Override
        public boolean hasNext() {
          return myIterator.hasNext();
        }


        @Override
        public Entry<String, JsonValue> next() {
          return new MyEntry(myIterator.next());
        }


        @Override
        public void remove() {
          myIterator.remove();
        }
      };
    }


    @Override
    @Nonnull
    public Stream<Entry<String, JsonValue>> parallelStream() {
      return mySet.parallelStream().map(MyEntry::new);
    }


    @Override
    public boolean remove(Object o) {
      return mySet.remove(o);
    }


    @Override
    public boolean removeAll(@Nonnull Collection<?> c) {
      return mySet.removeAll(c);
    }


    @Override
    public boolean removeIf(@Nonnull Predicate<? super Entry<String, JsonValue>> filter) {
      return mySet.removeIf(e -> filter.test(new MyEntry(e)));
    }


    @Override
    public boolean retainAll(@Nonnull Collection<?> c) {
      return mySet.retainAll(c);
    }


    @Override
    public int size() {
      return mySet.size();
    }


    @Override
    @Nonnull
    public Spliterator<Entry<String, JsonValue>> spliterator() {
      return new MyEntrySpliterator(mySet.spliterator());
    }


    @Override
    @Nonnull
    public Stream<Entry<String, JsonValue>> stream() {
      return mySet.stream().map(MyEntry::new);
    }


    @Override
    @Nonnull
    public Object[] toArray() {
      return mySet.toArray();
    }


    @Override
    @Nonnull
    public <T> T[] toArray(@Nonnull T[] a) {
      return mySet.toArray(a);
    }


    @Override
    @Nonnull
    public <T> T[] toArray(@Nonnull IntFunction<T[]> generator) {
      return mySet.toArray(generator);
    }


    @Override
    public String toString() {
      return mySet.toString();
    }

  }



  static class MyEntry implements Entry<String, JsonValue> {

    private final Entry<String, Canonical> me;


    public MyEntry(Entry<String, Canonical> me) {
      this.me = me;
    }


    @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      return me.equals(o);
    }


    @Override
    public String getKey() {
      return me.getKey();
    }


    @Override
    public JsonValue getValue() {
      return me.getValue();
    }


    @Override
    public int hashCode() {
      return me.hashCode();
    }


    @Override
    public JsonValue setValue(JsonValue value) {
      return me.setValue(Canonical.cast(value));
    }


    @Override
    public String toString() {
      return String.valueOf(me);
    }

  }



  /**
   * Spliterator over JsonValues instead of Canonical. If someone called setValue on the output, we have to convert to
   * a Canonical.
   */
  static class MyEntrySpliterator implements Spliterator<Entry<String, JsonValue>> {


    private final Spliterator<Entry<String, Canonical>> me;


    MyEntrySpliterator(Spliterator<Entry<String, Canonical>> me) {
      this.me = me;
    }


    @Override
    public int characteristics() {
      return me.characteristics();
    }


    @Override
    public long estimateSize() {
      return me.estimateSize();
    }


    @Override
    public long getExactSizeIfKnown() {
      return me.getExactSizeIfKnown();
    }


    @Override
    public boolean tryAdvance(Consumer<? super Entry<String, JsonValue>> action) {
      return me.tryAdvance(e -> action.accept(new MyEntry(e)));
    }


    @Override
    public Spliterator<Entry<String, JsonValue>> trySplit() {
      Spliterator<Entry<String, Canonical>> newSplit = me.trySplit();
      if (newSplit != null) {
        return new MyEntrySpliterator(newSplit);
      }
      return null;
    }

  }



  private record MyValues(Collection<Canonical> me) implements Collection<JsonValue> {


    public boolean add(@Nullable JsonValue value) {
      throw new UnsupportedOperationException("Add is not supported on a Java Map's values collection");
    }


    public boolean addAll(@Nonnull Collection<? extends JsonValue> c) {
      throw new UnsupportedOperationException("Add is not supported on a Java Map's values collection");
    }


    @Override
    public void clear() {
      me.clear();
    }


    @Override
    public boolean contains(Object o) {
      return me.contains(o);
    }


    @Override
    public boolean containsAll(@Nonnull Collection<?> c) {
      return me.containsAll(c);
    }


    @Override
    public boolean isEmpty() {
      return me.isEmpty();
    }


    @Override
    @Nonnull
    public Iterator<JsonValue> iterator() {
      final Iterator<Canonical> myIterator = me.iterator();
      return new Iterator<>() {
        @Override
        public boolean hasNext() {
          return myIterator.hasNext();
        }


        @Override
        public JsonValue next() {
          return myIterator.next();
        }


        @Override
        public void remove() {
          myIterator.remove();
        }
      };
    }


    @Override
    @Nonnull
    public Stream<JsonValue> parallelStream() {
      return me.parallelStream().map(JsonValue.class::cast);
    }


    @Override
    public boolean remove(Object o) {
      return me.remove(o);
    }


    @Override
    public boolean removeAll(@Nonnull Collection<?> c) {
      return me.removeAll(c);
    }


    @Override
    public boolean removeIf(@Nonnull Predicate<? super JsonValue> filter) {
      return me.removeIf(filter);
    }


    @Override
    public boolean retainAll(@Nonnull Collection<?> c) {
      return me.retainAll(c);
    }


    @Override
    public int size() {
      return me.size();
    }


    @Override
    @Nonnull
    public Spliterator<JsonValue> spliterator() {
      return new MySpliterator(me.spliterator());
    }


    @Override
    @Nonnull
    public Stream<JsonValue> stream() {
      return me.stream().map(JsonValue.class::cast);
    }


    @Override
    @Nonnull
    public Object[] toArray() {
      return me.toArray();
    }


    @Override
    @Nonnull
    public <T> T[] toArray(@Nonnull T[] a) {
      return me.toArray(a);
    }


    @Override
    public <T> T[] toArray(@Nonnull IntFunction<T[]> generator) {
      return me.toArray(generator);
    }

  }


  /**
   * Convert any map into a JObject.
   *
   * @param map the map to convert
   *
   * @return the equivalent JObject
   */
  @Nonnull
  public static CJObject asObject(Map<?, ?> map) {
    if (map instanceof CJObject) {
      return (CJObject) map;
    }

    CJObject out = new CJObject();
    for (Map.Entry<?, ?> entry : map.entrySet()) {
      Object key = entry.getKey();
      if (key == null) {
        throw new IllegalArgumentException("Map keys must not be null");
      }
      if (!(key instanceof String)) {
        throw new IllegalArgumentException("Map keys must be Strings, not " + key.getClass());
      }

      Object value = entry.getValue();
      Canonical canonical = Canonical.create(value);
      out.put((String) key, canonical);
    }
    return out;
  }


  /**
   * Create a new object builder.
   *
   * @return the builder
   */
  @Nonnull
  public static ObjectBuilder builder() {
    return new ObjectBuilder();
  }


  /** The backing map. */
  private final NavigableMap<String, Canonical> myMap;


  /** New instance. */
  public CJObject() {
    myMap = new TreeMap<>(CodePointOrder.INSTANCE);
  }


  /**
   * Create a new instance as a deep copy of the provided map.
   *
   * @param map the map to copy.
   */
  public CJObject(Map<String, ?> map) {
    myMap = new TreeMap<>(CodePointOrder.INSTANCE);
    for (Entry<String, ?> e : map.entrySet()) {
      myMap.put(e.getKey(), Canonical.create(e.getValue()));
    }
  }


  /**
   * A twin-constructor, which allows a subclass to share the backing map. Changes to either instance will affect the other instance.
   *
   * @param twin the CJObject whose backing map the new instance will share.
   */
  protected CJObject(CJObject twin) {
    myMap = twin.myMap;
  }


  private CJObject(NavigableMap<String, Canonical> map, boolean makeCopy) {
    this(map, makeCopy, Function.identity());
  }


  private CJObject(
      NavigableMap<String, Canonical> map,
      boolean makeCopy,
      Function<NavigableMap<String, Canonical>, NavigableMap<String, Canonical>> mapper
  ) {
    NavigableMap<String, Canonical> tmpMap;
    if (makeCopy) {
      tmpMap = new TreeMap<>(CodePointOrder.INSTANCE);
      for (Entry<String, Canonical> e : map.entrySet()) {
        tmpMap.put(e.getKey(), e.getValue().copy());
      }
    } else {
      tmpMap = map;
    }

    myMap = mapper.apply(tmpMap);
  }


  @Nonnull
  @Override
  public CJObject asJsonObject() {
    return this;
  }


  /**
   * Get the ceiling entry where the value is an instance of {@link Canonical}.
   *
   * @param key the key search for
   *
   * @return the entry, or null
   */
  @Nullable
  public Entry<String, Canonical> canonicalCeilingEntry(@Nonnull String key) {
    return myMap.ceilingEntry(key);
  }


  /**
   * Get a set containing the entries of this map using the Canonical values.
   *
   * @return the entry set
   */
  @Nonnull
  public Set<Entry<String, Canonical>> canonicalEntrySet() {
    return myMap.entrySet();
  }


  /**
   * Get the first entry in the map, with the value as a {@link Canonical}.
   *
   * @return the first entry
   */
  @Nullable
  public Entry<String, Canonical> canonicalFirstEntry() {
    return myMap.firstEntry();
  }


  /**
   * Get the floor entry for the given key in the map, with the value as a {@link Canonical}.
   *
   * @param key the key to search for
   *
   * @return the first entry
   */
  @Nullable
  public Entry<String, Canonical> canonicalFloorEntry(@Nonnull String key) {
    return myMap.floorEntry(key);
  }


  /**
   * Offer every mapping in this JSON object to the consumer.
   *
   * @param action the consumer
   */
  public void canonicalForEach(@Nonnull BiConsumer<? super String, ? super Canonical> action) {
    myMap.forEach(action);
  }


  /**
   * Get the key-value mapping associated with the least key strictly greater than the given key and having a Canonical value.
   *
   * @param key the key to search for
   *
   * @return the entry or null
   */
  @Nullable
  public Entry<String, Canonical> canonicalHigherEntry(@Nonnull String key) {
    return myMap.higherEntry(key);
  }


  /**
   * Get the last key-value mapping having a Canonical value.
   *
   * @return the entry or null
   */
  @Nullable
  public Entry<String, Canonical> canonicalLastEntry() {
    return myMap.lastEntry();
  }


  /**
   * Get the key-value mapping associated with the least key strictly lower than the given key and having a Canonical value.
   *
   * @param key the key to search for
   *
   * @return the entry or null
   */
  @Nullable
  public Entry<String, Canonical> canonicalLowerEntry(@Nonnull String key) {
    return myMap.lowerEntry(key);
  }


  /**
   * Removes and returns a key-value mapping associated with the least key in this map, or {@code null} if the map is empty.
   *
   * @return the removed first entry of this map, or {@code null} if this map is empty
   */
  @Nullable
  public Entry<String, Canonical> canonicalPollFirstEntry() {
    return myMap.pollFirstEntry();
  }


  /**
   * Removes and returns a key-value mapping associated with the greatest key in this map, or {@code null} if the map is empty.
   *
   * @return the removed first entry of this map, or {@code null} if this map is empty
   */
  @Nullable
  public Entry<String, Canonical> canonicalPollLastEntry() {
    return myMap.pollLastEntry();
  }


  /**
   * Get the values for this as a collection of Canonical objects.
   *
   * @return the Canonical values
   */
  @Nonnull
  public Collection<Canonical> canonicalValues() {
    return myMap.values();
  }


  @Override
  @Nullable
  public Entry<String, JsonValue> ceilingEntry(@Nonnull String key) {
    Entry<String, Canonical> entry = myMap.ceilingEntry(key);
    return entry != null ? new MyEntry(entry) : null;
  }


  @Override
  @Nullable
  public String ceilingKey(String key) {
    return myMap.ceilingKey(key);
  }


  @Override
  public void clear() {
    myMap.clear();
  }


  @Override
  @Nonnull
  public Comparator<? super String> comparator() {
    return myMap.comparator();
  }


  @Override
  @Nullable
  public Canonical compute(
      @Nonnull String key, @Nonnull BiFunction<? super String, ? super JsonValue, ? extends JsonValue> remappingFunction) {
    final BiFunction<String, Canonical, Canonical> myFunction = (k, v) -> {
      JsonValue jv = remappingFunction.apply(k, v);
      return jv != null ? Canonical.cast(jv) : null;
    };
    return myMap.compute(key, myFunction);
  }


  @Nonnull
  @Override
  public Canonical computeIfAbsent(
      String key, @Nonnull Function<? super String, ? extends JsonValue> mappingFunction) {
    final Function<String, Canonical> myFunction = k -> Canonical.cast(mappingFunction.apply(k));
    return myMap.computeIfAbsent(key, myFunction);
  }


  @Nullable
  @Override
  public Canonical computeIfPresent(
      String key, @Nonnull BiFunction<? super String, ? super JsonValue, ? extends JsonValue> remappingFunction) {
    final BiFunction<String, Canonical, Canonical> myFunction = (k, v) -> Canonical.cast(
        remappingFunction.apply(k, v));
    return myMap.computeIfPresent(key, myFunction);
  }


  @Override
  public boolean containsKey(@Nonnull Object key) {
    if (key instanceof String name) {
      return myMap.containsKey(name);
    }
    return false;
  }


  @Override
  public boolean containsValue(@Nullable Object value) {
    return myMap.containsValue(value);
  }


  @Nonnull
  @Override
  public CJObject copy() {
    return new CJObject(myMap, true);
  }


  @Nonnull
  @Override
  public NavigableSet<String> descendingKeySet() {
    return myMap.descendingKeySet();
  }


  @Nonnull
  @Override
  public CJObject descendingMap() {
    return new CJObject(myMap.descendingMap(), false);
  }


  @Override
  @Nonnull
  public Set<Entry<String, JsonValue>> entrySet() {
    return new MyEntries(myMap.entrySet());
  }


  @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
  @Override
  public boolean equals(Object o) {
    if (o == this) {
      return true;
    }
    return myMap.equals(o);
  }


  @Nullable
  @Override
  public Entry<String, JsonValue> firstEntry() {
    Entry<String, Canonical> entry = myMap.firstEntry();
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public String firstKey() {
    return myMap.firstKey();
  }


  @Nullable
  @Override
  public Entry<String, JsonValue> floorEntry(@Nonnull String key) {
    Entry<String, Canonical> entry = myMap.floorEntry(key);
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public String floorKey(@Nonnull String key) {
    return myMap.floorKey(key);
  }


  @Override
  public void forEach(@Nonnull BiConsumer<? super String, ? super JsonValue> action) {
    myMap.forEach(action);
  }


  @Nullable
  @Override
  public Canonical get(@Nonnull Object key) {
    return myMap.get(key);
  }


  /**
   * Get an array from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the array, or the default
   */
  @Nullable
  public CJArray getArray(@Nonnull String key, @Nonnull Function<String, CJArray> defaultValue) {
    return optional(CJArray.class, key, defaultValue);
  }


  /**
   * Get an array from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the array, or the default
   */
  @Nonnull
  public CJArray getArray(@Nonnull String key, @Nonnull CJArray defaultValue) {
    return optional(CJArray.class, key, defaultValue);
  }


  /**
   * Get an array from the object.
   *
   * @param key the entry's key
   *
   * @return the array
   */
  @Nonnull
  public CJArray getArray(@Nonnull String key) {
    return require(CJArray.class, ValueType.ARRAY, key);
  }


  /**
   * Get a big decimal from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the big decimal, or the default
   */
  @Nullable
  public BigDecimal getBigDecimal(@Nonnull String key, @Nullable BigDecimal defaultValue) {
    Number n = optional(Number.class, key);
    if (n == null) {
      return defaultValue;
    }
    return Objects.requireNonNull(Canonical.toBigDecimal(n));
  }


  /**
   * Get a big decimal from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the big decimal, or the default
   */
  @Nullable
  public BigDecimal getBigDecimal(@Nonnull String key, @Nonnull Function<String, BigDecimal> defaultValue) {
    Number n = optional(Number.class, key);
    if (n == null) {
      return defaultValue.apply(key);
    }
    return Canonical.toBigDecimal(n);
  }


  /**
   * Get a big decimal from the object.
   *
   * @param key the entry's key
   *
   * @return the big decimal
   */
  @Nonnull
  public BigDecimal getBigDecimal(@Nonnull String key) {
    Number n = require(Number.class, ValueType.NUMBER, key);
    return Objects.requireNonNull(Canonical.toBigDecimal(n));
  }


  /**
   * Get a big integer from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the big integer, or the default
   */
  @Nullable
  public BigInteger getBigInteger(@Nonnull String key, @Nullable BigInteger defaultValue) {
    Number n = optional(Number.class, key);
    if (n == null) {
      return defaultValue;
    }
    return Objects.requireNonNull(Canonical.toBigInteger(n));
  }


  /**
   * Get a big integer from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the big integer, or the default
   */
  @Nullable
  public BigInteger getBigInteger(@Nonnull String key, @Nonnull Function<String, BigInteger> defaultValue) {
    Number n = optional(Number.class, key);
    if (n == null) {
      return defaultValue.apply(key);
    }
    return Canonical.toBigInteger(n);
  }


  /**
   * Get a big integer from the object.
   *
   * @param key the entry's key
   *
   * @return the big integer
   */
  @Nonnull
  public BigInteger getBigInteger(@Nonnull String key) {
    Number n = require(Number.class, ValueType.NUMBER, key);
    return Objects.requireNonNull(Canonical.toBigInteger(n));
  }


  /**
   * Get a Boolean from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the Boolean, or the default
   */
  public boolean getBoolean(@Nonnull String key, boolean defaultValue) {
    return optional(Boolean.class, key, defaultValue);
  }


  /**
   * Get a Boolean from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the Boolean, or the default
   */
  public boolean getBoolean(@Nonnull String key, @Nonnull Predicate<String> defaultValue) {
    Boolean value = optional(Boolean.class, key);
    return (value != null) ? value : defaultValue.test(key);
  }


  /**
   * Get a Boolean from the object.
   *
   * @return the Boolean
   */
  public boolean getBoolean(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null) {
      throw new MissingItemException(key, IS_BOOLEAN);
    }
    Object value = canonical.getValue();
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    throw new IncorrectTypeException(key, IS_BOOLEAN, canonical.getValueType());
  }


  /**
   * Get the canonical JSON value stored under the specified key.
   *
   * @param name the key
   *
   * @return the canonical JSON value, or null if there is no such mapping
   */
  @Nonnull
  public Canonical getCanonical(@Nonnull String name) {
    Canonical canonical = get(name);
    if (canonical == null) {
      throw new MissingItemException(name);
    }
    return canonical;
  }


  /**
   * Get a double from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the double, or the default
   */
  public double getDouble(@Nonnull String key, double defaultValue) {
    Double n = optDouble(key);
    return (n != null) ? n : defaultValue;
  }


  /**
   * Get a double from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the double, or the default
   */
  public double getDouble(@Nonnull String key, @Nonnull ToDoubleFunction<String> defaultValue) {
    Double n = optDouble(key);
    return (n != null) ? n : defaultValue.applyAsDouble(key);
  }


  /**
   * Get a double from the object.
   *
   * @param key the entry's key
   *
   * @return the double
   */
  public double getDouble(@Nonnull String key) {
    Canonical p = get(key);
    if (p == null) {
      throw new MissingItemException(key, ValueType.NUMBER);
    }
    Double n = optDouble(key);
    if (n == null) {
      throw new IncorrectTypeException(key, ValueType.NUMBER, p.getValueType());
    }
    return n;
  }


  @Nonnull
  @Override
  public Map<String, Object> getExternalValue() {
    TreeMap<String, Object> map = new TreeMap<>();
    for (var entry : myMap.entrySet()) {
      map.put(entry.getKey(), entry.getValue().getValue());
    }
    return map;
  }


  /**
   * Get an integer from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the integer, or the default
   */
  public int getInt(@Nonnull String key, int defaultValue) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.intValue() : defaultValue;
  }


  /**
   * Get an integer from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the integer, or the default
   */
  public int getInt(@Nonnull String key, @Nonnull ToIntFunction<String> defaultValue) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.intValue() : defaultValue.applyAsInt(key);
  }


  /**
   * Get an integer from the object.
   *
   * @return the integer
   */
  @Override
  public int getInt(@Nonnull String key) {
    return require(Number.class, ValueType.NUMBER, key).intValue();
  }


  @Override
  @Nullable
  public CJArray getJsonArray(@Nonnull String name) {
    return optJsonSafe(CJArray.class, ValueType.ARRAY, name);
  }


  /**
   * Returns the Boolean value to which the specified name is mapped. This is a convenience method for
   * (CJBoolean)get(name) to get the value.
   *
   * @param name the name whose associated value is to be returned
   *
   * @return the Boolean value to which the specified name is mapped, or null if this object contains no mapping for the name
   * @throws IncorrectTypeException if the value to which the specified name is mapped is not assignable to JsonTrue
   *                                or JsonFalse types
   */
  @Nullable
  public CJBoolean getJsonBoolean(@Nonnull String name) {
    // We cannot use the standard optJsonSafe as there is no single value type for TRUE and FALSE.
    Canonical canonical = get(name);
    if (canonical == null) {
      return null;
    }
    if (canonical instanceof CJBoolean cjBoolean) {
      return cjBoolean;
    }
    throw new IncorrectTypeException(name, Set.of(ValueType.TRUE, ValueType.FALSE), canonical.getValueType());
  }


  @Nullable
  @Override
  public CJNumber getJsonNumber(@Nonnull String name) {
    return optJsonSafe(CJNumber.class, ValueType.NUMBER, name);
  }


  @Override
  @Nullable
  public CJObject getJsonObject(@Nonnull String name) {
    return optJsonSafe(CJObject.class, ValueType.OBJECT, name);
  }


  @Override
  @Nullable
  public CJString getJsonString(@Nonnull String name) {
    return optJsonSafe(CJString.class, ValueType.STRING, name);
  }


  /**
   * Get a Canonical from this object. In keeping with other {@code getJson} methods, this returns null. It is therefore equivalent to
   * {@link #optCanonical(String)} .
   *
   * @param key the value's key
   *
   * @return the value
   */
  @Nullable
  public Canonical getJsonValue(@Nonnull String key) {
    return optCanonical(key);
  }


  /**
   * Get a Canonical from this object. If the value does not exist, the default value is returned.
   *
   * @param key          the value's key
   * @param defaultValue the default value
   *
   * @return the value
   */
  @Nullable
  public Canonical getJsonValue(@Nonnull String key, @Nullable JsonValue defaultValue) {
    Canonical canonical = get(key);
    if (canonical == null) {
      return defaultValue != null ? Canonical.cast(defaultValue) : null;
    }
    return canonical;
  }


  /**
   * Get a JsonValue from this object. If the value does not exist, the function is invoked to create a value.
   *
   * @param key          the value's key
   * @param defaultValue supplier of a default value
   *
   * @return the value
   */
  @Nullable
  public Canonical getJsonValue(@Nonnull String key, @Nonnull Function<String, JsonValue> defaultValue) {
    Canonical canonical = get(key);
    if (canonical == null) {
      JsonValue jv = defaultValue.apply(key);
      return jv != null ? Canonical.cast(jv) : null;
    }
    return canonical;
  }


  /**
   * Get a long from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the long, or the default
   */
  public long getLong(@Nonnull String key, long defaultValue) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.longValue() : defaultValue;
  }


  /**
   * Get a long from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the long, or the default
   */
  public long getLong(@Nonnull String key, @Nonnull ToLongFunction<String> defaultValue) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.longValue() : defaultValue.applyAsLong(key);
  }


  /**
   * Get a long from the object.
   *
   * @param key the entry's key
   *
   * @return the long
   */
  public long getLong(@Nonnull String key) {
    Number n = require(Number.class, ValueType.NUMBER, key);
    return n.longValue();
  }


  /**
   * Get an object from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the object, or the default
   */
  @Nullable
  public CJObject getObject(@Nonnull String key, @Nonnull Function<String, CJObject> defaultValue) {
    return optional(CJObject.class, key, defaultValue);
  }


  /**
   * Get an object from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the object, or the default
   */
  @Nullable
  public CJObject getObject(@Nonnull String key, @Nullable CJObject defaultValue) {
    return optional(CJObject.class, key, defaultValue);
  }


  /**
   * Get an object from the object.
   *
   * @param key the entry's key
   *
   * @return the object
   */
  @Nonnull
  public CJObject getObject(@Nonnull String key) {
    return require(CJObject.class, ValueType.OBJECT, key);
  }


  @Override
  @Nullable
  public Canonical getOrDefault(@Nonnull Object key, @Nullable JsonValue defaultValue) {
    if (!(key instanceof String name)) {
      return null;
    }

    Canonical value = myMap.get(name);
    return value != null ? value : (defaultValue != null ? Canonical.cast(defaultValue) : null);
  }


  /**
   * Get a String from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the String, or the default
   */
  @Nullable
  public String getString(@Nonnull String key, @Nonnull UnaryOperator<String> defaultValue) {
    return optional(String.class, key, defaultValue);
  }


  /**
   * Get a String from the object.
   *
   * @param key          the key
   * @param defaultValue the default
   *
   * @return the String, or the default
   */
  @Nullable
  public String getString(@Nonnull String key, @Nullable String defaultValue) {
    return optional(String.class, key, defaultValue);
  }


  /**
   * Get a String from the object.
   *
   * @return the String
   */
  @Nonnull
  public String getString(@Nonnull String key) {
    return require(String.class, ValueType.STRING, key);
  }


  @Nonnull
  @Override
  public CJObject getValue() {
    return this;
  }


  @Nullable
  @Override
  public <T> T getValue(@Nonnull Class<T> reqType, @Nullable T defaultValue) {
    if (reqType.isInstance(this)) {
      return reqType.cast(this);
    }
    return defaultValue;
  }


  @Nonnull
  @Override
  public <T> T getValueSafe(@Nonnull Class<T> reqType) {
    return reqType.cast(this);
  }


  @Nonnull
  @Override
  public ValueType getValueType() {
    return ValueType.OBJECT;
  }


  @Override
  public int hashCode() {
    return myMap.hashCode();
  }


  @Nonnull
  public CJObject headMap(@Nonnull String toKey, boolean inclusive) {
    return new CJObject(myMap.headMap(toKey, inclusive), false);
  }


  @Override
  @Nonnull
  public CJObject headMap(@Nonnull String toKey) {
    return new CJObject(myMap.headMap(toKey, false), false);
  }


  @Override
  @Nullable
  public Entry<String, JsonValue> higherEntry(@Nonnull String key) {
    Entry<String, Canonical> entry = myMap.higherEntry(key);
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public String higherKey(@Nonnull String key) {
    return myMap.higherKey(key);
  }


  @Override
  public boolean isEmpty() {
    return myMap.isEmpty();
  }


  @Override
  public boolean isNull(@Nonnull String name) {
    Canonical p = get(name);
    if (p == null) {
      throw new MissingItemException(name, ValueType.NULL);
    }
    return p.getValueType() == ValueType.NULL;
  }


  /**
   * Verify if the type of the specified property is as required.
   *
   * @param key  the key
   * @param type the desired type
   *
   * @return True if the property exists and has the required type. False if the property exists and does not have the
   *     required type.
   * @throws MissingItemException if the property does not exist
   */
  public boolean isType(@Nonnull String key, @Nonnull ValueType type) {
    Canonical canonical = get(key);
    if (canonical == null) {
      throw new MissingItemException(key, type);
    }
    return canonical.getValueType() == type;
  }


  @Override
  @Nonnull
  public Set<String> keySet() {
    return myMap.keySet();
  }


  @Override
  @Nullable
  public Entry<String, JsonValue> lastEntry() {
    Entry<String, Canonical> entry = myMap.lastEntry();
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nonnull
  @Override
  public String lastKey() {
    return myMap.lastKey();
  }


  @Nullable
  @Override
  public Entry<String, JsonValue> lowerEntry(@Nonnull String key) {
    Entry<String, Canonical> entry = myMap.lowerEntry(key);
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public String lowerKey(@Nonnull String key) {
    return myMap.lowerKey(key);
  }


  @Override
  @Nullable
  public JsonValue merge(
      @Nonnull String key,
      @Nonnull JsonValue value,
      @Nonnull BiFunction<? super JsonValue, ? super JsonValue, ? extends JsonValue> remappingFunction
  ) {
    final BinaryOperator<Canonical> myFunction = (v1, v2) -> {
      JsonValue jv = remappingFunction.apply(v1, v2);
      return jv != null ? Canonical.cast(jv) : null;
    };
    return myMap.merge(key, Canonical.cast(value), myFunction);
  }


  @Nonnull
  @Override
  public NavigableSet<String> navigableKeySet() {
    return myMap.navigableKeySet();
  }


  /**
   * Get an array from the object.
   *
   * @param key the entry's key
   *
   * @return the array, or null
   */
  @Nullable
  public CJArray optArray(@Nonnull String key) {
    return optional(CJArray.class, key);
  }


  /**
   * Get a big decimal from the object.
   *
   * @param key the entry's key
   *
   * @return the big decimal, or null
   */
  @Nullable
  public BigDecimal optBigDecimal(@Nonnull String key) {
    Number n = optional(Number.class, key);
    return Canonical.toBigDecimal(n);
  }


  /**
   * Get a big integer from the object.
   *
   * @param key the entry's key
   *
   * @return the big integer, or null
   */
  @Nullable
  public BigInteger optBigInteger(@Nonnull String key) {
    Number n = optional(Number.class, key);
    return Canonical.toBigInteger(n);
  }


  /**
   * Get a Boolean from the object.
   *
   * @param key the entry's key
   *
   * @return the Boolean, or null
   */
  @Nullable
  public Boolean optBoolean(@Nonnull String key) {
    return optional(Boolean.class, key);
  }


  /**
   * Get the canonical JSON value stored under the specified key.
   *
   * @param name the key
   *
   * @return the canonical JSON value, or null if there is no such mapping
   */
  @Nullable
  public Canonical optCanonical(@Nonnull String name) {
    return get(name);
  }


  /**
   * Get a double from the object.
   *
   * @param key the entry's key
   *
   * @return the double, or null
   */
  @Nullable
  public Double optDouble(@Nonnull String key) {
    Canonical p = get(key);
    if (p == null) {
      return null;
    }
    return CJNumber.toDouble(p);
  }


  /**
   * Get an integer from the object.
   *
   * @param key the entry's key
   *
   * @return the integer, or null
   */
  @Nullable
  public Integer optInt(@Nonnull String key) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.intValue() : null;
  }


  @Nullable
  private <T extends Canonical> T optJsonSafe(@Nonnull Class<T> clazz, @Nonnull ValueType type, @Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null) {
      return null;
    }
    if (clazz.isInstance(canonical)) {
      return clazz.cast(canonical);
    }
    throw new IncorrectTypeException(key, type, canonical.getValueType());
  }


  /**
   * Get a JsonValue from this object. If the value does not exist, null is returned.
   *
   * @param key the value's key
   *
   * @return the value
   */
  @Nullable
  public JsonValue optJsonValue(@Nonnull String key) {
    return get(key);
  }


  /**
   * Get a long from the object.
   *
   * @param key the entry's key
   *
   * @return the long, or null
   */
  @Nullable
  public Long optLong(@Nonnull String key) {
    Number n = optional(Number.class, key);
    return (n != null) ? n.longValue() : null;
  }


  /**
   * Get an object from the object.
   *
   * @param key the entry's key
   *
   * @return the object, or null
   */
  @Nullable
  public CJObject optObject(@Nonnull String key) {
    return optional(CJObject.class, key);
  }


  /**
   * Get a String from the object.
   *
   * @param key the entry's key
   *
   * @return the String, or null
   */
  @Nullable
  public String optString(@Nonnull String key) {
    return optional(String.class, key);
  }


  /**
   * Ensure that all Strings and Numbers have a single representation in memory.
   */
  public void optimiseStorage() {
    optimiseStorage(new HashMap<>());
  }


  /**
   * Ensure that all Strings and Numbers have a single representation in memory.
   *
   * @param values the unique values
   */
  void optimiseStorage(HashMap<Canonical, Canonical> values) {
    for (Entry<String, Canonical> e : myMap.entrySet()) {
      Canonical current = e.getValue();
      switch (current.getValueType()) {
        case ARRAY:
          // recurse into array
          ((CJArray) current).optimiseStorage(values);
          break;
        case OBJECT:
          // recurse into object
          ((CJObject) current).optimiseStorage(values);
          break;
        default:
          Canonical single = values.computeIfAbsent(current, c -> c);
          if (single != current) {
            e.setValue(single);
          }
          break;
      }
    }
  }


  private <T> T optional(@Nonnull Class<T> clazz, @Nonnull String key) {
    return optional(clazz, key, (Function<String, T>) k -> null);
  }


  private <T> T optional(@Nonnull Class<T> clazz, @Nonnull String key, @Nonnull Function<String, T> function) {
    Canonical canonical = get(key);
    if (canonical == null) {
      return function.apply(key);
    }
    Object value = canonical.getValue();
    if (clazz.isInstance(value)) {
      return clazz.cast(value);
    }
    return function.apply(key);
  }


  private <T> T optional(Class<T> clazz, @Nonnull String key, @Nullable T defaultValue) {
    return optional(clazz, key, (Function<String, T>) k -> defaultValue);
  }


  @Nullable
  @Override
  public Entry<String, JsonValue> pollFirstEntry() {
    Entry<String, Canonical> entry = canonicalPollFirstEntry();
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public Entry<String, JsonValue> pollLastEntry() {
    Entry<String, Canonical> entry = canonicalPollLastEntry();
    return entry != null ? new MyEntry(entry) : null;
  }


  @Nullable
  @Override
  public JsonValue put(@Nonnull String key, @Nullable JsonValue value) {
    return myMap.put(key, Canonical.cast(value));
  }


  /**
   * Put a canonical JSON value into this at the specified key, replacing any existing value.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value
   */
  @Nullable
  public Canonical put(@Nonnull String key, @Nullable Canonical value) {
    return myMap.put(key, value != null ? value : CJNull.NULL);
  }


  /**
   * Put a null value into this.
   *
   * @param key the key
   *
   * @return the old value, if any
   */
  @Nullable
  public Canonical put(@Nonnull String key) {
    return put(key, CJNull.NULL);
  }


  /**
   * Put a value into this.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value
   */
  @Nullable
  public JsonValue put(@Nonnull String key, @Nullable Boolean value) {
    if (value != null) {
      return put(key, value ? CJTrue.TRUE : CJFalse.FALSE);
    }
    return put(key, CJNull.NULL);
  }


  /**
   * Put a value into this.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value, if any
   */
  @Nullable
  public Canonical put(@Nonnull String key, @Nullable CJArray value) {
    if (value != null) {
      return put(key, (Canonical) value);
    }
    return put(key, CJNull.NULL);
  }


  /**
   * Put a value into this.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value, if any
   */
  @Nullable
  public Canonical put(@Nonnull String key, @Nullable CJObject value) {
    if (value != null) {
      return put(key, (Canonical) value);
    }
    return put(key, CJNull.NULL);
  }


  /**
   * Put a value into this.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value, if any
   */
  public Canonical put(@Nonnull String key, @Nullable Number value) {
    if (value != null) {
      return put(key, CJNumber.cast(value));
    }
    return put(key, CJNull.NULL);
  }


  /**
   * Put a value into this.
   *
   * @param key   the key
   * @param value the value
   *
   * @return the old value, if any
   */
  @Nullable
  public Canonical put(@Nonnull String key, @Nullable String value) {
    if (value != null) {
      return put(key, CJString.create(value));
    }
    return put(key, CJNull.NULL);
  }


  /**
   * Put all the contents of the supplied map into this.
   *
   * @param m the map of values
   */
  public void putAll(@Nonnull Map<? extends String, ? extends JsonValue> m) {
    if (m instanceof CJObject cjObject) {
      myMap.putAll(cjObject.myMap);
    } else {
      for (Entry<? extends String, ? extends JsonValue> e : m.entrySet()) {
        put(e.getKey(), e.getValue());
      }
    }
  }


  @Nullable
  @Override
  public Canonical putIfAbsent(@Nonnull String key, @Nullable JsonValue value) {
    return myMap.putIfAbsent(key, Canonical.cast(value));
  }


  @Nullable
  @Override
  public Canonical remove(@Nonnull Object key) {
    return myMap.remove(key);
  }


  @Override
  public boolean remove(@Nonnull Object key, @Nullable Object value) {
    Canonical canonical;
    try {
      canonical = Canonical.cast(value);
    } catch (NotJsonException e) {
      return false;
    }
    return myMap.remove(key, canonical);
  }


  /**
   * Remove a JSON array from this.
   *
   * @param key the key to remove, if it is an array
   *
   * @return the array removed
   */
  @Nullable
  public CJArray removeArray(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null || canonical.getValueType() != ValueType.ARRAY) {
      return null;
    }
    remove(key);
    return canonical.asJsonArray();
  }


  /**
   * Remove a Boolean from this.
   *
   * @param key the key to remove, if it is a Boolean
   *
   * @return the Boolean removed
   */
  @Nullable
  public Boolean removeBoolean(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null || !IS_BOOLEAN.contains(canonical.getValueType())) {
      return null;
    }
    remove(key);
    return (Boolean) canonical.getValue();
  }


  /**
   * Remove a null from this.
   *
   * @param key the key to remove, if it is null
   *
   * @return true if an entry was removed
   */
  public boolean removeNull(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical != null && canonical.getValueType() == ValueType.NULL) {
      remove(key);
      return true;
    }
    return false;
  }


  /**
   * Remove a number from this.
   *
   * @param key the key to remove, if it is a number
   *
   * @return the number removed
   */
  @Nullable
  public Number removeNumber(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null || canonical.getValueType() != ValueType.NUMBER) {
      return null;
    }
    remove(key);
    return (Number) canonical.getValue();
  }


  /**
   * Remove a JSON object from this.
   *
   * @param key the key to remove, if it is an object
   *
   * @return the object removed
   */
  @Nullable
  public CJObject removeObject(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null || canonical.getValueType() != ValueType.OBJECT) {
      return null;
    }
    remove(key);
    return canonical.asJsonObject();
  }


  /**
   * Remove a String from this.
   *
   * @param key the key to remove, if it is a String
   *
   * @return the String that was removed
   */
  @Nullable
  public String removeString(@Nonnull String key) {
    Canonical canonical = get(key);
    if (canonical == null || canonical.getValueType() != ValueType.STRING) {
      return null;
    }
    remove(key);
    return (String) canonical.getValue();
  }


  @Override
  public boolean replace(@Nonnull String key, @Nullable JsonValue oldValue, @Nullable JsonValue newValue) {
    return myMap.replace(key, Canonical.cast(oldValue), Canonical.cast(newValue));
  }


  @Override
  @Nullable
  public Canonical replace(@Nonnull String key, @Nullable JsonValue value) {
    return myMap.replace(key, Canonical.cast(value));
  }


  @Override
  public void replaceAll(@Nonnull BiFunction<? super String, ? super JsonValue, ? extends JsonValue> function) {
    final BiFunction<String, Canonical, Canonical> myFunction = (k, v) -> Canonical.cast(function.apply(k, v));
    myMap.replaceAll(myFunction);
  }


  private <T> T require(Class<T> clazz, ValueType type, String key) {
    Canonical canonical = get(key);
    if (canonical == null) {
      throw new MissingItemException(key, type);
    }
    Object value = canonical.getValue();
    if (clazz.isInstance(value)) {
      return clazz.cast(value);
    }
    throw new IncorrectTypeException(key, type, canonical.getValueType());
  }


  @Override
  public int size() {
    return myMap.size();
  }


  @Override
  @Nonnull
  public CJObject subMap(@Nonnull String fromKey, boolean fromInclusive, @Nonnull String toKey, boolean toInclusive) {
    return new CJObject(myMap.subMap(fromKey, fromInclusive, toKey, toInclusive), false);
  }


  @Override
  @Nonnull
  public CJObject subMap(@Nonnull String fromKey, @Nonnull String toKey) {
    return new CJObject(myMap.subMap(fromKey, true, toKey, false), false);
  }


  @Override
  @Nonnull
  public CJObject tailMap(@Nonnull String fromKey, boolean inclusive) {
    return new CJObject(myMap.tailMap(fromKey, inclusive), false);
  }


  @Override
  @Nonnull
  public CJObject tailMap(@Nonnull String fromKey) {
    return new CJObject(myMap.tailMap(fromKey, true), false);
  }


  @Nonnull
  @Override
  public String toCanonicalString() {
    StringBuilder buf = new StringBuilder();
    Generator<?> generator = CanonicalJsonProvider.CANONICAL_GENERATOR_FACTORY.createGenerator(buf);
    generator.writeStartObject();
    for (Map.Entry<String, Canonical> e : myMap.entrySet()) {
      generator.write(e.getKey(), e.getValue());
    }
    generator.writeEnd();
    generator.close();
    return buf.toString();
  }


  @Nonnull
  @Override
  public String toPrettyString() {
    StringBuilder buf = new StringBuilder();
    Generator<?> generator = CanonicalJsonProvider.PRETTY_GENERATOR_FACTORY.createGenerator(buf);
    generator.writeStartObject();
    for (Map.Entry<String, Canonical> e : myMap.entrySet()) {
      generator.write(e.getKey(), e.getValue());
    }
    generator.writeEnd();
    generator.close();
    return buf.toString();
  }


  @Override
  public String toString() {
    return CanonicalJsonProvider.isToStringPretty ? toPrettyString() : toCanonicalString();
  }


  /**
   * Return an unmodifiable instance that contains the same data as this.
   *
   * @return an unmodifiable instance
   */
  @Nonnull
  public CJObject unmodifiable() {
    return new CJObject(myMap, false, Collections::unmodifiableNavigableMap);
  }


  @Override
  @Nonnull
  public Collection<JsonValue> values() {
    return new MyValues(myMap.values());
  }


  @Override
  public void writeTo(@Nonnull Appendable writer) throws IOException {
    writer.append('{');
    boolean isNotFirst = false;
    for (Map.Entry<String, JsonValue> e : entrySet()) {
      if (isNotFirst) {
        writer.append(',');
      } else {
        isNotFirst = true;
      }

      CJString.format(writer, e.getKey());
      writer.append(':');
      ((Canonical) e.getValue()).writeTo(writer);
    }
    writer.append('}');
  }

}
