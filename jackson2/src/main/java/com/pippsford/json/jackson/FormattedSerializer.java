package com.pippsford.json.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.pippsford.json.Canonical;
import java.io.IOException;
import java.util.function.Function;

/**
 * A serializer for types that are not themselves JSON values, but which have a JSON representation. The patch classes are the main users.
 *
 * @param <T> the type to serialize
 *
 * @author Simon Greatrix
 */
class FormattedSerializer<T> extends JsonSerializer<T> {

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
  public void serialize(T value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    Canonical canonical = converter.apply(value);
    if (gen instanceof CanonicalGenerator) {
      ((CanonicalGenerator) gen).writeRawCanonicalValue(canonical);
      return;
    }
    new JacksonGenerator(gen).generate(canonical);
  }

}
