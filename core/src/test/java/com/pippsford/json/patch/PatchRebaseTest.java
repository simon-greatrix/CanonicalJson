package com.pippsford.json.patch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.builder.ArrayBuilder;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.patch.ops.Replace;
import com.pippsford.json.patch.ops.Test;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import com.pippsford.json.pointer.PointerFactory;
import java.util.List;

/** Tests for {@link Patch#rebase} and {@link PatchOperation#rebase}. */
public class PatchRebaseTest {

  private static final Canonical VALUE = Canonical.create("v");


  private static String rebasedPath(String path, String oldBase, String newBase) {
    return new Remove(path).rebase(oldBase, newBase).getPath();
  }


  @org.junit.jupiter.api.Test
  public void pathsUnderBaseAreRebased() {
    assertEquals("/x", rebasedPath("/a", "/a", "/x"));
    assertEquals("/x/b", rebasedPath("/a/b", "/a", "/x"));
    assertEquals("/x/y/b/c", rebasedPath("/a/b/c", "/a", "/x/y"));
    assertEquals("/x/0", rebasedPath("/a/0", "/a", "/x"));
    assertEquals("/x/-", rebasedPath("/a/-", "/a", "/x"));
    // Escaped keys survive
    assertEquals("/x/m~0n/p~1q", rebasedPath("/a/m~0n/p~1q", "/a", "/x"));
    assertEquals("/m~0n/b", rebasedPath("/a/b", "/a", "/m~0n"));
    // The empty key is a real key
    assertEquals("/x/", rebasedPath("/a/", "/a", "/x"));
    assertEquals("/x", rebasedPath("/", "/", "/x"));
  }


  @org.junit.jupiter.api.Test
  public void rootBase() {
    // Root as old base: prefix everything
    assertEquals("/x/a/b", rebasedPath("/a/b", "", "/x"));
    assertEquals("/x/", rebasedPath("/", "", "/x"));
    // Root as new base: strip the prefix
    assertEquals("/b", rebasedPath("/a/b", "/a", ""));
    assertEquals("", rebasedPath("/a", "/a", ""));
  }


  @org.junit.jupiter.api.Test
  public void dashIsLiteral() {
    assertEquals("/x/b", rebasedPath("/a/-/b", "/a/-", "/x"));
    assertEquals("/a/-/b", rebasedPath("/a/5/b", "/a/5", "/a/-"));
    // Not a wildcard
    assertEquals("/a/5/b", rebasedPath("/a/5/b", "/a/-", "/x"));
    // Not rejected in the middle of the new base
    assertEquals("/x/-/y/b", rebasedPath("/a/b", "/a", "/x/-/y"));
  }


  @org.junit.jupiter.api.Test
  public void pathsNotUnderBaseAreUnchanged() {
    for (String path : List.of("/ab", "/a~1b", "/a~0", "/b", "", "/", "/b/a")) {
      Remove remove = new Remove(path);
      assertSame(remove, remove.rebase("/a", "/x"), path);
    }
    // A parent of the base is not under it
    Remove remove = new Remove("/a");
    assertSame(remove, remove.rebase("/a/b", "/x"));
    // "/1" is not a base for "/10"
    remove = new Remove("/10");
    assertSame(remove, remove.rebase("/1", "/x"));
  }


  @org.junit.jupiter.api.Test
  public void identityRebaseReturnsSameInstance() {
    Remove remove = new Remove("/a/b");
    assertSame(remove, remove.rebase("/a", "/a"));
    Move move = new Move("/a/b", "/a/c");
    assertSame(move, move.rebase("/a", "/a"));
  }


  @org.junit.jupiter.api.Test
  public void invalidBasesAreRejected() {
    Remove remove = new Remove("/a");
    assertThrows(IllegalArgumentException.class, () -> remove.rebase("a", "/x"));
    assertThrows(IllegalArgumentException.class, () -> remove.rebase("/a", "x"));
    Patch patch = new Patch(List.of(remove));
    assertThrows(IllegalArgumentException.class, () -> patch.rebase("/b", "x"));
  }


  @org.junit.jupiter.api.Test
  public void eachOperationKeepsItsCriteria() {
    assertEquals(new Add("/x/b", VALUE), new Add("/a/b", VALUE).rebase("/a", "/x"));
    assertEquals(new Remove("/x/b"), new Remove("/a/b").rebase("/a", "/x"));
    assertEquals(new Replace("/x/b", VALUE), new Replace("/a/b", VALUE).rebase("/a", "/x"));
    assertEquals(Test.testValue("/x/b", VALUE), Test.testValue("/a/b", VALUE).rebase("/a", "/x"));
    assertEquals(
        Test.testResult("/x/b", ResultOfAdd.UPDATE),
        Test.testResult("/a/b", ResultOfAdd.UPDATE).rebase("/a", "/x")
    );
    assertEquals(
        Test.testDigest("/x/b", Test.DEFAULT_DIGEST, VALUE).toJsonObject(),
        Test.testDigest("/a/b", Test.DEFAULT_DIGEST, VALUE).rebase("/a", "/x").toJsonObject()
    );
  }


  @org.junit.jupiter.api.Test
  public void moveAndCopyRebaseBothPaths() {
    assertEquals(new Move("/x/c", "/x/b"), new Move("/a/c", "/a/b").rebase("/a", "/x"));
    assertEquals(new Copy("/x/c", "/x/b"), new Copy("/a/c", "/a/b").rebase("/a", "/x"));
  }


  @org.junit.jupiter.api.Test
  public void moveAndCopyRebaseOnlyMatchingPath() {
    // Only "path" is under the base
    assertEquals(new Move("/x/c", "/s"), new Move("/a/c", "/s").rebase("/a", "/x"));
    assertEquals(new Copy("/x/c", "/s"), new Copy("/a/c", "/s").rebase("/a", "/x"));
    // Only "from" is under the base
    assertEquals(new Move("/t", "/x/b"), new Move("/t", "/a/b").rebase("/a", "/x"));
    assertEquals(new Copy("/t", "/x/b"), new Copy("/t", "/a/b").rebase("/a", "/x"));
    // Neither
    Move move = new Move("/t", "/s");
    assertSame(move, move.rebase("/a", "/x"));
    Copy copy = new Copy("/t", "/s");
    assertSame(copy, copy.rebase("/a", "/x"));
  }


  @org.junit.jupiter.api.Test
  public void rebasedMoveIntoOwnChildIsRejected() {
    // from "/x", path "/a/b" -> path "/x/y/b", which is inside "/x"
    Move move = new Move("/a/b", "/x");
    assertThrows(InvalidPatchException.class, () -> move.rebase("/a", "/x/y"));
    Patch patch = new Patch(List.of(move));
    assertThrows(InvalidPatchException.class, () -> patch.rebase("/a", "/x/y"));
    // Copy has no such restriction
    Copy copy = new Copy("/a/b", "/x");
    assertDoesNotThrow(() -> copy.rebase("/a", "/x/y"));
  }


  @org.junit.jupiter.api.Test
  public void patchRebaseReturnsNewPatchAndLeavesOriginalUnchanged() {
    Remove inside = new Remove("/a/b");
    Remove outside = new Remove("/c");
    Patch patch = new Patch(List.of(inside, outside));

    Patch rebased = patch.rebase("/a", "/x");
    assertNotSame(patch, rebased);
    assertEquals(new Patch(List.of(new Remove("/x/b"), outside)), rebased);
    assertSame(outside, rebased.getOperations().get(1));
    assertEquals(new Patch(List.of(new Remove("/a/b"), new Remove("/c"))), patch);

    // A patch with nothing to change is still a new, equal patch
    Patch unchanged = patch.rebase("/z", "/x");
    assertNotSame(patch, unchanged);
    assertEquals(patch, unchanged);
  }


  @org.junit.jupiter.api.Test
  public void patchRebaseWithPointers() {
    Patch patch = new Patch(List.of(new Remove("/a/b"), new Move("/a/c", "/s")));
    assertEquals(
        patch.rebase("/a", "/x"),
        patch.rebase(PointerFactory.create("/a"), PointerFactory.create("/x"))
    );
  }


  @org.junit.jupiter.api.Test
  public void chainedRebase() {
    Patch patch = new Patch(List.of(new Remove("/a/1"), new Remove("/b/2"), new Copy("/a/3", "/b/4")));
    Patch rebased = patch.rebase("/a", "/x").rebase("/b", "/y");
    assertEquals(new Patch(List.of(new Remove("/x/1"), new Remove("/y/2"), new Copy("/x/3", "/y/4"))), rebased);
  }


  @org.junit.jupiter.api.Test
  public void rebasedPatchAppliesToSubtree() {
    CJObject subtree = new ObjectBuilder()
        .add("a", new ObjectBuilder().add("b", 1))
        .add("c", new ArrayBuilder().add(1).add(2))
        .build();
    CJObject document = new ObjectBuilder().add("x", subtree).add("y", 2).build();

    Patch patch = new Patch(List.of(
        new Add("/a/d", VALUE),
        new Remove("/c/0"),
        new Move("/e", "/a/b"),
        new Copy("/c/-", "/e"),
        new Replace("/a/d", Canonical.create("w")),
        Test.testValue("/e", Canonical.create(1))
    ));

    CJObject expected = document.copy();
    expected.put("x", patch.apply(subtree));

    CJObject actual = patch.rebase("", "/x").apply(document);
    assertEquals(expected, actual);
  }

}
