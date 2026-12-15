package com.pippsford.json.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registering the module must not change how Jackson reads data into types that are not part of this library. The module only supplies deserializers for the
 * jakarta.json types and this library's own classes, so asking for Object or Number must give Jackson's natural result.
 */
public class NaturalDeserializationTest {

  private final JsonMapper mapper = JsonMapper.builder().addModule(new CanonicalJsonModule()).build();


  @Test
  public void naturalStructures() {
    assertSame(ArrayList.class, mapper.readValue("[1,2]", Object.class).getClass());
    assertSame(LinkedHashMap.class, mapper.readValue("{\"a\":1}", Object.class).getClass());

    Object nested = mapper.readValue("{\"a\":[1,{\"b\":null}]}", Map.class);
    Map<?, ?> map = assertInstanceOf(Map.class, nested);
    List<?> list = assertInstanceOf(List.class, map.get("a"));
    assertSame(Integer.class, list.get(0).getClass());
    assertInstanceOf(Map.class, list.get(1));
    assertNull(((Map<?, ?>) list.get(1)).get("b"));

    assertEquals(2, mapper.readValue("[1,2]", int[].class).length);
  }


  @Test
  public void naturalTypes() {
    assertSame(Integer.class, mapper.readValue("123", Object.class).getClass());
    assertSame(Integer.class, mapper.readValue("123", Number.class).getClass());
    assertSame(Long.class, mapper.readValue("12345678901", Object.class).getClass());
    assertEquals(new BigInteger("123456789012345678901234567890"), mapper.readValue("123456789012345678901234567890", Object.class));
    assertSame(Double.class, mapper.readValue("1.5", Object.class).getClass());
    assertSame(Boolean.class, mapper.readValue("true", Object.class).getClass());
    assertSame(String.class, mapper.readValue("\"s\"", Object.class).getClass());
    assertNull(mapper.readValue("null", Object.class));
  }

}
