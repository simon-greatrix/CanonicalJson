package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import jakarta.json.JsonException;
import jakarta.json.JsonPatch.Operation;
import org.junit.jupiter.api.Test;

/** Tests for {@link Remove}. */
public class RemoveTest {

  @Test
  public void applyRemovesMember() {
    CJObject target = new ObjectBuilder().add("a", 1).add("b", "x").build();
    assertEquals(new ObjectBuilder().add("b", "x").build(), new Remove("/a").apply(target));
  }


  @Test
  public void applyMissingMemberThrows() {
    CJObject target = new ObjectBuilder().add("a", 1).build();
    Remove remove = new Remove("/missing");
    assertThrows(JsonException.class, () -> remove.apply(target));
  }


  @Test
  public void equalsAndHashCode() {
    Remove r1 = new Remove("/a");
    Remove r2 = new Remove("/a");
    assertEquals(r1, r2);
    assertEquals(r1.hashCode(), r2.hashCode());
    assertNotEquals(new Remove("/b"), r1);
  }


  @Test
  public void jsonRoundTrip() {
    Remove remove = new Remove("/a");
    assertEquals(Operation.REMOVE, remove.getOperation());
    assertEquals("/a", remove.getPath());

    CJObject json = remove.toJsonObject();
    assertEquals("remove", json.getString("op"));
    assertEquals("/a", json.getString("path"));
    assertEquals(remove, new Remove(json));
  }

}
