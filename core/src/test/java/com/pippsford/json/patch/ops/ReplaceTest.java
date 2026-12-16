package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.primitive.CJString;
import jakarta.json.JsonException;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonValue;
import org.junit.jupiter.api.Test;

/** Tests for {@link Replace}. */
public class ReplaceTest {

  @Test
  public void applyReplacesMember() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    assertEquals(new ObjectBuilder().add("a", "x").build(), new Replace("/a", CJString.create("x")).apply(target));
  }


  @Test
  public void applyMissingMemberThrows() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Replace replace = new Replace("/missing", JsonValue.TRUE);
    assertThrows(JsonException.class, () -> replace.apply(target));
  }


  @Test
  public void equalsAndHashCode() {
    Replace r1 = new Replace("/a", CJString.create("x"));
    Replace r2 = new Replace("/a", CJString.create("x"));
    assertEquals(r1, r2);
    assertEquals(r1.hashCode(), r2.hashCode());
    assertNotEquals(new Replace("/a", CJString.create("y")), r1);
    assertNotEquals(new Replace("/b", CJString.create("x")), r1);
    assertNotEquals(new Add("/a", CJString.create("x")), r1);
    assertFalse(r1.equals(null));
    assertTrue(r1.equals(r1));
  }


  @Test
  public void gettersAndOperation() {
    Replace replace = new Replace("/a", JsonValue.TRUE);
    assertEquals("/a", replace.getPath());
    assertEquals(JsonValue.TRUE, replace.getValue());
    assertEquals(Operation.REPLACE, replace.getOperation());
  }


  @Test
  public void jsonRoundTrip() {
    Replace replace = new Replace("/a", CJString.create("x"));
    CJObject json = replace.toJsonObject();
    assertEquals("replace", json.getString("op"));
    assertEquals("/a", json.getString("path"));
    assertEquals("x", json.getString("value"));

    Replace other = new Replace(json);
    assertEquals(replace, other);
    assertEquals(replace.hashCode(), other.hashCode());
  }

}
