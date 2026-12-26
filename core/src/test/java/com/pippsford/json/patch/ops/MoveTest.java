package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.InvalidPatchException;
import jakarta.json.JsonException;
import jakarta.json.JsonPatch.Operation;
import org.junit.jupiter.api.Test;

/** Tests for {@link Move}. */
public class MoveTest {

  @Test
  public void applyMissingSourceThrows() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Move move = new Move("/c", "/missing");
    assertThrows(JsonException.class, () -> move.apply(target));
  }


  @Test
  public void applyMovesValue() {
    CJObject target = new ObjectBuilder().add("a", 1).add("b", "x").build();
    Object result = new Move("/c", "/a").apply(target);
    assertEquals(new ObjectBuilder().add("b", "x").add("c", 1).build(), result);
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


  @Test
  public void moveIntoOwnChildIsRejectedAtCreation() {
    // RFC 6902 4.4: The "from" location MUST NOT be a proper prefix of the "path" location.
    assertThrows(InvalidPatchException.class, () -> new Move("/a/b", "/a"));
    assertThrows(InvalidPatchException.class, () -> new Move("/a/b/c", "/a"));
    assertThrows(InvalidPatchException.class, () -> new Move("/a/0", "/a"));
    assertThrows(InvalidPatchException.class, () -> new Move("/a/0/b", "/a/0"));
    // The root is a proper prefix of every other location
    assertThrows(InvalidPatchException.class, () -> new Move("/a", ""));
  }


  @Test
  public void moveIntoOwnChildIsRejectedAtCreationFromJson() {
    CJObject json = new ObjectBuilder().add("op", "move").add("path", "/a/b").add("from", "/a").build();
    assertThrows(InvalidPatchException.class, () -> new Move(json));
  }


  @Test
  public void moveNotIntoOwnChildIsAccepted() {
    // Same location is not a proper prefix
    assertDoesNotThrow(() -> new Move("/a", "/a"));
    // Moving to a parent is allowed
    assertDoesNotThrow(() -> new Move("/a", "/a/b"));
    // Siblings
    assertDoesNotThrow(() -> new Move("/b", "/a"));
    // String prefix, but not a path-segment prefix
    assertDoesNotThrow(() -> new Move("/ab", "/a"));
    assertDoesNotThrow(() -> new Move("/a~1b", "/a"));
    assertDoesNotThrow(() -> new Move("/a~0", "/a"));
    assertDoesNotThrow(() -> new Move("/10", "/1"));
  }

}
