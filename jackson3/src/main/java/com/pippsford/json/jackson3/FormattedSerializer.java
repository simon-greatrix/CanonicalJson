package com.pippsford.json.jackson3;

import com.pippsford.json.Canonical;
import java.util.function.Function;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * A serializer for types that are not themselves JSON values, but which have a JSON representation. The patch classes are the main users.
 *
 * @param <T> the type to serialize
 *
 * @author Simon Greatrix
 */
class FormattedSerializer<T> extends ValueSerializer<T> {

  private final Function<T, ? extends Canonical> converter;

  private final Class<T> type;


  FormattedSerializer(Class<T> type, Function<T, ? extends Canonical> converter) {
    this.type = type;
    this.converter = converter;
  }


  @Override
  public Class<T> handledType() {
    return type;
  }


  @Override
  public void serialize(T value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
    Canonical canonical = converter.apply(value);
    if (gen instanceof CanonicalGenerator) {
      ((CanonicalGenerator) gen).writeRawCanonicalValue(canonical);
      return;
    }
    new JacksonGenerator(gen).generate(canonical);
  }

}
