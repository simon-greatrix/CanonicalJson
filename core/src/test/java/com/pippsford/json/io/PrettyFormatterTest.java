package com.pippsford.json.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.io.StringWriter;

import jakarta.json.JsonValue;
import org.junit.jupiter.api.Test;

import com.pippsford.json.exception.JsonIOException;
import com.pippsford.json.primitive.CJBase;
import com.pippsford.json.primitive.CJTrue;

/**
 * @author Simon Greatrix on 21/11/2020.
 */
public class PrettyFormatterTest {

  /** Force an I/O Exception where none is expected. */
  static class BadPrettyFormatter extends PrettyFormatter {

    public BadPrettyFormatter(Appendable appendable, int smallStructureLimit) {
      super(appendable, smallStructureLimit);
    }


    @Override
    public PrettyFormatter append(char c) {
      throwSneakyIOException();
      return this;
    }

  }


  /** Sneaky thrower. */
  @SuppressWarnings("unchecked")
  public static <E extends Throwable> void sneakyThrow(Throwable e) throws E {
    throw (E) e;
  }


  /** Throws a sneaky IOException. */
  private static void throwSneakyIOException() {
    sneakyThrow(new IOException("sneaky"));
  }

  final StringWriter writer = new StringWriter();

  final PrettyFormatter formatter = new PrettyFormatter(writer, 15);

  final TrustedGenerator generator = new TrustedGenerator(formatter);


  @Test
  void append() {
    formatter.append('1').append("234").append("abd5678def", 3, 7);
    assertEquals("12345678", writer.toString());
  }


  @Test
  public void flush() {
    generator.writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeEnd()
        .flush();
    generator.writeEnd()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .close();
    assertEquals(
        """
            [
              [
                [
                  [
                    [
                      []
                    ]
                  ]
                ]
              ]
            ]""", writer.toString()
    );
  }


  @Test
  public void writeEmptyArray() {
    generator.write(JsonValue.EMPTY_JSON_ARRAY);
    generator.close();
    assertEquals("[]", writer.toString());
  }


  @Test
  public void writeEmptyObject() {
    generator.write(JsonValue.EMPTY_JSON_OBJECT);
    generator.close();
    assertEquals("{}", writer.toString());
  }


  @Test
  void writeKeyHandlesException() {
    BadPrettyFormatter formatter1 = new BadPrettyFormatter(new StringBuffer(), 15);
    assertThrows(InternalError.class, () -> formatter1.writeKey("key"));
  }


  @Test
  public void writeLiteral() {
    generator.write(CJTrue.TRUE);
    generator.close();
    assertEquals("true", writer.toString());
  }


  @Test
  public void writeSmallArray1() {
    generator.writeStartArray().write(true).writeEnd().close();
    assertEquals("[ true ]", writer.toString());
  }


  @Test
  public void writeSmallArray2() {
    generator.writeStartArray().write(true).writeEnd().close();
    assertEquals("[ true ]", writer.toString());
  }


  @Test
  public void writeSmallArray3() {
    generator.writeStartArray().write(1).write("a").writeStartObject().writeEnd().writeEnd().close();
    assertEquals("[ 1, \"a\", {} ]", writer.toString());
  }


  @Test
  public void writeSmallArray4() {
    generator.writeStartArray().write(1).write("a").writeStartArray().write(2).write(20).write(200).writeEnd().writeEnd().close();
    assertEquals(
        """
            [
              1,
              "a",
              [ 2, 20, 200 ]
            ]""", writer.toString()
    );
  }


  @Test
  public void writeSmallArray5() {
    generator.writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeStartArray()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .close();
    assertEquals(
        """
            [
              [
                [ [ [ [] ] ] ]
              ]
            ]""", writer.toString()
    );
  }


  @Test
  public void writeSmallObject1() {
    generator.writeStartObject().writeStartObject("a").write("b", 1).writeEnd().writeStartArray("c").write(2).writeEnd().writeEnd().close();
    assertEquals(
        """
            {
              "a": { "b": 1 },
              "c": [ 2 ]
            }""", writer.toString()
    );
  }


  @Test
  void writeValueHandlesException() throws IOException {
    CJBase value = mock(CJBase.class);
    doThrow(IOException.class).when(value).writeTo(any(Appendable.class));
    assertThrows(JsonIOException.class, () -> formatter.write(value));
  }


  @Test
  public void writeWithOverflow() {
    // the second number overflows the buffer
    generator.writeStartArray().write(12345).write(1234567890).writeEnd().close();
    assertEquals(
        """
            [
              12345,
              1234567890
            ]""", writer.toString()
    );
  }


  @Test
  public void writeWithOverflow2() {
    // the comma overflows the buffer
    generator.writeStartArray().write(12345678901L).write(1).writeEnd().close();
    assertEquals(
        """
            [
              12345678901,
              1
            ]""", writer.toString()
    );
  }


  @Test
  public void writeWithOverflow3() {
    // the comma overflows the buffer
    generator.writeStartArray()
        .write(1)
        .writeStartArray()
        .write(1)
        .writeStartArray()
        .write(1)
        .write(12345678901L)
        .write(1)
        .writeEnd()
        .writeEnd()
        .writeEnd()
        .close();
    assertEquals(
        """
            [
              1,
              [
                1,
                [
                  1,
                  12345678901,
                  1
                ]
              ]
            ]""", writer.toString()
    );
  }

}
