package com.pippsford.json;

import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.exception.BadIndexException;
import com.pippsford.json.exception.IncorrectTypeException;
import com.pippsford.json.exception.MissingItemException;
import com.pippsford.json.io.Generator;
import com.pippsford.json.primitive.CJBoolean;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.CJTrue;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Representation of an array in JSON.
 *
 * <p>No entry in the list can be null. If you try to add one, it will be replaced by a Canonical instance holding a null.
 *
 * <p>As JSON arrays can contain mixed content, this class provides type-checking accessors to the array members. There are multiple varieties of each accessor
 * which obey these contracts:
 *
 * <dl>
 * <dt><code>opt<i>Type</i>(index)</code></dt>
 * <dd>
 * <ul>
 * <li>If the index is less than zero, or greater than or equal to the size of this array, returns null.
 * <li>If the entry is not the required type, returns null.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 *
 * <dt><code>get<i>Type</i>(index, default)</code></dt>
 * <dd>
 * <ul>
 * <li>If the index is less than zero, or greater than or equal to the size of this array, returns the default.
 * <li>If the entry is not the required type, returns the default.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * <dt><code>get<i>Type</i>(index, function)</code></dt>
 * <dd>
 * <ul>
 * <li>If the index is less than zero, or greater than or equal to the size of this array, invokes the function to derive a suitable value.
 * <li>If the entry is not the required type, invokes the function to derive a suitable value.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * <dt><code>get<i>Type</i>(index)</code></dt>
 * <dd>
 * <ul>
 * <li>If the index is less than zero, or greater than or equal to the size of this array, throws a {@link BadIndexException}.
 * <li>If the entry is not the required type, throws an {@link IncorrectTypeException}.
 * <li>Otherwise returns the entry
 * </ul>
 * </dd>
 * </dl>
 *
 * <p>The numeric accessors follow the normal Java rules for primitive type conversions and consider any number to be the correct type. For example, if you
 * call {@link #getInt(int)} and the element contains the Long value 1L&lt;&lt;50, then the call returns the value of Integer.MAX_VALUE, as would be expected
 * for a narrowing primitive conversion, rather than throwing a <code>IncorrectTypeException</code>.
 */
public class CJArray implements JsonArray, RandomAccess, CJStructure, Canonical {

  /** An unmodifiable empty object. */
  public static final CJArray EMPTY = new CJArray().unmodifiable();



  static class MyIterator implements ListIterator<JsonValue> {

    private final ListIterator<Canonical> me;


    MyIterator(ListIterator<Canonical> me) {
      this.me = me;
    }


    @Override
    public void add(JsonValue jsonValue) {
      me.add(Canonical.cast(jsonValue));
    }


    @Override
    public boolean hasNext() {
      return me.hasNext();
    }


    @Override
    public boolean hasPrevious() {
      return me.hasPrevious();
    }


    @Override
    public JsonValue next() {
      return me.next();
    }


    @Override
    public int nextIndex() {
      return me.nextIndex();
    }


    @Override
    public JsonValue previous() {
      return me.previous();
    }


    @Override
    public int previousIndex() {
      return me.previousIndex();
    }


    @Override
    public void remove() {
      me.remove();
    }


    @Override
    public void set(JsonValue jsonValue) {
      me.set(Canonical.cast(jsonValue));
    }

  }



  /**
   * Spliterator over JsonValues instead of Canonicals. I'm not sure why Java requires a wrapper as every Canonical is a JsonValue, but it is happier with one.
   */
  static class MySpliterator implements Spliterator<JsonValue> {

    private final Spliterator<Canonical> me;


    MySpliterator(Spliterator<Canonical> me) {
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
    public boolean tryAdvance(Consumer<? super JsonValue> action) {
      return me.tryAdvance(action);
    }


    @Override
    public Spliterator<JsonValue> trySplit() {
      Spliterator<Canonical> newSplit = me.trySplit();
      if (newSplit != null) {
        return new MySpliterator(newSplit);
      }
      return null;
    }

  }


  /**
   * Convert a collection into a JsonArray.
   *
   * @param c the collection
   *
   * @return the JsonArray
   */
  @Nonnull
  public static CJArray asArray(@Nullable Collection<?> c) {
    if (c == null) {
      return new CJArray();
    }

    if (c instanceof CJArray) {
      return (CJArray) c;
    }
    CJArray out = new CJArray(c.size());
    for (Object o : c) {
      out.add(Canonical.cast(o));
    }
    return out;
  }


  /**
   * Create an object, that must be some kind of array, into a canonical JSON array.
   *
   * @param value the object, that must be an array
   *
   * @return the CJArray equivalent.
   */
  @Nonnull
  public static CJArray asArrayFromArray(@Nonnull Object value) {
    Objects.requireNonNull(value);
    if (!value.getClass().isArray()) {
      throw new IllegalArgumentException("Value " + value.getClass() + " is not an array");
    }
    int length = Array.getLength(value);
    CJArray out = new CJArray(length);
    for (int i = 0; i < length; i++) {
      out.add(Canonical.cast(Array.get(value, i)));
    }
    return out;
  }


  /**
   * Create a new builder.
   *
   * @return the builder
   */
  @Nonnull
  public static ArrayBuilder builder() {
    return new ArrayBuilder();
  }


  /**
   * Ensure a collection contains no actual nulls.
   *
   * @param c the collection
   *
   * @return a collection with the nulls replaced with JSON nulls.
   */
  static Collection<Canonical> fixCollection(Collection<? extends JsonValue> c) {
    if (c instanceof CJArray) {
      // already fixed
      return ((CJArray) c).myList;
    }

    ArrayList<Canonical> list = new ArrayList<>(c.size());
    for (JsonValue jv : c) {
      list.add(Canonical.cast(jv));
    }
    return list;
  }


  /** The backing list. */
  private final List<Canonical> myList;


  /** New instance. */
  public CJArray() {
    myList = new ArrayList<>();
  }


  /**
   * New instance.
   *
   * @param size the initial capacity
   */
  public CJArray(int size) {
    myList = new ArrayList<>(size);
  }


  /**
   * New instance containing the JSON representation of the collection's elements.
   *
   * @param c the collection of values
   */
  public CJArray(@Nullable Collection<?> c) {
    myList = new ArrayList<>(asArray(c).myList);
  }


  private CJArray(CJArray jsonValues, int fromIndex, int toIndex) {
    myList = jsonValues.myList.subList(fromIndex, toIndex);
  }


  private CJArray(List<Canonical> list) {
    myList = list;
  }


  /**
   * Add a boolean to the end of this array.
   *
   * @param value the value
   *
   * @return true
   */
  public boolean add(@Nullable Boolean value) {
    return add(CJTrue.valueOf(value));
  }


  /**
   * Add a boolean at the specified index in this array.
   *
   * @param index the index
   * @param value the value
   */
  public void add(int index, @Nullable Boolean value) {
    add(index, CJTrue.valueOf(value));
  }


  /**
   * Add a number at the specified index in this array.
   *
   * @param index  the index
   * @param number the number
   */
  public void add(int index, @Nullable Number number) {
    add(index, number != null ? CJNumber.cast(number) : CJNull.NULL);
  }


  @Override
  public void add(int index, @Nullable JsonValue element) {
    myList.add(index, Canonical.cast(element));
  }


  /**
   * Add a string at the specified index in this array.
   *
   * @param index  the index
   * @param string the string
   */
  public void add(int index, @Nullable String string) {
    add(index, string != null ? CJString.create(string) : CJNull.NULL);
  }


  /**
   * Add a number to the end of this array.
   *
   * @param number the number
   *
   * @return true
   */
  public boolean add(@Nullable Number number) {
    return add(number != null ? CJNumber.cast(number) : CJNull.NULL);
  }


  @Override
  public boolean add(@Nullable JsonValue e) {
    return myList.add(Canonical.cast(e));
  }


  /**
   * Add a string to the end of this array.
   *
   * @param string the string
   *
   * @return true
   */
  public boolean add(@Nullable String string) {
    return add(string != null ? CJString.create(string) : CJNull.NULL);
  }


  @Override
  public boolean addAll(@Nonnull Collection<? extends JsonValue> c) {
    return myList.addAll(fixCollection(c));
  }


  @Override
  public boolean addAll(int index, @Nonnull Collection<? extends JsonValue> c) {
    return myList.addAll(index, fixCollection(c));
  }


  /**
   * Add a null to the end of this array.
   *
   * @return true
   */
  public boolean addNull() {
    return add(CJNull.NULL);
  }


  /**
   * Add a null to the array at the given index.
   *
   * @param index the index
   */
  public void addNull(int index) {
    add(index, CJNull.NULL);
  }


  @Nonnull
  @Override
  public CJArray asJsonArray() {
    return this;
  }


  /**
   * Offer every element of the collection to the provided consumer as a canonical JSON value.
   *
   * @param action the consumer
   */
  public void canonicalForEach(@Nonnull Consumer<? super Canonical> action) {
    myList.forEach(action);
  }


  /**
   * An iterator across the canonical representation of the values in this.
   *
   * @return the iterator
   */
  @Nonnull
  public Iterator<Canonical> canonicalIterator() {
    return canonicalListIterator(0);
  }


  /**
   * A list iterator across the canonical representation of the values in this.
   *
   * @return the list iterator
   */
  @Nonnull
  public ListIterator<Canonical> canonicalListIterator() {
    return myList.listIterator();
  }


  /**
   * A list iterator across the canonical representation of the values in this.
   *
   * @param index the index to start at
   *
   * @return the list iterator
   */
  @Nonnull
  public ListIterator<Canonical> canonicalListIterator(int index) {
    return myList.listIterator(index);
  }


  /**
   * Get a parallel stream of the Canonical items in this.
   *
   * @return the stream
   */
  @Nonnull
  public Stream<Canonical> canonicalParallelStream() {
    return myList.parallelStream();
  }


  /**
   * Get a spliterator instance on the Canonical items in this.
   *
   * @return the spliterator
   */
  @Nonnull
  public Spliterator<Canonical> canonicalSpliterator() {
    return myList.spliterator();
  }


  /**
   * Get a sequential stream of the Canonical items in this.
   *
   * @return the stream
   */
  @Nonnull
  public Stream<Canonical> canonicalStream() {
    return myList.stream();
  }


  private void checkIndex(int index) {
    int s = size();
    if (index < 0 || s <= index) {
      throw new BadIndexException(s - 1, index);
    }
  }


  @Override
  public void clear() {
    myList.clear();
  }


  /**
   * {@inheritDoc}
   *
   * <p>NOTE: This method makes no distinction between JSON null and Java null.</p>
   */
  @Override
  public boolean contains(@Nullable Object o) {
    return myList.contains(Canonical.cast(o));
  }


  @Override
  public boolean containsAll(@Nonnull Collection<?> c) {
    for (Object o : c) {
      if (!myList.contains(Canonical.cast(o))) {
        return false;
      }
    }
    return true;
  }


  @Nonnull
  @Override
  public CJArray copy() {
    CJArray other = new CJArray(this);
    other.replaceAll(Canonical::create);
    return other;
  }


  /**
   * Ensure the underlying list has enough capacity to store the requested number of entries, if possible.
   *
   * @param size the requested number of entries to accommodate.
   */
  public void ensureCapacity(int size) {
    // Cannot ensure capacity of sub-lists.
    if (myList instanceof ArrayList) {
      ((ArrayList<?>) myList).ensureCapacity(size);
    }
  }


  @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    return myList.equals(o);
  }


  @Override
  public void forEach(@Nonnull Consumer<? super JsonValue> action) {
    myList.forEach(action);
  }


  @Nonnull
  @Override
  public Canonical get(int index) {
    checkIndex(index);
    return myList.get(index);
  }


  /**
   * Get an array from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the array, or the default
   */
  @Nullable
  public CJArray getArray(int index, @Nonnull IntFunction<JsonArray> defaultValue) {
    IntFunction<CJArray> function = x -> {
      JsonArray array = defaultValue.apply(x);
      return array != null ? asArray(array) : null;
    };
    return optional(CJArray.class, index, function);
  }


  /**
   * Get an array from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the array, or the default
   */
  @Nullable
  public CJArray getArray(int index, @Nullable JsonArray defaultValue) {
    CJArray defaultArray = defaultValue != null ? asArray(defaultValue) : null;
    return optional(CJArray.class, index, defaultArray);
  }


  /**
   * Get an array from the array.
   *
   * @param index the values index in the array
   *
   * @return the array
   */
  @Nonnull
  public CJArray getArray(int index) {
    return require(CJArray.class, ValueType.ARRAY, index);
  }


  /**
   * Get a big decimal from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the big decimal, or the default
   */
  @Nullable
  public BigDecimal getBigDecimal(int index, @Nullable BigDecimal defaultValue) {
    Number n = optional(Number.class, index);
    if (n == null) {
      return defaultValue;
    }
    return Canonical.toBigDecimal(n);
  }


  /**
   * Get a big decimal from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the big decimal, or the default
   */
  @Nullable
  public BigDecimal getBigDecimal(int index, @Nonnull IntFunction<BigDecimal> defaultValue) {
    Number n = optional(Number.class, index);
    if (n == null) {
      return defaultValue.apply(index);
    }
    return Canonical.toBigDecimal(n);
  }


  /**
   * Get a big decimal from the array.
   *
   * @param index the values index in the array
   *
   * @return the big decimal
   */
  @Nonnull
  public BigDecimal getBigDecimal(int index) {
    Number n = require(Number.class, ValueType.NUMBER, index);
    BigDecimal value = Canonical.toBigDecimal(n);
    assert value != null;
    return value;
  }


  /**
   * Get a big integer from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the big integer, or the default
   */
  @Nullable
  public BigInteger getBigInteger(int index, @Nullable BigInteger defaultValue) {
    Number n = optional(Number.class, index);
    if (n == null) {
      return defaultValue;
    }
    return Canonical.toBigInteger(n);
  }


  /**
   * Get a big integer from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the big integer, or the default
   */
  @Nullable
  public BigInteger getBigInteger(int index, @Nonnull IntFunction<BigInteger> defaultValue) {
    Number n = optional(Number.class, index);
    if (n == null) {
      return defaultValue.apply(index);
    }
    return Canonical.toBigInteger(n);
  }


  /**
   * Get a big integer from the array.
   *
   * @param index the values index in the array
   *
   * @return the big integer
   */
  @Nonnull
  public BigInteger getBigInteger(int index) {
    Number n = require(Number.class, ValueType.NUMBER, index);
    BigInteger value = Canonical.toBigInteger(n);
    assert value != null;
    return value;
  }


  /**
   * Get a Boolean from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the Boolean, or the default
   */
  public boolean getBoolean(int index, boolean defaultValue) {
    return optional(Boolean.class, index, defaultValue);
  }


  /**
   * Get a Boolean from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the Boolean, or the default
   */
  public boolean getBoolean(int index, @Nonnull IntPredicate defaultValue) {
    Boolean value = optional(Boolean.class, index);
    return (value != null) ? value : defaultValue.test(index);
  }


  /**
   * Get a Boolean from the array.
   *
   * @param index the values index in the array
   *
   * @return the Boolean
   */
  public boolean getBoolean(int index) {
    checkIndex(index);
    JsonValue canonical = get(index);
    Object value = Canonical.getValue(canonical);
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    throw new IncorrectTypeException(index, IS_BOOLEAN, canonical.getValueType());
  }


  /**
   * Get the canonical JSON value at index <code>i</code>.
   *
   * @param i the index
   *
   * @return the canonical JSON value
   */
  @Nonnull
  public Canonical getCanonical(int i) {
    return myList.get(i);
  }


  /**
   * Get a double from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the double, or the default
   */
  public double getDouble(int index, double defaultValue) {
    Double n = optDouble(index);
    return (n != null) ? n : defaultValue;
  }


  /**
   * Get a double from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the double, or the default
   */
  public double getDouble(int index, @Nonnull IntToDoubleFunction defaultValue) {
    Double n = optDouble(index);
    return (n != null) ? n : defaultValue.applyAsDouble(index);
  }


  /**
   * Get a double from the array.
   *
   * @param index the values index in the array
   *
   * @return the double
   */
  public double getDouble(int index) {
    checkIndex(index);
    JsonValue primitive = get(index);
    Double d = CJNumber.toDouble(primitive);
    if (d != null) {
      return d;
    }
    throw new IncorrectTypeException(index, ValueType.NUMBER, primitive.getValueType());
  }


  @Nonnull
  @Override
  public List<Object> getExternalValue() {
    ArrayList<Object> list = new ArrayList<>(size());
    for (Canonical canonical : myList) {
      list.add(canonical.getValue());
    }
    return list;
  }


  /**
   * Get an integer from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the integer, or the default
   */
  public int getInt(int index, int defaultValue) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.intValue() : defaultValue;
  }


  /**
   * Get an integer from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the integer, or the default
   */
  public int getInt(int index, @Nonnull IntUnaryOperator defaultValue) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.intValue() : defaultValue.applyAsInt(index);
  }


  /**
   * Get an integer from the array.
   *
   * @return the integer
   */
  @Override
  public int getInt(int index) {
    return require(Number.class, ValueType.NUMBER, index).intValue();
  }


  @Override
  @Nonnull
  public CJArray getJsonArray(int index) {
    return requireJson(CJArray.class, ValueType.ARRAY, index);
  }


  /**
   * Returns the Boolean value to which the specified index is mapped. This is a convenience method for
   * (CJBoolean)get(index) to get the value.
   *
   * @param index the index whose associated value is to be returned
   *
   * @return the Boolean value to which the specified index is mapped, or null if this object contains no mapping for the name
   * @throws IncorrectTypeException if the value to which the specified index is mapped is not assignable to JsonTrue
   *                                or JsonFalse types
   */
  @Nonnull
  public CJBoolean getJsonBoolean(int index) {
    Canonical canonical = get(index);
    if (canonical instanceof CJBoolean cjBoolean) {
      return cjBoolean;
    }
    throw new IncorrectTypeException(index, Set.of(ValueType.TRUE, ValueType.FALSE), canonical.getValueType());

  }


  @Nonnull
  @Override
  public CJNumber getJsonNumber(int index) {
    return requireJson(CJNumber.class, ValueType.NUMBER, index);
  }


  @Nonnull
  @Override
  public CJObject getJsonObject(int index) {
    return requireJson(CJObject.class, ValueType.OBJECT, index);
  }


  @Nonnull
  @Override
  public CJString getJsonString(int index) {
    return requireJson(CJString.class, ValueType.STRING, index);
  }


  /**
   * Get a long from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the long, or the default
   */
  public long getLong(int index, @Nonnull IntToLongFunction defaultValue) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.longValue() : defaultValue.applyAsLong(index);
  }


  /**
   * Get a long from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the long, or the default
   */
  public long getLong(int index, long defaultValue) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.longValue() : defaultValue;
  }


  /**
   * Get a long from the array.
   *
   * @param index the values index in the array
   *
   * @return the long
   */
  public long getLong(int index) {
    Number n = require(Number.class, ValueType.NUMBER, index);
    return n.longValue();
  }


  /**
   * Get an object from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the object, or the default
   */
  @Nullable
  public CJObject getObject(int index, @Nonnull IntFunction<JsonObject> defaultValue) {
    IntFunction<CJObject> defaultObject = x -> {
      JsonObject object = defaultValue.apply(x);
      return object != null ? CJObject.asObject(object) : null;
    };
    return optional(CJObject.class, index, defaultObject);
  }


  /**
   * Get an object from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the object, or the default
   */
  public CJObject getObject(int index, JsonObject defaultValue) {
    CJObject defaultObject = (defaultValue != null) ? CJObject.asObject(defaultValue) : null;
    return optional(CJObject.class, index, defaultObject);
  }


  /**
   * Get an object from the array.
   *
   * @param index the values index in the array
   *
   * @return the object
   */
  @Nonnull
  public CJObject getObject(int index) {
    return require(CJObject.class, ValueType.OBJECT, index);
  }


  /**
   * Get a String from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the String, or the default
   */
  @Nullable
  public String getString(int index, @Nonnull IntFunction<String> defaultValue) {
    return optional(String.class, index, defaultValue);
  }


  /**
   * Get a String from the array.
   *
   * @param index        the index
   * @param defaultValue the default
   *
   * @return the String, or the default
   */
  @Nullable
  public String getString(int index, @Nullable String defaultValue) {
    return optional(String.class, index, defaultValue);
  }


  /**
   * Get a String from the array.
   *
   * @param index the values index in the array
   *
   * @return the String
   */
  @Nonnull
  @Override
  public String getString(int index) {
    return require(String.class, ValueType.STRING, index);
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
  public CJArray getValue() {
    return this;
  }


  @Nonnull
  @Override
  public <T> T getValueSafe(@Nonnull Class<T> reqType) {
    return reqType.cast(this);
  }


  @Nonnull
  @Override
  public ValueType getValueType() {
    return ValueType.ARRAY;
  }


  @Nonnull
  @Override
  public <T extends JsonValue> List<T> getValuesAs(Class<T> clazz) {
    return getValuesAs(clazz::cast);
  }


  @Nonnull
  @Override
  public <T, K extends JsonValue> List<T> getValuesAs(@Nonnull Function<K, T> func) {
    ArrayList<T> array = new ArrayList<>(size());
    forEach(jv -> {
      @SuppressWarnings("unchecked")
      K kv = (K) jv;
      array.add(func.apply(kv));
    });
    return array;
  }


  @Override
  public int hashCode() {
    return myList.hashCode();
  }


  /**
   * {@inheritDoc}
   *
   * <p>NOTE: This method does not distinguish between JSON null and Java null.</p>
   */
  @Override
  public int indexOf(Object o) {
    return myList.indexOf(Canonical.cast(o));
  }


  @Override
  public boolean isEmpty() {
    return myList.isEmpty();
  }


  @Override
  public boolean isNull(int index) {
    return get(index).getValueType().equals(ValueType.NULL);
  }


  @Override
  @Nonnull
  public Iterator<JsonValue> iterator() {
    return listIterator(0);
  }


  @Override
  public int lastIndexOf(@Nullable Object o) {
    return myList.lastIndexOf(Canonical.cast(o));
  }


  @Override
  @Nonnull
  public ListIterator<JsonValue> listIterator() {
    return listIterator(0);
  }


  @Override
  @Nonnull
  public ListIterator<JsonValue> listIterator(int index) {
    return new MyIterator(myList.listIterator(index));
  }


  /**
   * Get an array from the array.
   *
   * @param index the values index in the array
   *
   * @return the array, or null
   */
  @Nullable
  public CJArray optArray(int index) {
    return optional(CJArray.class, index);
  }


  /**
   * Get a big decimal from the array.
   *
   * @param index the values index in the array
   *
   * @return the big decimal, or null
   */
  @Nullable
  public BigDecimal optBigDecimal(int index) {
    Number n = optional(Number.class, index);
    return Canonical.toBigDecimal(n);
  }


  /**
   * Get a big integer from the array.
   *
   * @param index the values index in the array
   *
   * @return the big integer, or null
   */
  @Nullable
  public BigInteger optBigInteger(int index) {
    Number n = optional(Number.class, index);
    return Canonical.toBigInteger(n);
  }


  /**
   * Get a Boolean from the array.
   *
   * @param index the values index in the array
   *
   * @return the Boolean, or null
   */
  @Nullable
  public Boolean optBoolean(int index) {
    return optional(Boolean.class, index);
  }


  /**
   * Get a double from the array.
   *
   * @param index the values index in the array
   *
   * @return the double, or null
   */
  @Nullable
  public Double optDouble(int index) {
    if (index < 0 || size() <= index) {
      return null;
    }
    JsonValue p = get(index);
    return CJNumber.toDouble(p);
  }


  /**
   * Get an integer from the array.
   *
   * @param index the values index in the array
   *
   * @return the integer, or null
   */
  @Nullable
  public Integer optInt(int index) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.intValue() : null;
  }


  /**
   * Get a long from the array.
   *
   * @param index the values index in the array
   *
   * @return the long, or null
   */
  @Nullable
  public Long optLong(int index) {
    Number n = optional(Number.class, index);
    return (n != null) ? n.longValue() : null;
  }


  /**
   * Get an object from the array.
   *
   * @param index the values index in the array
   *
   * @return the object, or null
   */
  @Nullable
  public CJObject optObject(int index) {
    return optional(CJObject.class, index);
  }


  /**
   * Get a String from the array.
   *
   * @param index the values index in the array
   *
   * @return the String, or null
   */
  @Nullable
  public String optString(int index) {
    return optional(String.class, index);
  }


  /**
   * Get the primitive at the given array index. Will be null if the index is out of range.
   *
   * @param i the array index
   *
   * @return the primitive or null.
   */
  @Nullable
  public Canonical optValue(int i) {
    if (i < 0 || size() <= i) {
      return null;
    }
    return get(i);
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
    ListIterator<Canonical> iterator = myList.listIterator();
    while (iterator.hasNext()) {
      Canonical current = iterator.next();
      switch (current.getValueType()) {
        case ARRAY:
          // recurse into array
          ((CJArray) current).optimiseStorage(values);
          break;
        case OBJECT:
          ((CJObject) current).optimiseStorage(values);
          break;
        default:
          Canonical single = values.computeIfAbsent(current, c -> c);
          if (single != current) {
            iterator.set(single);
          }
          break;
      }
    }
  }


  @Nullable
  private <T> T optional(@Nonnull Class<T> clazz, int index) {
    return optional(clazz, index, (IntFunction<T>) i -> null);
  }


  @Nullable
  private <T> T optional(@Nonnull Class<T> clazz, int index, @Nonnull IntFunction<T> function) {
    if (index < 0 || size() <= index) {
      return function.apply(index);
    }
    Object value = myList.get(index).getValue();
    if (clazz.isInstance(value)) {
      return clazz.cast(value);
    }
    return function.apply(index);
  }


  private <T> T optional(@Nonnull Class<T> clazz, int index, @Nullable T defaultValue) {
    return optional(clazz, index, (IntFunction<T>) i -> defaultValue);
  }


  @Override
  @Nonnull
  public Stream<JsonValue> parallelStream() {
    return myList.parallelStream().map(JsonValue.class::cast);
  }


  @Nonnull
  @Override
  public Canonical remove(int index) {
    checkIndex(index);
    return myList.remove(index);
  }


  /**
   * {@inheritDoc}
   *
   * <p>NOTE: This method makes no distinction between JSON null and Java null.</p>
   */
  @Override
  public boolean remove(@Nullable Object o) {
    return myList.remove(Canonical.cast(o));
  }


  @Override
  public boolean removeAll(@Nonnull Collection<?> c) {
    boolean b = false;
    for (Object o : c) {
      if (myList.remove(Canonical.cast(o))) {
        b = true;
      }
    }
    return b;
  }


  @Override
  public boolean removeIf(@Nonnull Predicate<? super JsonValue> filter) {
    return myList.removeIf(filter);
  }


  @Override
  public void replaceAll(@Nonnull UnaryOperator<JsonValue> operator) {
    myList.replaceAll(p -> Canonical.cast(operator.apply(p)));
  }


  private <T> T require(@Nonnull Class<T> clazz, @Nonnull ValueType type, int index) {
    checkIndex(index);
    Canonical canonical = myList.get(index);
    Object value = canonical.getValue();
    if (clazz.isInstance(value)) {
      return clazz.cast(value);
    }
    throw new IncorrectTypeException(index, type, canonical.getValueType());
  }


  private <T> T requireJson(@Nonnull Class<T> clazz, @Nonnull ValueType type, int index) {
    if (index < 0 || size() <= index) {
      throw new MissingItemException(index, type);
    }
    Canonical canonical = myList.get(index);
    if (clazz.isInstance(canonical)) {
      return clazz.cast(canonical);
    }
    throw new IncorrectTypeException(index, type, canonical.getValueType());
  }


  @Override
  public boolean retainAll(@Nonnull Collection<?> c) {
    HashSet<Canonical> set = new HashSet<>();
    for (Object o : c) {
      set.add(Canonical.cast(o));
    }
    return myList.retainAll(set);
  }


  @Override
  @Nonnull
  public Canonical set(int index, @Nullable JsonValue element) {
    return myList.set(index, Canonical.cast(element));
  }


  /**
   * Set the value at the given index to the specified boolean, returning the old value.
   *
   * @param index the index to set
   * @param value the boolean to set
   *
   * @return the old value
   */
  @Nonnull
  public Canonical set(int index, @Nullable Boolean value) {
    return myList.set(index, CJTrue.valueOf(value));
  }


  /**
   * Set the value at the given index to the specified number, returning the old value.
   *
   * @param index  the index to set
   * @param number the number to set
   *
   * @return the old value
   */
  @Nonnull
  public Canonical set(int index, @Nullable Number number) {
    Canonical p = (number != null) ? CJNumber.cast(number) : CJNull.NULL;
    return myList.set(index, p);
  }


  /**
   * Set the value at the given index to the specified string, returning the old value.
   *
   * @param index  the index to set
   * @param string the string to set
   *
   * @return the old value
   */
  @Nonnull
  public Canonical set(int index, @Nullable String string) {
    Canonical p = (string != null) ? CJString.create(string) : CJNull.NULL;
    return myList.set(index, p);
  }


  /**
   * Set the value at the given index to null, returning the old value.
   *
   * @param index the index
   *
   * @return the old value
   */
  @Nonnull
  public Canonical setNull(int index) {
    return myList.set(index, CJNull.NULL);
  }


  @Override
  public int size() {
    return myList.size();
  }


  @Override
  public void sort(@Nullable Comparator<? super JsonValue> c) {
    myList.sort(c);
  }


  @Override
  @Nonnull
  public Spliterator<JsonValue> spliterator() {
    return new MySpliterator(myList.spliterator());
  }


  @Override
  @Nonnull
  public Stream<JsonValue> stream() {
    return myList.stream().map(JsonValue.class::cast);
  }


  @Override
  @Nonnull
  public CJArray subList(int fromIndex, int toIndex) {
    return new CJArray(this, fromIndex, toIndex);
  }


  @Override
  @Nonnull
  public Object[] toArray() {
    return myList.toArray();
  }


  @Override
  @Nonnull
  public <T> T[] toArray(@Nonnull T[] a) {
    return myList.toArray(a);
  }


  @Override
  @Nonnull
  public <T> T[] toArray(@Nonnull IntFunction<T[]> generator) {
    return myList.toArray(generator);
  }


  @Nonnull
  @Override
  public String toCanonicalString() {
    StringBuilder buf = new StringBuilder();
    Generator<?> generator = CanonicalJsonProvider.CANONICAL_GENERATOR_FACTORY.createGenerator(buf);
    generator.writeStartArray();
    for (Canonical c : myList) {
      generator.write(c);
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
    generator.writeStartArray();
    for (Canonical c : myList) {
      generator.write(c);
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
   * Create an unmodifiable wrapper for the data in this.
   *
   * @return an unmodifiable view onto the same data
   */
  @Nonnull
  public CJArray unmodifiable() {
    return new CJArray(Collections.unmodifiableList(myList));
  }


  @Override
  public void writeTo(@Nonnull Appendable writer) throws IOException {
    writer.append('[');
    int length = size();
    for (int i = 0; i < length; i++) {
      if (i > 0) {
        writer.append(',');
      }
      Canonical.cast(get(i)).writeTo(writer);
    }
    writer.append(']');
  }

}
