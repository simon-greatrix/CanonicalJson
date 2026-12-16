package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.primitive.CJString;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonValue;
import org.junit.jupiter.api.Test;

/** Tests for {@link Add}. */
public class AddTest {

  @Test
  public void applyCreatesNewMember() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Object result = new Add("/b", CJString.create("x")).apply(target);
    assertEquals(new ObjectBuilder().add("a", 1).add("b", "x").build(), result);
  }


  @Test
  public void applyReplacesExistingMember() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Object result = new Add("/a", JsonValue.TRUE).apply(target);
    assertEquals(new ObjectBuilder().add("a", true).build(), result);
  }


  @Test
  public void equalsAndHashCode() {
    Add a1 = new Add("/b", CJString.create("x"));
    Add a2 = new Add("/b", CJString.create("x"));
    assertEquals(a1, a2);
    assertEquals(a1.hashCode(), a2.hashCode());
    assertNotEquals(new Add("/b", CJString.create("y")), a1);
    assertNotEquals(new Add("/c", CJString.create("x")), a1);
    assertNotEquals(new Copy("/b", "/a"), a1);
    assertFalse(a1.equals(null));
    assertTrue(a1.equals(a1));
  }


  @Test
  public void gettersAndOperation() {
    Add add = new Add("/b", JsonValue.TRUE);
    assertEquals("/b", add.getPath());
    assertEquals(JsonValue.TRUE, add.getValue());
    assertEquals(Operation.ADD, add.getOperation());
  }


  @Test
  public void jsonRoundTrip() {
    Add add = new Add("/b", CJString.create("x"));
    CJObject json = add.toJsonObject();
    assertEquals("add", json.getString("op"));
    assertEquals("/b", json.getString("path"));
    assertEquals("x", json.getString("value"));

    Add other = new Add(json);
    assertEquals(add, other);
    assertEquals(add.hashCode(), other.hashCode());
  }

}
