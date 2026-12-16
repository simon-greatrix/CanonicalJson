package com.pippsford.json.parser;

import static java.nio.charset.StandardCharsets.UTF_8;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.stream.JsonParserFactory;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Factory for generating parsers.
 *
 * @author Simon Greatrix on 13/01/2020.
 */
public class ParserFactory implements JsonParserFactory {

  /** Should the parser expect a single root value in a stream, or multiple ones?. By default, the parser expects a single root. */
  public static final String REQUIRE_SINGLE_ROOT = "com.pippsford.json.parser.requireSingleRoot";

  private boolean singleRoot = true;


  /**
   * New instance.
   *
   * @param config Configuration - may be null or specify if a single root is required (which defaults to true).
   */
  public ParserFactory(@Nullable Map<String, ?> config) {
    if (config != null && config.containsKey(REQUIRE_SINGLE_ROOT)) {
      singleRoot = Boolean.parseBoolean(String.valueOf(config.get(REQUIRE_SINGLE_ROOT)));
    }
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull Reader reader) {
    Parser parser = new Parser(reader);
    parser.setRequireSingleRoot(singleRoot);
    return parser;
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull InputStream in) {
    return createParser(in, UTF_8);
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull InputStream in, @Nullable Charset charset) {
    return createParser(new InputStreamReader(in, Objects.requireNonNullElse(charset, UTF_8)));
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull JsonObject obj) {
    return new StructureParser(obj);
  }


  @Override
  @Nonnull
  public CJParser createParser(@Nonnull JsonArray array) {
    return new StructureParser(array);
  }


  @Override
  @Nonnull
  public Map<String, ?> getConfigInUse() {
    TreeMap<String, Object> map = new TreeMap<>();
    map.put(REQUIRE_SINGLE_ROOT, singleRoot);
    return Collections.unmodifiableSortedMap(map);
  }

}
