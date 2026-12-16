package com.pippsford.json.io;

import com.pippsford.json.Canonical;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.stream.JsonGenerator;

/**
 * A generator that delegates its operations onwards.
 *
 * @author Simon Greatrix on 24/04/2022.
 */
public class DelegatingGenerator<GeneratorType extends DelegatingGenerator<GeneratorType>> implements Generator<GeneratorType> {

  /** The delegate generator. */
  protected JsonGenerator delegate;


  /**
   * Constructor that allows the delegate to be set later.
   */
  protected DelegatingGenerator() {
    // do nothing
  }


  /**
   * New instance.
   *
   * @param delegate the generator delegate
   */
  public DelegatingGenerator(JsonGenerator delegate) {
    this.delegate = delegate;
  }


  @Override
  public void close() {
    delegate.close();
  }


  @Override
  public void flush() {
    delegate.flush();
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
    delegate = delegate.write(value);
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeEnd() {
    delegate = delegate.writeEnd();
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeKey(@Nonnull String name) {
    delegate = delegate.writeKey(name);
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeStartArray() {
    delegate = delegate.writeStartArray();
    return me();
  }


  @Nonnull
  @Override
  public GeneratorType writeStartObject() {
    delegate = delegate.writeStartObject();
    return me();
  }

}
