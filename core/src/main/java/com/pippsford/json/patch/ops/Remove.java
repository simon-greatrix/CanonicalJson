package com.pippsford.json.patch.ops;

import com.pippsford.json.CJObject;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.patch.PatchOperation;
import jakarta.annotation.Nonnull;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonStructure;

/**
 * A "remove" operation.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public class Remove extends PatchOperation {

  /**
   * New instance.
   *
   * @param path the path to remove
   */
  public Remove(@Nonnull String path) {
    super(path);
  }


  /**
   * New instance.
   *
   * @param object the specification of the remove operation
   */
  public Remove(@Nonnull CJObject object) {
    super(object);
  }


  @Nonnull
  @Override
  public <T extends JsonStructure> T apply(@Nonnull T target) {
    return pointer.remove(target);
  }


  @Nonnull
  @Override
  public Operation getOperation() {
    return Operation.REMOVE;
  }


  @Nonnull
  @Override
  public CJObject toJsonObject() {
    return new ObjectBuilder()
        .add("op", getOperation().operationName())
        .add("path", getPath())
        .build();
  }


  @Nonnull
  @Override
  protected Remove withPath(@Nonnull String newPath) {
    return new Remove(newPath);
  }

}
