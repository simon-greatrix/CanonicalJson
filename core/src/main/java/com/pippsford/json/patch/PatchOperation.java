package com.pippsford.json.patch;

import com.pippsford.json.CJObject;
import com.pippsford.json.FormattedJson;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.patch.ops.Replace;
import com.pippsford.json.patch.ops.Test;
import com.pippsford.json.pointer.JsonExtendedPointer;
import com.pippsford.json.pointer.PointerFactory;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonStructure;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An operation in a patch.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public abstract class PatchOperation implements FormattedJson {

  /**
   * Convert a JsonArray specifying patch operations to the actual operations.
   *
   * @param array array
   *
   * @return the operations
   */
  @Nonnull
  static List<PatchOperation> convert(@Nullable JsonArray array) {
    if (array == null) {
      return List.of();
    }
    int s = array.size();
    List<PatchOperation> operations = new ArrayList<>(s);
    for (int i = 0; i < s; i++) {
      operations.add(create(array.getJsonObject(i)));
    }
    return operations;
  }


  /**
   * Create the patch operation specified by a JSON object.
   *
   * @param object the JSON object that specifies the operation
   *
   * @return the operation
   * @throws InvalidPatchException if the operation is not recognised
   */
  @Nonnull
  public static PatchOperation create(@Nonnull JsonObject object) {
    CJObject jsonObject = CJObject.asObject(object);
    String op = jsonObject.getString("op");
    return switch (op) {
      case "add" -> new Add(jsonObject);
      case "copy" -> new Copy(jsonObject);
      case "move" -> new Move(jsonObject);
      case "remove" -> new Remove(jsonObject);
      case "replace" -> new Replace(jsonObject);
      case "test" -> Test.create(jsonObject);
      default -> throw new InvalidPatchException("Unknown operation: \"" + op + "\"");
    };
  }


  /** The pointer to the target. */
  protected final JsonExtendedPointer pointer;

  private final String path;


  /**
   * New instance.
   *
   * @param path the path
   */
  protected PatchOperation(@Nonnull String path) {
    this.path = Objects.requireNonNull(path, "path must be specified");
    pointer = PointerFactory.create(path);
  }


  /**
   * New instance.
   *
   * @param pointer the pointer
   */
  protected PatchOperation(@Nonnull JsonExtendedPointer pointer) {
    path = Objects.requireNonNull(pointer, "pointer must be specified").getPath();
    this.pointer = pointer;
  }


  /**
   * New instance.
   *
   * @param object the JSON object that specifies the operation
   */
  protected PatchOperation(@Nonnull CJObject object) {
    this(object.getString("path"));
  }


  /**
   * Apply this operation to the target.
   *
   * @param <T>    the type of the target
   * @param target the target
   *
   * @return the modified target
   */
  @Nonnull
  public abstract <T extends JsonStructure> T apply(@Nonnull T target);


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof PatchOperation operation)) {
      return false;
    }

    return path.equals(operation.path);
  }


  /**
   * Get the operation name.
   *
   * @return the operation name
   */
  @Nonnull
  public String getOp() {
    return getOperation().operationName();
  }


  /**
   * Get the operation this patch operation represents.
   *
   * @return the operation.
   */
  @Nonnull
  public abstract Operation getOperation();


  /**
   * Get the path of this operation.
   *
   * @return the path
   */
  @Nonnull
  public String getPath() {
    return path;
  }


  /**
   * Get the pointer used in the operation.
   *
   * @return the pointer
   */
  @Nonnull
  public JsonExtendedPointer getPathPointer() {
    return pointer;
  }


  @Override
  public int hashCode() {
    return path.hashCode();
  }


  /**
   * Output this operation as a JSON object in canonical form.
   *
   * @return the JSON object that specifies this operation
   */
  @Nonnull
  public String toCanonicalString() {
    return toJsonObject().toCanonicalString();
  }


  /**
   * Output this operation as a JSON object.
   *
   * @return the JSON object that specifies this operation
   */
  @Nonnull
  public abstract CJObject toJsonObject();


  /**
   * Output this operation as a JSON object in pretty form.
   *
   * @return the JSON object that specifies this operation
   */
  @Nonnull
  public String toPrettyString() {
    return toJsonObject().toPrettyString();
  }


  @Override
  public String toString() {
    return toJsonObject().toString();
  }

}
