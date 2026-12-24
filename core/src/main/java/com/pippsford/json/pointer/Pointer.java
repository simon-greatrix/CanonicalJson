package com.pippsford.json.pointer;

import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;

/**
 * A JSON pointer, with extensions.
 *
 * @author Simon Greatrix on 27/01/2020.
 */
public class Pointer implements JsonExtendedPointer {

  /**
   * Perform the escaping of the '~' and '/' characters as required by the standard.
   *
   * @param key the key to escape
   *
   * @return the escape key (or the original key if no escaping was required)
   */
  @Nonnull
  public static String escapeKey(@Nonnull String key) {
    if (key.indexOf('~') == -1 && key.indexOf('/') == -1) {
      return key;
    }
    return key.replace("~", "~0").replace("/", "~1");
  }


  /** The path. */
  protected final String path;

  /** The root of this path. */
  protected final PathElement root;


  /**
   * New instance.
   *
   * @param path the path
   * @param root the root of this path
   */
  public Pointer(@Nonnull String path, @Nonnull PathElement root) {
    this.path = path;
    this.root = root;
  }


  @Override
  public <T extends JsonStructure> T add(@Nonnull T target, @Nonnull JsonValue value) {
    if (target.getValueType() == ValueType.OBJECT) {
      root.add((JsonObject) target, value);
    } else {
      root.add((JsonArray) target, value);
    }
    return target;
  }


  @Override
  public boolean containsValue(JsonStructure target) {
    if (target.getValueType() == ValueType.OBJECT) {
      return root.containsValue((JsonObject) target);
    }
    return root.containsValue((JsonArray) target);
  }


  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T extends JsonStructure> T copy(@Nonnull T source, @Nullable T target) {
    if (source instanceof JsonObject) {
      return (T) doCopy((JsonObject) source, (JsonObject) target);
    }
    return (T) doCopy((JsonArray) source, (JsonArray) target);
  }


  private JsonObject doCopy(JsonObject source, JsonObject target) {
    if (target == null || target == JsonValue.EMPTY_JSON_OBJECT) {
      target = new CJObject();
    }
    root.copy(source, target);
    return target;
  }


  private JsonArray doCopy(JsonArray source, JsonArray target) {
    if (target == null || target == JsonValue.EMPTY_JSON_ARRAY) {
      target = new CJArray();
    }
    root.copy(source, target);
    return target;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof JsonExtendedPointer jPointer)) {
      return false;
    }

    return path.equals(jPointer.getPath());
  }


  @Nonnull
  @Override
  public String getPath() {
    return path;
  }


  @Nullable
  @Override
  public PathElement getPathElement() {
    return root;
  }


  @Nonnull
  @Override
  public JsonValue getValue(@Nonnull JsonStructure target) {
    if (target.getValueType() == ValueType.OBJECT) {
      return root.getValue((JsonObject) target);
    }
    return root.getValue((JsonArray) target);
  }


  @Override
  public int hashCode() {
    return path.hashCode();
  }


  @Override
  public boolean isParentOf(@Nonnull JsonExtendedPointer other) {
    if (other instanceof EmptyPointer) {
      // Empty cannot be contained within this.
      return false;
    }
    return root.contains(((Pointer) other).root);
  }


  @Nullable
  @Override
  public JsonValue optValue(@Nonnull JsonStructure target) {
    if (target.getValueType() == ValueType.OBJECT) {
      return root.optValue((JsonObject) target);
    }
    return root.optValue((JsonArray) target);
  }


  @Override
  public <T extends JsonStructure> T remove(@Nonnull T target) {
    if (target.getValueType() == ValueType.OBJECT) {
      root.remove((JsonObject) target);
    } else {
      root.remove((JsonArray) target);
    }
    return target;
  }


  @Override
  public <T extends JsonStructure> T replace(@Nonnull T target, JsonValue value) {
    if (target.getValueType() == ValueType.OBJECT) {
      root.replace((JsonObject) target, value);
    } else {
      root.replace((JsonArray) target, value);
    }
    return target;
  }


  @Nonnull
  @Override
  public ResultOfAdd testAdd(@Nonnull JsonStructure target) {
    if (target.getValueType() == ValueType.OBJECT) {
      return root.testAdd((JsonObject) target);
    }
    return root.testAdd((JsonArray) target);
  }

}
