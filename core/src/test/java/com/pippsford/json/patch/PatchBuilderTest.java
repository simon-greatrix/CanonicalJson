package com.pippsford.json.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.json.JsonArray;
import jakarta.json.JsonPatch;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.primitive.CJString;

/**
 * @author Simon Greatrix on 11/02/2020.
 */
public class PatchBuilderTest {

  @Test
  public void test() {
    PatchBuilder builder = new PatchBuilder();
    builder.add("/a/b/c/1", JsonValue.NULL);
    builder.add("/a/b/c/2", "x");
    builder.add("/a/b/c/3", 1);
    builder.add("/a/b/c/4", true);
    builder.addOperation(0, new Add("/a/b/ops", JsonValue.EMPTY_JSON_ARRAY));
    builder.copy("/a/b/ex1", "/a/b/ex2");
    builder.digest("/a/b/c", "SHA-256", CJString.create("Hello, World!"));
    builder.move("/a/x", "/a/y");
    builder.remove("/c/d");
    builder.remove("/c/d");
    builder.removeOperation(builder.size() - 1);
    builder.replace("/x/1", "/y");
    builder.replace("/x/2", 5);
    builder.replace("/x/3", false);
    builder.replace("/x/4", JsonValue.EMPTY_JSON_OBJECT);
    builder.test("/a/b/d1", 10);
    builder.test("/a/b/d2", true);
    builder.test("/a/b/d3", "z");
    builder.test("/a/b/d4", JsonValue.EMPTY_JSON_OBJECT);

    assertEquals("[{\"op\":\"add\",\"path\":\"/a/b/ops\",\"value\":[]},"
        + "{\"op\":\"add\",\"path\":\"/a/b/c/1\",\"value\":null},"
        + "{\"op\":\"add\",\"path\":\"/a/b/c/2\",\"value\":\"x\"},"
        + "{\"op\":\"add\",\"path\":\"/a/b/c/3\",\"value\":1},"
        + "{\"op\":\"add\",\"path\":\"/a/b/c/4\",\"value\":true},"
        + "{\"from\":\"/a/b/ex2\",\"op\":\"copy\",\"path\":\"/a/b/ex1\"},"
        + "{\"digest\":{\"algorithm\":\"SHA-256\",\"value\":\"zILrvPi2Clgh0cUccs15OA7OpH3jQ8yzsViTiis792Q=\"},\"op\":\"test\",\"path\":\"/a/b/c\"},"
        + "{\"from\":\"/a/y\",\"op\":\"move\",\"path\":\"/a/x\"},"
        + "{\"op\":\"remove\",\"path\":\"/c/d\"},"
        + "{\"op\":\"replace\",\"path\":\"/x/1\",\"value\":\"/y\"},"
        + "{\"op\":\"replace\",\"path\":\"/x/2\",\"value\":5},"
        + "{\"op\":\"replace\",\"path\":\"/x/3\",\"value\":false},"
        + "{\"op\":\"replace\",\"path\":\"/x/4\",\"value\":{}},"
        + "{\"op\":\"test\",\"path\":\"/a/b/d1\",\"value\":10},"
        + "{\"op\":\"test\",\"path\":\"/a/b/d2\",\"value\":true},"
        + "{\"op\":\"test\",\"path\":\"/a/b/d3\",\"value\":\"z\"},"
        + "{\"op\":\"test\",\"path\":\"/a/b/d4\",\"value\":{}}]", builder.build().toString());
  }


  /** A JsonPatch implementation which is not a {@link Patch}. */
  private static JsonPatch foreign(Patch patch) {
    JsonArray array = patch.toJsonArray();
    return new JsonPatch() {
      @Override
      public <T extends JsonStructure> T apply(T target) {
        throw new UnsupportedOperationException();
      }


      @Override
      public JsonArray toJsonArray() {
        return array;
      }
    };
  }


  private static Patch samplePatch() {
    return new Patch(List.of(
        new Add("/a", JsonValue.TRUE),
        new Move("/c/d", "/b"),
        new Copy("/e", "/c"),
        new Remove("/f/0")
    ));
  }


  private static Patch rebasedSamplePatch() {
    return new Patch(List.of(
        new Add("/x/a", JsonValue.TRUE),
        new Move("/x/c/d", "/x/b"),
        new Copy("/x/e", "/x/c"),
        new Remove("/x/f/0")
    ));
  }


  @Test
  public void includeAppendsOperationsInOrder() {
    PatchBuilder builder = new PatchBuilder();
    builder.remove("/before");
    builder.include(samplePatch());
    builder.remove("/after");

    List<PatchOperation> expected = new ArrayList<>();
    expected.add(new Remove("/before"));
    expected.addAll(samplePatch().getOperations());
    expected.add(new Remove("/after"));
    assertEquals(new Patch(expected), builder.build());
  }


  @Test
  public void includeSharesImmutableOperations() {
    Patch patch = samplePatch();
    PatchBuilder builder = new PatchBuilder().include(patch);
    for (int i = 0; i < patch.getOperations().size(); i++) {
      assertSame(patch.getOperations().get(i), builder.getOperation(i));
    }
  }


  @Test
  public void includeWithEmptyPathIsSameAsNoPath() {
    assertEquals(new PatchBuilder().include(samplePatch()).build(), new PatchBuilder().include("", samplePatch()).build());
  }


  @Test
  public void includeWithPathRebasesAllPaths() {
    PatchBuilder builder = new PatchBuilder().include("/x", samplePatch());
    assertEquals(rebasedSamplePatch(), builder.build());
  }


  @Test
  public void includeWithPathRebasesRootOperation() {
    Patch patch = new Patch(List.of(new Add("", JsonValue.EMPTY_JSON_OBJECT), new Remove("/")));
    PatchBuilder builder = new PatchBuilder().include("/x/y", patch);
    assertEquals(new Patch(List.of(new Add("/x/y", JsonValue.EMPTY_JSON_OBJECT), new Remove("/x/y/"))), builder.build());
  }


  @Test
  public void includeWithPathRebasesEscapedKeys() {
    Patch patch = new Patch(List.of(new Remove("/m~0n/p~1q")));
    PatchBuilder builder = new PatchBuilder().include("/a~1b/-", patch);
    assertEquals(new Patch(List.of(new Remove("/a~1b/-/m~0n/p~1q"))), builder.build());
  }


  @Test
  public void includeForeignPatch() {
    assertEquals(samplePatch(), new PatchBuilder().include(foreign(samplePatch())).build());
    assertEquals(rebasedSamplePatch(), new PatchBuilder().include("/x", foreign(samplePatch())).build());
  }


  @Test
  public void includeEmptyPatch() {
    PatchBuilder builder = new PatchBuilder().remove("/a");
    builder.include(new Patch((List<PatchOperation>) null));
    builder.include("/x", new Patch((List<PatchOperation>) null));
    assertEquals(new Patch(List.of(new Remove("/a"))), builder.build());
  }


  @Test
  public void includeWithInvalidPathIsRejected() {
    PatchBuilder builder = new PatchBuilder();
    assertThrows(IllegalArgumentException.class, () -> builder.include("x", samplePatch()));
    assertEquals(0, builder.size());
  }


  @Test
  public void includeIsIndependentOfSourcePatch() {
    Patch patch = samplePatch();
    PatchBuilder builder = new PatchBuilder().include(patch);

    // Changing the builder does not change the source patch
    builder.removeOperation(0);
    builder.remove("/z");
    assertEquals(samplePatch(), patch);

    // Changing the source patch does not change the builder
    patch.getOperations().clear();
    assertEquals(4, builder.size());

    // Including with a path does not change the source patch
    Patch other = samplePatch();
    new PatchBuilder().include("/x", other);
    assertEquals(samplePatch(), other);
  }


  @Test
  public void includeBuilderOutputIntoItself() {
    PatchBuilder builder = new PatchBuilder().include(samplePatch());
    builder.include("/x", builder.build());

    List<PatchOperation> expected = new ArrayList<>(samplePatch().getOperations());
    expected.addAll(rebasedSamplePatch().getOperations());
    assertEquals(new Patch(expected), builder.build());
  }


  @Test
  public void includedPatchAppliesToSubtree() {
    CJObject subtree = new ObjectBuilder()
        .add("b", 1)
        .add("c", new ObjectBuilder().add("k", "v"))
        .add("f", new ArrayBuilder().add(1).add(2))
        .build();
    CJObject document = new ObjectBuilder().add("x", subtree).add("y", 2).build();

    Patch patch = samplePatch();
    CJObject expected = document.copy();
    expected.put("x", patch.apply(subtree));

    Patch included = new PatchBuilder().test("/y", 2).include("/x", patch).build();
    assertEquals(expected, included.apply(document));
  }

}
