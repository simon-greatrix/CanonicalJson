package com.pippsford.json.io;

import com.pippsford.json.Canonical;
import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.primitive.CJNull;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.stream.JsonGenerationException;

/**
 * The in memory generator assembles the structure in memory.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
public abstract class InMemoryGenerator<GeneratorType extends InMemoryGenerator<GeneratorType>> implements Generator<GeneratorType> {


  /** Context for building an array. */
  protected static class ArrayContext extends GeneratorContext {

    private final ArrayBuilder builder = new ArrayBuilder();


    /**
     * New instance.
     *
     * @param parent the parent context, if any
     */
    protected ArrayContext(GeneratorContext parent) {
      super(parent);
    }


    @Override
    protected GeneratorContext writeEnd() {
      GeneratorContext myParent = getParent();
      assert myParent != null;
      myParent.writeValue(builder.build());
      return myParent;
    }


    @Override
    protected void writeKey(String key) {
      throw new JsonGenerationException("Cannot write key in array context");
    }


    @Override
    protected void writeValue(Canonical canonical) {
      prepareForValue();
      setWriting(canonical);
      builder.add(canonical);
      setWriting(null);
    }

  }



  /**
   * Context for building an object.
   */
  protected static class ObjectContext extends GeneratorContext {

    private final ObjectBuilder builder = new ObjectBuilder();

    private String key;


    /**
     * New instance.
     *
     * @param parent the parent context, if any
     */
    protected ObjectContext(GeneratorContext parent) {
      super(parent);
    }


    @Override
    protected void prepareForValue() {
      if (key == null) {
        throw new JsonGenerationException("Cannot write value in object context without key");
      }
    }


    @Override
    protected GeneratorContext writeEnd() {
      if (key != null) {
        throw new JsonGenerationException("Cannot end object when a key has an unwritten value");
      }
      GeneratorContext myParent = getParent();
      assert myParent != null;
      myParent.writeValue(builder.build());
      return myParent;
    }


    @Override
    protected void writeKey(String key) {
      if (this.key == null) {
        this.key = key;
        return;
      }
      throw new JsonGenerationException("Cannot write key twice in object context");
    }


    @Override
    protected void writeValue(Canonical canonical) {
      prepareForValue();
      setWriting(canonical);
      builder.add(key, canonical);
      setWriting(null);
      key = null;
    }

  }



  /**
   * Context for the root, outside any structure.
   */
  protected static class RootContext extends GeneratorContext {

    /** The output. */
    Canonical output = null;


    /** New instance. */
    protected RootContext() {
      super(null);
    }


    @Override
    protected void prepareForValue() {
      if (output != null) {
        throw new JsonGenerationException("Cannot write multiple values to root context");
      }
    }


    protected GeneratorContext writeEnd() {
      throw new JsonGenerationException("Cannot write end in root context");
    }


    @Override
    protected void writeKey(String key) {
      throw new JsonGenerationException("Cannot write key in root context");
    }


    @Override
    protected void writeValue(Canonical canonical) {
      prepareForValue();
      setWriting(canonical);
      output = canonical;
      setWriting(null);
    }

  }



  /**
   * The root context.
   */
  protected final RootContext root = new RootContext();

  /** The current context. */
  protected GeneratorContext context = root;


  /** New instance. */
  public InMemoryGenerator() {
    // do nothing
  }


  @Override
  public void close() {
    if (!(context instanceof RootContext)) {
      throw new JsonGenerationException("Close attempted with unfinished structures");
    }
    closeWith(((RootContext) context).output);
    ((RootContext) context).output = null;
  }


  /**
   * Close the generator, which has generated the specified value.
   *
   * @param canonical the value generated
   */
  protected abstract void closeWith(Canonical canonical);


  /**
   * Test if the current context is the root.
   *
   * @return true if in the root context
   */
  protected boolean isInRoot() {
    return context.getParent() == null;
  }


  /**
   * Get this instance as the correct type.
   *
   * @return this as the correct type
   */
  @SuppressWarnings("unchecked")
  protected GeneratorType me() {
    return (GeneratorType) this;
  }


  @Nonnull
  @Override
  public GeneratorType write(@Nullable Canonical value) {
    if (value == null) {
      value = CJNull.NULL;
    }
    context.writeValue(value);
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeEnd() {
    context = context.writeEnd();
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeKey(@Nonnull String name) {
    context.writeKey(name);
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeStartArray() {
    context = new ArrayContext(context);
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeStartObject() {
    context = new ObjectContext(context);
    return me();
  }

}
