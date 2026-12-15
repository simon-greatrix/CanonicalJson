package com.pippsford.json.jackson;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.pippsford.json.exception.JsonIOException;
import jakarta.json.stream.JsonParsingException;
import java.io.IOException;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A deserializer that reads a value from a {@link JacksonReader} and converts it to the required type. This is used for the concrete types of this library
 * where the module must supply the deserializer directly.
 *
 * @param <T> the type to deserialize
 *
 * @author Simon Greatrix
 */
class ReaderDeserializer<T> extends JsonDeserializer<T> {

  private final Supplier<? extends T> emptyValue;

  private final Function<JacksonReader, ? extends T> reader;

  private final Class<T> type;


  ReaderDeserializer(Class<T> type, Function<JacksonReader, ? extends T> reader, Supplier<? extends T> emptyValue) {
    this.type = type;
    this.reader = reader;
    this.emptyValue = emptyValue;
  }


  @Override
  public T deserialize(JsonParser p, DeserializationContext context) throws IOException {
    try {
      return reader.apply(new JacksonReader(p));
    } catch (JsonIOException jsonIOException) {
      throw jsonIOException.cause();
    } catch (JsonParsingException jsonParsingException) {
      jakarta.json.stream.JsonLocation l = jsonParsingException.getLocation();
      JsonLocation location = new JsonLocation(null, l.getStreamOffset(), (int) l.getLineNumber(), (int) l.getColumnNumber());
      throw new JsonParseException(p, jsonParsingException.getMessage(), location, jsonParsingException);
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
