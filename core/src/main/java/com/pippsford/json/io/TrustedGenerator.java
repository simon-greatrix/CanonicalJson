package com.pippsford.json.io;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.primitive.CJBase;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.CodePointOrder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonValue.ValueType;
import jakarta.json.stream.JsonGenerationException;

/**
 * A trusted generator passes the JSON on to a formatter immediately. If the keys of an object are out of sequence, an exception will be raised.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
class TrustedGenerator implements Generator<TrustedGenerator> {

  protected class ArrayContext extends GeneratorContext {

    private boolean writtenFirst = false;


    protected ArrayContext(GeneratorContext parent) {
      super(parent);
      formatter.writeArrayStart();
    }


    @Override
    protected void prepareForValue() {
      if (writtenFirst) {
        formatter.writeComma();
      } else {
        writtenFirst = true;
      }
    }


    @Override
    protected GeneratorContext writeEnd() {
      formatter.writeArrayEnd();
      return parent;
    }


    @Override
    protected void writeKey(String key) {
      throw new JsonGenerationException("Cannot write key in array context");
    }


    /**
     * {@inheritDoc}
     * Note: The value must be an instance of CJBase.
     */
    @Override
    protected void writeValue(Canonical canonical) {
      prepareForValue();
      setWriting(canonical);
      formatter.write((CJBase) canonical);
      setWriting(null);
    }

  }



  protected class ObjectContext extends GeneratorContext {

    protected String lastKey = null;

    protected boolean writtenFirst = false;

    protected boolean writtenKey = false;


    protected ObjectContext(GeneratorContext parent) {
      super(parent);
      formatter.writeObjectStart();
    }


    @Override
    protected void prepareForValue() {
      if (!writtenKey) {
        throw new JsonGenerationException("Cannot write value in object context without key");
      }
      writtenKey = false;
    }


    @Override
    protected GeneratorContext writeEnd() {
      formatter.writeObjectEnd();
      return parent;
    }


    @Override
    protected void writeKey(String key) {
      if (writtenKey) {
        throw new JsonGenerationException("Cannot write key twice in object context");
      }
      if (lastKey != null && CodePointOrder.INSTANCE.compare(lastKey, key) > -1) {
        throw new JsonGenerationException("Key " + Canonical.create(key) + " must not come after " + Canonical.create(lastKey));
      }
      lastKey = key;
      writtenKey = true;
      if (writtenFirst) {
        formatter.writeComma();
      } else {
        writtenFirst = true;
      }
      formatter.writeKey(key);
      formatter.writeColon();
    }


    /**
     * {@inheritDoc}
     * Note: The value must be an instance of CJBase.
     */
    @Override
    protected void writeValue(Canonical canonical) {
      prepareForValue();
      setWriting(canonical);
      formatter.write((CJBase) canonical);
      setWriting(null);
    }

  }



  protected class RootContext extends GeneratorContext {

    protected boolean hasWritten = false;


    protected RootContext() {
      super(null);
    }


    @Override
    protected void prepareForValue() {
      if (hasWritten) {
        throw new JsonGenerationException("Cannot write multiple values in root context");
      }
      hasWritten = true;
    }


    protected GeneratorContext writeEnd() {
      throw new JsonGenerationException("Cannot write end in root context");
    }


    @Override
    protected void writeKey(String key) {
      throw new JsonGenerationException("Cannot write key in root context");
    }


    /**
     * {@inheritDoc}
     * Note: The value must be an instance of CJBase.
     */
    @Override
    protected void writeValue(Canonical value) {
      prepareForValue();
      setWriting(value);
      formatter.write((CJBase) value);
      setWriting(null);
    }

  }



  private final Formatter formatter;

  private GeneratorContext context = new RootContext();


  TrustedGenerator(Formatter formatter) {
    this.formatter = formatter;
  }


  @Override
  public void close() {
    if (context instanceof RootContext) {
      formatter.close();
      return;
    }
    throw new JsonGenerationException("Closed attempted within structure");
  }


  @Override
  public void flush() {
    formatter.flush();
  }


  @Override
  @Nonnull
  public TrustedGenerator write(@Nullable Canonical value) {
    if (value == null) {
      context.writeValue(CJNull.NULL);
    } else if (value instanceof CJBase) {
      context.writeValue(value);
    } else if (value.getValueType() == ValueType.ARRAY) {
      context.setWriting(value);
      CJArray cjArray = (CJArray) value;
      writeStartArray();
      cjArray.canonicalForEach(this::write);
      writeEnd();
      context.setWriting(null);
    } else {
      context.setWriting(value);
      CJObject cjObject = (CJObject) value;
      writeStartObject();
      cjObject.canonicalForEach(this::write);
      writeEnd();
      context.setWriting(null);
    }
    return this;
  }


  @Override
  @Nonnull
  public TrustedGenerator writeEnd() {
    context = context.writeEnd();
    return this;
  }


  @Nonnull
  @Override
  public TrustedGenerator writeKey(@Nonnull String name) {
    context.writeKey(name);
    return this;
  }


  @Override
  @Nonnull
  public TrustedGenerator writeStartArray() {
    context.prepareForValue();
    context = new ArrayContext(context);
    return this;
  }


  @Override
  @Nonnull
  public TrustedGenerator writeStartObject() {
    context.prepareForValue();
    context = new ObjectContext(context);
    return this;
  }

}
