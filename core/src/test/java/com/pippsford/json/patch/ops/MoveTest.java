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

/** Tests for {@link Move}. */
public class MoveTest {

  @Test
  public void applyMovesValue() {
    CJObject target = new ObjectBuilder().add("a", 1).add("b", "x").build();
    Object result = new Move("/c", "/a").apply(target);
    assertEquals(new ObjectBuilder().add("b", "x").add("c", 1).build(), result);
  }


  @Test
  public void applyMissingSourceThrows() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Move move = new Move("/c", "/missing");
    assertThrows(JsonException.class, () -> move.apply(target));
  }


  @Test
  public void equalsAndHashCode() {
    Move m1 = new Move("/b", "/a");
    Move m2 = new Move("/b", "/a");
    assertEquals(m1, m2);
    assertEquals(m1.hashCode(), m2.hashCode());
    assertNotEquals(new Move("/b", "/c"), m1);
    assertNotEquals(new Move("/d", "/a"), m1);
    assertFalse(m1.equals(null));
    assertFalse(m1.equals(new Object()));
    assertTrue(m1.equals(m1));
  }


  @Test
  public void gettersAndOperation() {
    Move move = new Move("/b", "/a");
    assertEquals("/a", move.getFrom());
    assertEquals("/b", move.getPath());
    assertEquals("/a", move.getFromPointer().getPath());
    assertEquals(Operation.MOVE, move.getOperation());
  }


  @Test
  public void jsonRoundTrip() {
    Move move = new Move("/b", "/a");
    CJObject json = move.toJsonObject();
    assertEquals("move", json.getString("op"));
    assertEquals("/b", json.getString("path"));
    assertEquals("/a", json.getString("from"));

    Move copy = new Move(json);
    assertEquals(move, copy);
    assertEquals(move.hashCode(), copy.hashCode());
  }

}
