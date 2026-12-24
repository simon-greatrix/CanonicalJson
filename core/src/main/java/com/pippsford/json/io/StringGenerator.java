package com.pippsford.json.io;

import jakarta.annotation.Nullable;
import java.io.StringWriter;
import java.util.Map;
import java.util.Objects;

/**
 * A JSON Generator that produces a String.
 *
 * @author Simon Greatrix on 24/04/2022.
 */
public class StringGenerator extends DelegatingGenerator<StringGenerator> {

  /** The buffer used to store the output. */
  protected final StringWriter writer = new StringWriter();


  /**
   * New instance.
   *
   * @param factory factory used to create the generator.
   */
  public StringGenerator(@Nullable GeneratorFactory factory) {
    delegate = Objects.requireNonNullElseGet(factory, () -> new GeneratorFactory(null)).createGenerator(writer);
  }


  /**
   * New instance.
   *
   * @param config configuration for the factory used to create the generator.
   */
  public StringGenerator(@Nullable Map<String, ?> config) {
    delegate = new GeneratorFactory(config).createGenerator(writer);
  }


  /**
   * New instance using a default generator factory.
   */
  public StringGenerator() {
    delegate = new GeneratorFactory(null).createGenerator(writer);
  }


  public String toString() {
    return writer.toString();
  }

}
