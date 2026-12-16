package com.pippsford.json;

import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.builder.BuilderFactory;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.io.CJReader;
import com.pippsford.json.io.CJWriter;
import com.pippsford.json.io.Generator;
import com.pippsford.json.io.GeneratorFactory;
import com.pippsford.json.io.ReaderFactory;
import com.pippsford.json.io.WriterFactory;
import com.pippsford.json.merge.Merge;
import com.pippsford.json.merge.MergeDiff;
import com.pippsford.json.parser.CJParser;
import com.pippsford.json.parser.Parser;
import com.pippsford.json.parser.ParserFactory;
import com.pippsford.json.patch.Patch;
import com.pippsford.json.patch.PatchBuilder;
import com.pippsford.json.patch.PatchFactory;
import com.pippsford.json.pointer.JsonExtendedPointer;
import com.pippsford.json.pointer.PointerFactory;
import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.json.spi.JsonProvider;
import jakarta.json.stream.JsonGenerator;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Map;

/**
 * The provider.
 *
 * @author Simon Greatrix on 15/01/2020.
 */
public class CanonicalJsonProvider extends JsonProvider {

  static final GeneratorFactory CANONICAL_GENERATOR_FACTORY = new GeneratorFactory(Map.of(
      GeneratorFactory.TRUST_KEY_ORDER, true
  ));

  static final GeneratorFactory PRETTY_GENERATOR_FACTORY = new GeneratorFactory(Map.of(
      JsonGenerator.PRETTY_PRINTING, true,
      GeneratorFactory.TRUST_KEY_ORDER, true,
      GeneratorFactory.SMALL_STRUCTURE_LIMIT, 20
  ));

  static boolean isToStringPretty = false;


  /**
   * Do "toString()" methods generate canonical or pretty JSON?.
   *
   * @return true if the output will be pretty.
   */
  public static boolean isToStringPretty() {
    return isToStringPretty;
  }


  /**
   * Set the "toString()" method to generate pretty JSON.
   *
   * @param isToStringPretty true if the output should be pretty.
   */
  public static void setIsToStringPretty(boolean isToStringPretty) {
    CanonicalJsonProvider.isToStringPretty = isToStringPretty;
  }


  /** New instance. */
  public CanonicalJsonProvider() {
    // default constructor
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder(@Nullable JsonArray array) {
    return array != null ? createBuilderFactory(null).createArrayBuilder(array) : createArrayBuilder();
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder(@Nonnull Collection<?> collection) {
    return createBuilderFactory(null).createArrayBuilder(collection);
  }


  @Override
  @Nonnull
  public ArrayBuilder createArrayBuilder() {
    return createBuilderFactory(null).createArrayBuilder();
  }


  @Override
  @Nonnull
  public BuilderFactory createBuilderFactory(@Nullable Map<String, ?> config) {
    // Our ArrayBuilder and ObjectBuilder do not take any configuration, so we discard what was specified.
    return new BuilderFactory();
  }


  @Override
  @Nonnull
  public Patch createDiff(@Nonnull JsonStructure source, @Nonnull JsonStructure target) {
    return PatchFactory.create(source, target);
  }


  @Override
  @Nonnull
  public Generator<?> createGenerator(@Nonnull Writer writer) {
    return createGeneratorFactory(null).createGenerator(writer);
  }


  @Override
  @Nonnull
  public Generator<?> createGenerator(@Nonnull OutputStream out) {
    return createGeneratorFactory(null).createGenerator(out);
  }


  @Override
  @Nonnull
  public GeneratorFactory createGeneratorFactory(@Nullable Map<String, ?> config) {
    return new GeneratorFactory(config);
  }


  @Override
  @Nonnull
  public Merge createMergeDiff(@Nonnull JsonValue source, @Nonnull JsonValue target) {
    return MergeDiff.create(source, target);
  }


  @Override
  @Nonnull
  public Merge createMergePatch(@Nullable JsonValue patch) {
    return new Merge(patch);
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder(@Nullable JsonObject object) {
    return object != null ? createBuilderFactory(null).createObjectBuilder(object) : createObjectBuilder();
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder(@Nullable Map<String, ?> map) {
    @SuppressWarnings("unchecked")
    Map<String, Object> map2 = (Map<String, Object>) map;
    return map != null ? createBuilderFactory(null).createObjectBuilder(map2) : createObjectBuilder();
  }


  @Override
  @Nonnull
  public ObjectBuilder createObjectBuilder() {
    return new BuilderFactory().createObjectBuilder();
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull Reader reader) {
    return new Parser(reader);
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull InputStream in) {
    return createParserFactory(null).createParser(in);
  }


  @Override
  @Nonnull
  public ParserFactory createParserFactory(@Nullable Map<String, ?> config) {
    return new ParserFactory(config);
  }


  @Override
  @Nonnull
  public Patch createPatch(@Nullable JsonArray array) {
    return new Patch(array);
  }


  @Override
  @Nonnull
  public PatchBuilder createPatchBuilder() {
    return createPatchBuilder(null);
  }


  @Override
  @Nonnull
  public PatchBuilder createPatchBuilder(@Nullable JsonArray array) {
    return new PatchBuilder(array);
  }


  @Override
  @Nonnull
  public JsonExtendedPointer createPointer(@Nonnull String jsonPointer) {
    return PointerFactory.create(jsonPointer);
  }


  @Override
  @Nonnull
  public CJReader createReader(@Nonnull Reader reader) {
    return createReaderFactory(null).createReader(reader);
  }


  @Override
  @Nonnull
  public CJReader createReader(@Nonnull InputStream in) {
    return createReaderFactory(null).createReader(in);
  }


  @Override
  @Nonnull
  public ReaderFactory createReaderFactory(@Nullable Map<String, ?> config) {
    return new ReaderFactory(config);
  }


  @Override
  @Nonnull
  public CJString createValue(@Nonnull String value) {
    return CJString.create(value);
  }


  @Override
  @Nonnull
  public CJNumber createValue(int value) {
    return CJNumber.create(value);
  }


  @Override
  @Nonnull
  public CJNumber createValue(long value) {
    return CJNumber.create(value);
  }


  @Override
  @Nonnull
  public CJNumber createValue(double value) {
    return CJNumber.cast(value);
  }


  @Override
  @Nonnull
  public CJNumber createValue(@Nonnull BigDecimal value) {
    return CJNumber.cast(value);
  }


  @Override
  @Nonnull
  public CJNumber createValue(@Nonnull BigInteger value) {
    return CJNumber.cast(value);
  }


  @Override
  @Nonnull
  public CJWriter createWriter(@Nonnull Writer writer) {
    return createWriterFactory(null).createWriter(writer);
  }


  @Override
  @Nonnull
  public CJWriter createWriter(@Nonnull OutputStream out) {
    return createWriterFactory(null).createWriter(out);
  }


  @Override
  @Nonnull
  public WriterFactory createWriterFactory(@Nullable Map<String, ?> config) {
    return new WriterFactory(createGeneratorFactory(config));
  }

}
