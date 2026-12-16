package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.IncorrectValueException;
import com.pippsford.json.primitive.CJString;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonValue;
import org.junit.jupiter.api.Test;

/** Tests for {@link TestValue}. */
public class TestValueTest {

  private static CJObject target() {
    return new ObjectBuilder().add("a", "hello").add("b", true).build();
  }


  @Test
  public void applyMatchingValue() {
    CJObject target = target();
    assertSame(target, new TestValue("/a", CJString.create("hello")).apply(target));
    assertSame(target, new TestValue("/b", JsonValue.TRUE).apply(target));
  }


  @Test
  public void applyMismatchThrows() {
    CJObject target = target();
    TestValue test = new TestValue("/a", CJString.create("wrong"));
    assertThrows(IncorrectValueException.class, () -> test.apply(target));
  }


  @Test
  public void equalsAndHashCode() {
    TestValue t1 = new TestValue("/a", CJString.create("x"));
    TestValue t2 = new TestValue("/a", CJString.create("x"));
    assertEquals(t1, t2);
    assertEquals(t1.hashCode(), t2.hashCode());
    assertEquals(t1, new TestValue(t1.getPathPointer(), CJString.create("x")));
    assertNotEquals(new TestValue("/a", CJString.create("y")), t1);
    assertNotEquals(new TestValue("/b", CJString.create("x")), t1);
    assertNotEquals(new TestResult("/a", com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd.CREATE), t1);
  }


  @Test
  public void gettersAndType() {
    TestValue test = new TestValue("/a", JsonValue.TRUE);
    assertEquals(JsonValue.TRUE, test.getValue());
    assertEquals(JsonValue.TRUE, test.getCriteria());
    assertEquals(com.pippsford.json.patch.ops.Test.Type.VALUE, test.getType());
    assertEquals(Operation.TEST, test.getOperation());
    assertEquals("/a", test.getPath());
  }


  @Test
  public void jsonRoundTrip() {
    TestValue test = new TestValue("/a", CJString.create("x"));
    CJObject json = test.toJsonObject();
    assertEquals("test", json.getString("op"));
    assertEquals("/a", json.getString("path"));
    assertEquals("x", json.getString("value"));
    assertEquals(test, com.pippsford.json.patch.ops.Test.create(json));
    assertEquals(test, com.pippsford.json.patch.ops.Test.testValue("/a", CJString.create("x")));
  }


  @Test
  public void nullValueRejected() {
    assertThrows(NullPointerException.class, () -> new TestValue("/a", (JsonValue) null));
  }

}
