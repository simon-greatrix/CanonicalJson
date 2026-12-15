package com.pippsford.json.jackson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.exception.InvalidPatchException;
import com.pippsford.json.patch.Patch;
import com.pippsford.json.patch.PatchBuilder;
import com.pippsford.json.patch.PatchOperation;
import com.pippsford.json.patch.ops.Add;
import com.pippsford.json.patch.ops.Copy;
import com.pippsford.json.patch.ops.Move;
import com.pippsford.json.patch.ops.Remove;
import com.pippsford.json.patch.ops.Replace;
import com.pippsford.json.primitive.CJString;

/** The JSON form of patches and the concrete types must not depend on annotations, only on {@link JsonModule}. */
public class PatchWireFormatTest {

  private static final String PATCH_JSON = "[{\"op\":\"add\",\"path\":\"/a\",\"value\":{}},{\"from\":\"/a\",\"op\":\"copy\",\"path\":\"/b\"},"
      + "{\"from\":\"/a\",\"op\":\"move\",\"path\":\"/c\"},{\"op\":\"remove\",\"path\":\"/d\"},{\"op\":\"replace\",\"path\":\"/e\",\"value\":\"x\"}]";

  private final ObjectMapper mapper = new ObjectMapper().registerModule(new JsonModule());


  private Patch patch() {
    return new Patch(List.of(
        new Add("/a", new CJObject()), new Copy("/b", "/a"), new Move("/c", "/a"), new Remove("/d"), new Replace("/e", CJString.create("x"))
    ));
  }


  @Test
  public void concreteTypesRoundTrip() throws Exception {
    CJObject object = new CJObject();
    object.put("k", 1);
    assertEquals("{\"k\":1}", mapper.writeValueAsString(object));
    assertEquals(object, mapper.readValue("{\"k\":1}", CJObject.class));
    CJArray array = new CJArray();
    array.add("v");
    assertEquals("[\"v\"]", mapper.writeValueAsString(array));
    assertEquals(array, mapper.readValue("[\"v\"]", CJArray.class));
    assertEquals("\"s\"", mapper.writeValueAsString(CJString.create("s")));
  }


  @Test
  public void operationDeserialization() throws Exception {
    assertInstanceOf(Remove.class, mapper.readValue("{\"op\":\"remove\",\"path\":\"/x\"}", PatchOperation.class));
    assertInstanceOf(Add.class, mapper.readValue("{\"op\":\"add\",\"path\":\"/x\",\"value\":1}", Add.class));
    assertInstanceOf(com.pippsford.json.patch.ops.Test.class, mapper.readValue("{\"op\":\"test\",\"path\":\"/x\",\"value\":1}", PatchOperation.class));
  }


  @Test
  public void operationOfWrongType() {
    // Jackson wraps exceptions thrown by deserializers, so look for the cause.
    Throwable t = assertThrows(Exception.class, () -> mapper.readValue("{\"op\":\"remove\",\"path\":\"/x\"}", Add.class));
    while (t != null && !(t instanceof InvalidPatchException)) {
      t = t.getCause();
    }
    assertInstanceOf(InvalidPatchException.class, t);
  }


  @Test
  public void patchRoundTrip() throws Exception {
    JsonNode expected = mapper.readTree(PATCH_JSON);
    assertEquals(expected, mapper.readTree(mapper.writeValueAsString(patch())));
    assertEquals(patch(), mapper.readValue(PATCH_JSON, Patch.class));
  }


  @Test
  public void patchSerializesAsOperations() throws Exception {
    Patch patch = patch();
    for (int i = 0; i < patch.getOperations().size(); i++) {
      PatchOperation op = patch.getOperations().get(i);
      JsonNode node = mapper.readTree(mapper.writeValueAsString(op));
      assertEquals(mapper.readTree(PATCH_JSON).get(i), node);
    }
  }

  @Test
  public void builtPatchRoundTrip() throws Exception {
    PatchBuilder builder = new PatchBuilder();
    builder.add("/a/b/c", 1);
    builder.copy("/a/b/ex1", "/a/b/ex2");
    builder.digest("/a/b/c", "SHA-256", CJString.create("Hello, World!"));
    builder.move("/a/x", "/a/y");
    builder.remove("/c/d");
    builder.replace("/x", "/y");
    builder.test("/a/b/d1", true);
    Patch built = builder.build();
    assertEquals(built, mapper.readValue(mapper.writeValueAsString(built), Patch.class));
  }

}
