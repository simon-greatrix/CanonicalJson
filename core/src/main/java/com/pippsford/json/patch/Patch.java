package com.pippsford.json.patch;

import com.pippsford.json.CJArray;
import com.pippsford.json.Canonical;
import com.pippsford.json.FormattedJson;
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
