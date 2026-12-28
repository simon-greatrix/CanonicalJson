package com.pippsford.json.jackson;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.patch.Patch;
import com.pippsford.json.patch.PatchOperation;
import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.patch.ops.Replace;
import com.pippsford.json.patch.ops.Test;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonPatch;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import java.util.Collections;

/**
 * A Jackson module to register the serializers and deserializers for jakarta.json types.
 *
 * @author Simon Greatrix on 12/02/2020.
 */
public class JsonModule extends SimpleModule {

  /** The version of the library. */
  public static final Version LIBRARY_VERSION = VersionUtil.parseVersion("4.0", "com.pippsford", "canonical-json-jackson2");


  /**
   * New instance.
   */
  public JsonModule() {
    super("Canonical-JSON", LIBRARY_VERSION);

    // Serializers for the concrete types of this library.
    addSerializer(new JsonObjectSerializer());
    addSerializer(new JsonArraySerializer());
    addSerializer(new CJBaseSerializer());
    addSerializer(new FormattedSerializer<>(Patch.class, Patch::toJsonArray));
    addSerializer(new FormattedSerializer<>(PatchOperation.class, PatchOperation::toJsonObject));

    // Deserializers for the concrete types. Module lookups are by exact class, so each concrete type must be listed.
    addDeserializer(CJObject.class, new ReaderDeserializer<>(CJObject.class, r -> CJObject.asObject(r.readObject()), CJObject::new));
    addDeserializer(CJArray.class, new ReaderDeserializer<>(CJArray.class, r -> CJArray.asArray(r.readArray()), CJArray::new));
    addDeserializer(Patch.class, new ReaderDeserializer<>(Patch.class, r -> new Patch(r.readArray()), () -> new Patch(Collections.emptyList())));
    addPatchOperation(PatchOperation.class);
    addPatchOperation(Add.class);
    addPatchOperation(Copy.class);
    addPatchOperation(Move.class);
    addPatchOperation(Remove.class);
    addPatchOperation(Replace.class);
    addPatchOperation(Test.class);

    // Deserializers for the jakarta.json interfaces.
    addDeserializer(JsonObject.class, new JsonObjectDeserializer());
    addDeserializer(JsonArray.class, new JsonArrayDeserializer());
    addDeserializer(JsonStructure.class, new JsonStructureDeserializer());
    addDeserializer(JsonValue.class, new JsonValueDeserializer());
    addDeserializer(JsonPatch.class, new JsonPatchDeserializer());
  }


  private <T extends PatchOperation> void addPatchOperation(Class<T> type) {
    addDeserializer(type, new ReaderDeserializer<>(type, r -> {
      PatchOperation operation = PatchOperation.create(r.readObject());
      if (!type.isInstance(operation)) {
        throw new InvalidPatchException("Expected a " + type.getSimpleName() + " operation but found \"" + operation.getOp() + "\"");
      }
      return type.cast(operation);
    }, () -> {
      throw new InvalidPatchException("A patch operation cannot be empty");
    }));
  }

}
