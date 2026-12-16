package com.pippsford.json.patch.ops;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.IncorrectDigestException;
import com.pippsford.json.pointer.PointerFactory;
import com.pippsford.json.primitive.CJString;
import jakarta.json.JsonPatch.Operation;
import java.util.Base64;
import org.junit.jupiter.api.Test;

/** Tests for {@link TestDigest}. */
public class TestDigestTest {

  private static final String ALGORITHM = "SHA-256";


  private static CJObject target() {
    return new ObjectBuilder().add("a", "hello").add("b", "other").build();
  }


  private static TestDigest digestOf(String path, String text) {
    return (TestDigest) com.pippsford.json.patch.ops.Test.testDigest(path, ALGORITHM, CJString.create(text));
  }


  @Test
  public void applyMatchingDigest() {
    CJObject target = target();
    assertSame(target, digestOf("/a", "hello").apply(target));
  }


  @Test
  public void applyMismatchThrows() {
    CJObject target = target();
    TestDigest test = digestOf("/a", "wrong");
    assertThrows(IncorrectDigestException.class, () -> test.apply(target));
  }


  @Test
  public void byteAndStringConstructorsAgree() {
    byte[] bytes = com.pippsford.json.patch.ops.Test.digest(ALGORITHM, CJString.create("hello"));
    String encoded = Base64.getUrlEncoder().encodeToString(bytes);
    TestDigest fromBytes = new TestDigest("/a", ALGORITHM, bytes);
    TestDigest fromString = new TestDigest("/a", ALGORITHM, encoded);
    assertEquals(fromBytes, fromString);
    assertEquals(fromBytes.hashCode(), fromString.hashCode());
    assertEquals(fromBytes, new TestDigest(fromBytes.getPathPointer(), ALGORITHM, bytes));
  }


  @Test
  public void equalsDistinguishesDigestAndPath() {
    TestDigest t1 = digestOf("/a", "hello");
    assertEquals(t1, digestOf("/a", "hello"));
    assertNotEquals(digestOf("/a", "other"), t1);
    assertNotEquals(digestOf("/b", "hello"), t1);
  }


  @Test
  public void jsonRoundTrip() {
    TestDigest test = digestOf("/a", "hello");
    assertEquals(com.pippsford.json.patch.ops.Test.Type.DIGEST, test.getType());
    assertEquals(Operation.TEST, test.getOperation());

    CJObject json = test.toJsonObject();
    assertEquals("test", json.getString("op"));
    assertEquals("/a", json.getString("path"));
    assertEquals(ALGORITHM, json.getObject("digest").getString("algorithm"));
    assertEquals(test.getDigest(), json.getObject("digest"));
    assertEquals(test, com.pippsford.json.patch.ops.Test.create(json));
  }


  private static void assertDefaultDigest(com.pippsford.json.patch.ops.Test test) {
    assertEquals(
        com.pippsford.json.patch.ops.Test.DEFAULT_DIGEST,
        test.getDigest().asJsonObject().getString("algorithm")
    );
    // and the test must actually pass against a matching value
    CJObject target = target();
    assertSame(target, test.apply(target));
  }


  @Test
  public void factoryWithNullAlgorithmUsesDefault() {
    assertDefaultDigest(com.pippsford.json.patch.ops.Test.testDigest("/a", null, CJString.create("hello")));
  }


  @Test
  public void factoryWithEmptyAlgorithmUsesDefault() {
    assertDefaultDigest(com.pippsford.json.patch.ops.Test.testDigest("/a", "", CJString.create("hello")));
  }


  @Test
  public void pointerFactoryWithNullAlgorithmUsesDefault() {
    assertDefaultDigest(com.pippsford.json.patch.ops.Test.testDigest(PointerFactory.create("/a"), null, CJString.create("hello")));
  }


  @Test
  public void pointerFactoryWithEmptyAlgorithmUsesDefault() {
    assertDefaultDigest(com.pippsford.json.patch.ops.Test.testDigest(PointerFactory.create("/a"), "", CJString.create("hello")));
  }


  @Test
  public void defaultAndExplicitDefaultAreEqual() {
    com.pippsford.json.patch.ops.Test implicit = com.pippsford.json.patch.ops.Test.testDigest("/a", null, CJString.create("hello"));
    com.pippsford.json.patch.ops.Test explicit = com.pippsford.json.patch.ops.Test.testDigest(
        "/a", com.pippsford.json.patch.ops.Test.DEFAULT_DIGEST, CJString.create("hello")
    );
    assertEquals(explicit, implicit);
  }


  @Test
  public void digestWithNullOrEmptyAlgorithmUsesDefault() {
    byte[] expected = com.pippsford.json.patch.ops.Test.digest(com.pippsford.json.patch.ops.Test.DEFAULT_DIGEST, CJString.create("hello"));
    assertArrayEquals(expected, com.pippsford.json.patch.ops.Test.digest(null, CJString.create("hello")));
    assertArrayEquals(expected, com.pippsford.json.patch.ops.Test.digest("", CJString.create("hello")));
  }


  @Test
  public void nullArgumentsRejected() {
    assertThrows(NullPointerException.class, () -> new TestDigest("/a", null, new byte[1]));
    assertThrows(NullPointerException.class, () -> new TestDigest("/a", ALGORITHM, (byte[]) null));
    assertThrows(NullPointerException.class, () -> new TestDigest("/a", ALGORITHM, (String) null));
  }

}
