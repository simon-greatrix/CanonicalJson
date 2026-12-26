package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.builder.ObjectBuilder;
import jakarta.json.JsonException;
import jakarta.json.JsonPatch.Operation;
import org.junit.jupiter.api.Test;

/** Tests for {@link Copy}. */
public class CopyTest {

  @Test
  public void applyCopiesValue() {
    CJObject target = new ObjectBuilder().add("a", 1).add("b", "x").build();
    Object result = new Copy("/c", "/a").apply(target);
    assertEquals(new ObjectBuilder().add("a", 1).add("b", "x").add("c", 1).build(), result);
  }


  @Test
  public void applyMissingSourceThrows() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Copy copy = new Copy("/c", "/missing");
    assertThrows(JsonException.class, () -> copy.apply(target));
  }


  @Test
  public void copyOfArrayIntoDescendantIsNotRecursive() {
    CJObject target = new ObjectBuilder().add("a", new ArrayBuilder().add(1).add(2)).build();
    CJObject result = new Copy("/a/-", "/a").apply(target);

    CJArray a = result.getJsonArray("a");
    assertEquals(3, a.size());
    CJArray inner = a.getJsonArray(2);
    assertNotSame(a, inner);
    // The copy is a snapshot of "a" before the copy was made, so it does not contain itself
    assertEquals(2, inner.size());
    assertEquals(new ArrayBuilder().add(1).add(2).add(new ArrayBuilder().add(1).add(2)).build(), a);
  }


  @Test
  public void copyOfArrayIntoNestedDescendantIsNotRecursive() {
    CJObject target = new ObjectBuilder()
        .add("a", new ArrayBuilder().add(new ObjectBuilder().add("x", 1)))
        .build();
    CJObject result = new Copy("/a/0/y", "/a").apply(target);

    CJArray a = result.getJsonArray("a");
    CJArray inner = a.getJsonObject(0).getJsonArray("y");
    assertNotSame(a, inner);
    assertEquals(1, inner.size());
    CJObject innerElement = inner.getJsonObject(0);
    assertEquals(1, innerElement.size());
    assertEquals(1, innerElement.getInt("x"));
  }


  @Test
  public void copyOfArrayIsByValue() {
    CJObject target = new ObjectBuilder()
        .add("a", new ArrayBuilder().add(1).add(new ArrayBuilder().add(2)).add(new ObjectBuilder().add("y", 3)))
        .build();
    CJObject result = new Copy("/b", "/a").apply(target);

    CJArray original = result.getJsonArray("a");
    CJArray copy = result.getJsonArray("b");
    assertNotSame(original, copy);
    assertNotSame(original.getJsonArray(1), copy.getJsonArray(1));
    assertNotSame(original.getJsonObject(2), copy.getJsonObject(2));

    // Changing the original leaves the copy unchanged
    original.add(4);
    original.getJsonArray(1).add(5);
    original.getJsonObject(2).put("z", 6);
    CJArray expectedCopy = new ArrayBuilder().add(1).add(new ArrayBuilder().add(2)).add(new ObjectBuilder().add("y", 3)).build();
    assertEquals(expectedCopy, copy);

    // Changing the copy leaves the original unchanged
    copy.remove(0);
    copy.getJsonArray(0).add(7);
    copy.getJsonObject(1).remove("y");
    CJArray expectedOriginal = new ArrayBuilder()
        .add(1)
        .add(new ArrayBuilder().add(2).add(5))
        .add(new ObjectBuilder().add("y", 3).add("z", 6))
        .add(4)
        .build();
    assertEquals(expectedOriginal, original);
  }


  @Test
  public void copyOfObjectIntoDescendantIsNotRecursive() {
    CJObject target = new ObjectBuilder().add("a", new ObjectBuilder().add("x", 1)).build();
    CJObject result = new Copy("/a/b", "/a").apply(target);

    CJObject a = result.getJsonObject("a");
    CJObject b = a.getJsonObject("b");
    assertNotSame(a, b);
    // The copy is a snapshot of "a" before the copy was made, so it does not contain itself
    assertEquals(1, b.size());
    assertEquals(1, b.getInt("x"));
    assertFalse(b.containsKey("b"));
    assertEquals(new ObjectBuilder().add("x", 1).add("b", new ObjectBuilder().add("x", 1)).build(), a);
  }


  @Test
  public void copyOfObjectIsByValue() {
    CJObject target = new ObjectBuilder()
        .add("a", new ObjectBuilder().add("x", 1).add("inner", new ObjectBuilder().add("y", 2)))
        .build();
    CJObject result = new Copy("/b", "/a").apply(target);

    CJObject original = result.getJsonObject("a");
    CJObject copy = result.getJsonObject("b");
    assertNotSame(original, copy);
    assertNotSame(original.getJsonObject("inner"), copy.getJsonObject("inner"));

    // Changing the original leaves the copy unchanged
    original.put("x", 10);
    original.getJsonObject("inner").put("y", 20);
    original.put("new", "value");
    assertEquals(new ObjectBuilder().add("x", 1).add("inner", new ObjectBuilder().add("y", 2)).build(), copy);

    // Changing the copy leaves the original unchanged
    copy.put("x", 100);
    copy.getJsonObject("inner").put("z", 3);
    copy.remove("inner");
    assertEquals(
        new ObjectBuilder().add("x", 10).add("inner", new ObjectBuilder().add("y", 20)).add("new", "value").build(),
        original
    );
  }


  @Test
  public void equalsAndHashCode() {
    Copy c1 = new Copy("/b", "/a");
    Copy c2 = new Copy("/b", "/a");
    assertEquals(c1, c2);
    assertEquals(c1.hashCode(), c2.hashCode());
    assertNotEquals(new Copy("/b", "/c"), c1);
    assertNotEquals(new Copy("/d", "/a"), c1);
    assertNotEquals(new Move("/b", "/a"), c1);
    assertFalse(c1.equals(null));
    assertTrue(c1.equals(c1));
  }


  @Test
  public void gettersAndOperation() {
    Copy copy = new Copy("/b", "/a");
    assertEquals("/a", copy.getFrom());
    assertEquals("/b", copy.getPath());
    assertEquals("/a", copy.getFromPointer().getPath());
    assertEquals(Operation.COPY, copy.getOperation());
  }


  @Test
  public void jsonRoundTrip() {
    Copy copy = new Copy("/b", "/a");
    CJObject json = copy.toJsonObject();
    assertEquals("copy", json.getString("op"));
    assertEquals("/b", json.getString("path"));
    assertEquals("/a", json.getString("from"));

    Copy other = new Copy(json);
    assertEquals(copy, other);
    assertEquals(copy.hashCode(), other.hashCode());
  }

}
