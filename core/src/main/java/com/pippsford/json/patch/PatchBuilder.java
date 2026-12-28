package com.pippsford.json.patch;

import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.patch.ops.Replace;
import com.pippsford.json.patch.ops.Test;
import com.pippsford.json.pointer.PointerFactory;
import com.pippsford.json.primitive.CJFalse;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.CJTrue;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonPatch;
import jakarta.json.JsonPatchBuilder;
import jakarta.json.JsonValue;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Builder for JSON patches.
 *
 * @author Simon Greatrix on 28/01/2020.
 */
public class PatchBuilder implements JsonPatchBuilder, Iterable<PatchOperation> {

  private final List<PatchOperation> operationList = new ArrayList<>();


  /** New instance. */
  public PatchBuilder() {
    // do nothing
  }


  /**
   * New instance.
   *
   * @param operations the JSON representation of the patch operations
   */
  public PatchBuilder(@Nullable JsonArray operations) {
    operationList.addAll(PatchOperation.convert(operations));
  }


  @Override
  @Nonnull
  public PatchBuilder add(@Nonnull String path, @Nonnull JsonValue value) {
    operationList.add(new Add(path, value));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder add(@Nonnull String path, @Nonnull String value) {
    operationList.add(new Add(path, CJString.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder add(@Nonnull String path, int value) {
    operationList.add(new Add(path, CJNumber.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder add(@Nonnull String path, boolean value) {
    operationList.add(new Add(path, value ? CJTrue.TRUE : CJFalse.FALSE));
    return this;
  }


  /**
   * Add an operation to this patch.
   *
   * @param index     where to add the operation
   * @param operation the operation to add
   */
  public void addOperation(int index, @Nonnull PatchOperation operation) {
    operationList.add(index, operation);
  }


  /**
   * {@inheritDoc}
   *
   * <p>NOTE: The builder remains usable after calling this method. Further modifications are not reflected in the built Patch..</p>
   */
  @Override
  @Nonnull
  public Patch build() {
    return new Patch(operationList);
  }


  @Override
  @Nonnull
  public PatchBuilder copy(@Nonnull String path, @Nonnull String from) {
    operationList.add(new Copy(path, from));
    return this;
  }


  /**
   * Create a "test" operation that validates against the SHA-512/256 digest of the canonical representation of the value.
   *
   * @param path  the path to test
   * @param value the expected value
   *
   * @return the builder
   */
  @Nonnull
  public PatchBuilder digest(@Nonnull String path, @Nullable JsonValue value) {
    return digest(path, Test.DEFAULT_DIGEST, value);
  }


  /**
   * Create a "test" operation that validates against the digest of the canonical representation of the value.
   *
   * @param path      the path to test
   * @param algorithm the digest algorithm
   * @param value     the expected value
   *
   * @return the builder
   */
  @Nonnull
  public PatchBuilder digest(@Nonnull String path, @Nullable String algorithm, @Nullable JsonValue value) {
    operationList.add(Test.testDigest(PointerFactory.create(path), algorithm, value));
    return this;
  }


  /**
   * Get the operation at the specified index.
   *
   * @param index the index
   *
   * @return the operation
   */
  @Nonnull
  public PatchOperation getOperation(int index) {
    return operationList.get(index);
  }


  /**
   * Include an existing patch into this one.
   *
   * @param jsonPatch the patch to include
   *
   * @return this
   */
  @Nonnull
  public PatchBuilder include(@Nonnull JsonPatch jsonPatch) {
    return include("", jsonPatch);
  }


  /**
   * Include an existing patch into this one, with all operations relocated to under the specified path.
   *
   * @param path      the path under which the patch is included.
   * @param jsonPatch the patch to include
   *
   * @return this
   */
  @Nonnull
  public PatchBuilder include(@Nonnull String path, @Nonnull JsonPatch jsonPatch) {
    Patch patch;
    if (jsonPatch instanceof Patch) {
      patch = (Patch) jsonPatch;
    } else {
      patch = new Patch(jsonPatch.toJsonArray());
    }

    if (!path.isEmpty()) {
      patch = patch.rebase("", path);
    }

    operationList.addAll(patch.getOperations());

    return this;
  }


  @Nonnull
  @Override
  public Iterator<PatchOperation> iterator() {
    return operationList.iterator();
  }


  @Override
  @Nonnull
  public PatchBuilder move(@Nonnull String path, @Nonnull String from) {
    operationList.add(new Move(path, from));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder remove(@Nonnull String path) {
    operationList.add(new Remove(path));
    return this;
  }


  /**
   * Remove the operation at the specified index.
   *
   * @param index the index
   */
  public void removeOperation(int index) {
    operationList.remove(index);
  }


  @Override
  @Nonnull
  public PatchBuilder replace(@Nonnull String path, @Nonnull JsonValue value) {
    operationList.add(new Replace(path, value));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder replace(@Nonnull String path, @Nonnull String value) {
    operationList.add(new Replace(path, CJString.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder replace(@Nonnull String path, int value) {
    operationList.add(new Replace(path, CJNumber.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder replace(@Nonnull String path, boolean value) {
    operationList.add(new Replace(path, value ? CJTrue.TRUE : CJFalse.FALSE));
    return this;
  }


  /**
   * Set the operation at the specified index.
   *
   * @param index     the index
   * @param operation the operation
   */
  public void setOperation(int index, @Nonnull PatchOperation operation) {
    operationList.set(index, operation);
  }


  /**
   * Get the number of operations in this patch.
   *
   * @return the number of operations
   */
  public int size() {
    return operationList.size();
  }


  @Override
  @Nonnull
  public PatchBuilder test(@Nonnull String path, @Nonnull JsonValue value) {
    operationList.add(Test.testValue(PointerFactory.create(path), value));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder test(@Nonnull String path, @Nullable String value) {
    if (value == null) {
      return test(path, CJNull.NULL);
    }

    operationList.add(Test.testValue(PointerFactory.create(path), CJString.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder test(@Nonnull String path, int value) {
    operationList.add(Test.testValue(PointerFactory.create(path), CJNumber.create(value)));
    return this;
  }


  @Override
  @Nonnull
  public PatchBuilder test(@Nonnull String path, boolean value) {
    operationList.add(Test.testValue(PointerFactory.create(path), value ? CJTrue.TRUE : CJFalse.FALSE));
    return this;
  }

}
