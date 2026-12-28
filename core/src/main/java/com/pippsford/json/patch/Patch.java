package com.pippsford.json.patch;

import com.pippsford.json.CJArray;
import com.pippsford.json.Canonical;
import com.pippsford.json.FormattedJson;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.pointer.JsonExtendedPointer;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonPatch;
import jakarta.json.JsonStructure;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of JSON Patch as defined in RFC-6902.
 *
 * @author Simon Greatrix on 28/01/2020.
 */
public class Patch implements JsonPatch, FormattedJson {

  private final List<PatchOperation> operations;


  /**
   * New instance.
   *
   * @param operationList the list of patch operations that constitute this patch
   */
  public Patch(@Nullable List<PatchOperation> operationList) {
    operations = new ArrayList<>();
    if (operationList != null) {
      operations.addAll(operationList);
    }
  }


  /**
   * Create a new instance from its JSON representation.
   *
   * @param array the representation
   */
  public Patch(@Nullable JsonArray array) {
    operations = PatchOperation.convert(array);
  }


  @Override
  public <T extends JsonStructure> T apply(T target) {
    @SuppressWarnings("unchecked")
    T output = (T) Canonical.cast(target).copy();
    for (PatchOperation op : operations) {
      output = op.apply(output);
    }
    return output;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Patch patch)) {
      return false;
    }

    return operations.equals(patch.operations);
  }


  /**
   * Get the operations that constitute this patch. Note that the patch may be manipulated by changing the values in this list.
   *
   * @return a mutable list of operations
   */
  @Nonnull
  public List<PatchOperation> getOperations() {
    return operations;
  }


  public int hashCode() {
    return operations.hashCode();
  }


  /**
   * Create a new patch that applies at a different location. Every path in this patch that is equal to, or a descendant of, {@code oldBase} has that
   * prefix replaced with {@code newBase}. Paths not under {@code oldBase} are left unchanged, so a patch may be rebased in steps by chaining calls.
   *
   * <p>The comparison is by reference token, so "/a" is a base for "/a/b" but not for "/ab". The '-' token is treated literally as it may be an object
   * key. For "move" and "copy" operations, the "path" and "from" locations are rebased independently.</p>
   *
   * <p>A new patch is always returned, as the operation list of a patch is mutable. Operations which are unchanged are shared with this patch.</p>
   *
   * @param oldBase the base to replace
   * @param newBase the replacement base
   *
   * @return the rebased patch
   * @throws IllegalArgumentException if either base is not a valid pointer path
   * @throws InvalidPatchException    if a rebased operation would be invalid, such as a "move" into one of its own children
   */
  @Nonnull
  public Patch rebase(@Nonnull String oldBase, @Nonnull String newBase) {
    List<PatchOperation> rebased = new ArrayList<>(operations.size());
    for (PatchOperation op : operations) {
      rebased.add(op.rebase(oldBase, newBase));
    }
    return new Patch(rebased);
  }


  /**
   * Create a new patch that applies at a different location. See {@link #rebase(String, String)}.
   *
   * @param oldBase the base to replace
   * @param newBase the replacement base
   *
   * @return the rebased patch
   * @throws InvalidPatchException if a rebased operation would be invalid, such as a "move" into one of its own children
   */
  @Nonnull
  public Patch rebase(@Nonnull JsonExtendedPointer oldBase, @Nonnull JsonExtendedPointer newBase) {
    return rebase(oldBase.getPath(), newBase.getPath());
  }


  @Nonnull
  public String toCanonicalString() {
    return toJsonArray().toCanonicalString();
  }


  @Override
  @Nonnull
  public CJArray toJsonArray() {
    CJArray jsonArray = new CJArray();
    for (PatchOperation op : operations) {
      jsonArray.add(op.toJsonObject());
    }
    return jsonArray;
  }


  @Nonnull
  public String toPrettyString() {
    return toJsonArray().toPrettyString();
  }


  @Override
  public String toString() {
    return toJsonArray().toString();
  }

}
