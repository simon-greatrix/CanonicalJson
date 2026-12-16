package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import jakarta.json.JsonException;
import jakarta.json.JsonPatch.Operation;
import org.junit.jupiter.api.Test;

/** Tests for {@link TestResult}. */
public class TestResultTest {

  private static CJObject target() {
    return new ObjectBuilder().add("a", 1).build();
  }


  @Test
  public void applyCreateMatches() {
    CJObject target = target();
    assertSame(target, new TestResult("/b", ResultOfAdd.CREATE).apply(target));
  }


  @Test
  public void applyFailMatches() {
    CJObject target = target();
    assertSame(target, new TestResult("/a/b/c", ResultOfAdd.FAIL).apply(target));
  }


  @Test
  public void applyMismatchThrows() {
    CJObject target = target();
    TestResult test = new TestResult("/a", ResultOfAdd.CREATE);
    JsonException e = assertThrows(JsonException.class, () -> test.apply(target));
    assertEquals("Add will UPDATE, required to CREATE at /a", e.getMessage());
  }


  @Test
  public void applyUpdateMatches() {
    CJObject target = target();
    assertSame(target, new TestResult("/a", ResultOfAdd.UPDATE).apply(target));
  }


  @Test
  public void equalsAndHashCode() {
    TestResult t1 = new TestResult("/a", ResultOfAdd.UPDATE);
    TestResult t2 = new TestResult("/a", ResultOfAdd.UPDATE);
    assertEquals(t1, t2);
    assertEquals(t1.hashCode(), t2.hashCode());
    assertNotEquals(new TestResult("/a", ResultOfAdd.CREATE), t1);
    assertNotEquals(new TestResult("/b", ResultOfAdd.UPDATE), t1);
  }


  @Test
  public void factoryAndJsonRoundTrip() {
    TestResult test = new TestResult("/a/b", ResultOfAdd.FAIL);
    CJObject json = test.toJsonObject();
    assertEquals("test", json.getString("op"));
    assertEquals("/a/b", json.getString("path"));
    assertEquals("FAIL", json.getString("resultOfAdd"));

    assertEquals(test, com.pippsford.json.patch.ops.Test.create(json));
    assertEquals(test, com.pippsford.json.patch.ops.Test.testResult("/a/b", ResultOfAdd.FAIL));
  }


  @Test
  public void gettersAndType() {
    TestResult test = new TestResult("/a", ResultOfAdd.CREATE);
    assertEquals(ResultOfAdd.CREATE, test.getResultOfAdd());
    assertEquals(ResultOfAdd.CREATE, test.getCriteria());
    assertEquals(TestResult.Type.RESULT, test.getType());
    assertEquals(Operation.TEST, test.getOperation());
    assertEquals("/a", test.getPath());
    assertNull(test.getValue());
    assertNull(test.getDigest());
  }


  @Test
  public void nullResultRejected() {
    NullPointerException e = assertThrows(NullPointerException.class, () -> new TestResult("/a", (ResultOfAdd) null));
    assertEquals("Result-of-add must not be null", e.getMessage());
  }

  @Test
  public void createWithPointer() {
    TestResult test1 = (TestResult) com.pippsford.json.patch.ops.Test.testResult("/a/b/c", ResultOfAdd.FAIL);
    TestResult test2 = (TestResult) com.pippsford.json.patch.ops.Test.create(test1.toJsonObject());
    TestResult test3 = (TestResult) com.pippsford.json.patch.ops.Test.testResult(test1.getPathPointer(),test1.getResultOfAdd());

    assertEquals(test1, test3);
    assertEquals(test1, test2);
    assertEquals(test1.hashCode(), test3.hashCode());
    assertEquals(test1.hashCode(), test2.hashCode());

  }
}
