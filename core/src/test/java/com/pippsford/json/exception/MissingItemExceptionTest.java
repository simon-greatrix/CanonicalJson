package com.pippsford.json.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import jakarta.json.JsonValue.ValueType;
import java.util.EnumSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MissingItemExceptionTest {

  CJObject object;


  @BeforeEach
  public void setUp() {
    object = new CJObject();
    object.put("array", new CJArray());
    object.put("boolean", true);
    object.put("null");
    object.put("string", "text");
    object.put("number", 123);
    object.put("object", new CJObject());
  }


  @Test
  public void testObject() {
    MissingItemException e = assertThrows(MissingItemException.class, () -> object.getString("missing"));

    assertEquals("missing", e.getKey());
    assertEquals(EnumSet.of(ValueType.STRING), e.getExpected());
  }

}
