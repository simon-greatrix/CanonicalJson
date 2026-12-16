package com.pippsford.json.patch.ops;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.builder.ObjectBuilder;
import com.pippsford.json.patch.PatchOperation;
import com.pippsford.json.pointer.JsonExtendedPointer;
import com.pippsford.json.pointer.JsonExtendedPointer.ResultOfAdd;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonPatch.Operation;
import jakarta.json.JsonValue;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * A "test" operation. The standard test is extended to allow verification of cryptographic digests.
 *
 * @author Simon Greatrix on 06/02/2020.
 */
public abstract class Test extends PatchOperation {

  /** The default digest algorithm used to calculate digests of canonical JSON (SHA-512/256). */
  public static final String DEFAULT_DIGEST = "SHA-512/256";



  /** The type of test. */
  public enum Type {
    /** The test compares a value. */
    VALUE,
    /** The test compares a digest. */
    DIGEST,
    /** The test compares the result of an add operation. */
    RESULT
  }


  /**
   * New instance. Exactly one of <code>value</code>, <code>digest</code>, or <code>resultOfAdd</code> must be specified.
   *
   * @param path        the path to test
   * @param value       the value to check against
   * @param digest      the digest to check against
   * @param resultOfAdd the required result of an add operation to this
   *
   * @return the new test
   */
  @Nonnull
  public static Test create(
      @Nonnull String path,
      @Nullable JsonValue value,
      @Nullable JsonObject digest,
      @Nullable ResultOfAdd resultOfAdd
  ) {
    int flags = 0;
    if (value != null) {
      flags |= 1;
    }
    if (digest != null) {
      flags |= 2;
    }
    if (resultOfAdd != null) {
      flags |= 4;
    }
    return switch (flags) {
      case 1 -> new TestValue(path, value);
      case 2 -> new TestDigest(path, digest.getString("algorithm"), digest.getString("value"));
      case 4 -> new TestResult(path, resultOfAdd);
      default -> throw new IllegalArgumentException("Test case must specify exactly one of 'value', 'digest', or 'resultOfAdd'");
    };
  }


  /**
   * Create a new instance from its JSON representation.
   *
   * @param object representation of the test
   *
   * @return the new test
   */
  @Nonnull
  public static Test create(@Nonnull CJObject object) {
    String resultName = object.optString("resultOfAdd");
    ResultOfAdd result = (resultName == null) ? null : ResultOfAdd.valueOf(resultName);

    return create(
        object.getString("path"),
        object.optJsonValue("value"),
        object.optObject("digest"),
        result
    );
  }


  /**
   * Calculate the digest of the canonical representation of a JsonValue, using the specified algorithm.
   *
   * @param algorithm the algorithm. If null or empty, the default algorithm is used.
   * @param jsonValue the value
   *
   * @return the digest
   * @throws JsonException if the algorithm is invalid
   */
  @Nonnull
  public static byte[] digest(@Nullable String algorithm, @Nullable JsonValue jsonValue) {
    if (algorithm == null || algorithm.isEmpty()) {
      algorithm = DEFAULT_DIGEST;
    }
    MessageDigest hash;
    try {
      hash = MessageDigest.getInstance(algorithm);
    } catch (NoSuchAlgorithmException e) {
      throw new JsonException("Invalid digest algorithm: \"" + algorithm + "\"", e);
    }

    String canonical = Canonical.toCanonicalString(Canonical.cast(jsonValue));
    return hash.digest(canonical.getBytes(UTF_8));
  }


  /**
   * Create a test that verifies the digest of the JSON structure indicated by the path.
   *
   * @param path      the path
   * @param algorithm the digest algorithm
   * @param value     the value to digest
   *
   * @return the test
   */
  @Nonnull
  public static Test testDigest(@Nonnull String path, @Nullable String algorithm, @Nullable JsonValue value) {
    if (algorithm == null || algorithm.isEmpty()) {
      algorithm = DEFAULT_DIGEST;
    }
    return new TestDigest(path, algorithm, digest(algorithm, value));
  }


  /**
   * Create a test that verifies the digest of the JSON structure indicated by the pointer.
   *
   * @param pointer   the pointer
   * @param algorithm the digest algorithm
   * @param value     the value to digest
   *
   * @return the test
   */
  @Nonnull
  public static Test testDigest(@Nonnull JsonExtendedPointer pointer, @Nullable String algorithm, @Nullable JsonValue value) {
    if (algorithm == null || algorithm.isEmpty()) {
      algorithm = DEFAULT_DIGEST;
    }
    return new TestDigest(pointer, algorithm, digest(algorithm, value));
  }


  /**
   * Create a test that verifies result of an 'add' operation.
   *
   * @param path   the path
   * @param result the result
   *
   * @return the test
   */
  @Nonnull
  public static Test testResult(@Nonnull String path, @Nonnull ResultOfAdd result) {
    return new TestResult(path, result);
  }


  /**
   * Create a test that verifies result of an 'add' operation.
   *
   * @param pointer the pointer
   * @param result  the result
   *
   * @return the test
   */
  @Nonnull
  public static Test testResult(@Nonnull JsonExtendedPointer pointer, @Nonnull ResultOfAdd result) {
    return new TestResult(pointer, result);
  }


  /**
   * Create a test that verifies the value of the JSON structure indicated by the path. The digest is specified as
   *
   * @param path  the path
   * @param value the value
   *
   * @return the test
   */
  @Nonnull
  public static Test testValue(@Nonnull String path, @Nonnull JsonValue value) {
    return new TestValue(path, value);
  }


  /**
   * Create a test that verifies the value of the JSON structure indicated by the pointer.
   *
   * @param pointer the pointer
   * @param value   the value
   *
   * @return the test
   */
  @Nonnull
  public static Test testValue(@Nonnull JsonExtendedPointer pointer, @Nonnull JsonValue value) {
    return new TestValue(pointer, value);
  }


  /**
   * New instance using a pointer.
   *
   * @param pointer the pointer
   */
  protected Test(@Nonnull JsonExtendedPointer pointer) {
    super(pointer);
  }


  /**
   * New instance using a path.
   *
   * @param path the path
   */
  protected Test(@Nonnull String path) {
    super(path);
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Test test)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }

    return Objects.equals(getType(), test.getType()) && Objects.equals(getCriteria(), test.getCriteria());
  }


  /**
   * Get the criteria object for this test. The criteria is the value, digest, or resultOfAdd that the test compares to.
   *
   * @return the criteria object.
   */
  protected abstract Object getCriteria();


  /**
   * Get the expected digest of the value at the test path.
   *
   * @return the expected digest, or null if it is not applicable
   */
  @Nullable
  public JsonValue getDigest() {
    return null;
  }


  @Nonnull
  @Override
  public Operation getOperation() {
    return Operation.TEST;
  }


  /**
   * Get the expected result of an "add" operation on the test path.
   *
   * @return the expected result, or null if not applicable
   */
  @Nullable
  public ResultOfAdd getResultOfAdd() {
    return null;
  }


  /**
   * Get the type of this test.
   *
   * @return the test's type
   */
  @Nonnull
  public abstract Type getType();


  /**
   * Get the value to test against.
   *
   * @return the value, or null if not applicable
   */
  @Nullable
  public JsonValue getValue() {
    return null;
  }


  @Override
  public int hashCode() {
    int result = super.hashCode();
    result = 31 * result + Objects.hash(getValue(), getDigest(), getResultOfAdd());
    return result;
  }


  /**
   * Convert this instance to a JSON object using the provided builder.
   *
   * @param builder the builder
   */
  protected abstract void toJsonObject(ObjectBuilder builder);


  @Nonnull
  @Override
  public CJObject toJsonObject() {
    ObjectBuilder builder = new ObjectBuilder()
        .add("op", getOperation().operationName())
        .add("path", getPath());

    toJsonObject(builder);

    return builder.build();
  }

}
