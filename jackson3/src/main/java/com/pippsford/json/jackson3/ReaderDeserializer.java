package com.pippsford.json.jackson3;

import com.pippsford.json.exception.JsonIOException;
import jakarta.json.stream.JsonParsingException;
import java.util.function.Function;
import java.util.function.Supplier;
import tools.jackson.core.JsonParser;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * A deserializer that reads a value from a {@link JacksonReader} and converts it to the required type. This is used for the concrete types of this library
 * where the module must supply the deserializer directly.
 *
 * @param <T> the type to deserialize
 *
 * @author Simon Greatrix
 */
class ReaderDeserializer<T> extends ValueDeserializer<T> {

  private final Supplier<? extends T> emptyValue;

  private final Function<JacksonReader, ? extends T> reader;

  private final Class<T> type;


  ReaderDeserializer(Class<T> type, Function<JacksonReader, ? extends T> reader, Supplier<? extends T> emptyValue) {
    this.type = type;
    this.reader = reader;
    this.emptyValue = emptyValue;
  }


  @Override
  public T deserialize(JsonParser p, DeserializationContext context) {
    try {
      return reader.apply(new JacksonReader(p));
    } catch (JsonIOException jsonIOException) {
      throw JacksonIOException.construct(jsonIOException.cause());
    } catch (JsonParsingException jsonParsingException) {
      jakarta.json.stream.JsonLocation l = jsonParsingException.getLocation();
      TokenStreamLocation location = new TokenStreamLocation(null, l.getStreamOffset(), (int) l.getLineNumber(), (int) l.getColumnNumber());
      throw new StreamReadException(p, jsonParsingException.getMessage(), location, jsonParsingException);
    }
  }


  @Override
  public T getEmptyValue(DeserializationContext context) {
    return emptyValue.get();
  }


  @Override
  public Class<?> handledType() {
    return type;
  }

}
