package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pippsford.json.CJObject;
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
