package com.pippsford.json.jackson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pippsford.json.CJArray;
import com.pippsford.json.CJObject;
import com.pippsford.json.Canonical;
import com.pippsford.json.primitive.CJFalse;
import com.pippsford.json.primitive.CJNull;
import com.pippsford.json.primitive.CJString;
import com.pippsford.json.primitive.CJTrue;
import com.pippsford.json.primitive.numbers.CJBigDecimal;
import com.pippsford.json.primitive.numbers.CJBigInteger;
import com.pippsford.json.primitive.numbers.CJInt;
import com.pippsford.json.primitive.numbers.CJLong;
import com.pippsford.json.primitive.numbers.CJNumber;
import jakarta.json.JsonValue;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every kind of JSON value must survive a trip through Jackson and come back as the same Canonical type. A plain mapper writes ordinary JSON. A mapper using the
 * {@link CanonicalFactory} writes the canonical form, which for decimals uses an exponent.
 */
public class ValueRoundTripTest {

  private static final ObjectMapper CANONICAL = new ObjectMapper(new CanonicalFactory()).registerModule(new JsonModule());

  private static final ObjectMapper PLAIN = new ObjectMapper().registerModule(new JsonModule());


  private static CJArray array(Object... values) {
    return CJArray.asArray(List.of(values));
  }


  /**
   * Each case is the value, the exact type expected on the way back, and the expected plain and canonical text. A JSON null cannot be read back as a bare
   * value, because by Jackson convention that is a Java null. It is preserved when it is inside an array or an object.
   */
  static Stream<Arguments> cases() {
    CJObject object = new CJObject();
    object.put("b", 2);
    object.put("a", CJTrue.TRUE);

    return Stream.of(
        of(CJNull.NULL, CJNull.class, "null", "null"),
        of(CJTrue.TRUE, CJTrue.class, "true", "true"),
        of(CJFalse.FALSE, CJFalse.class, "false", "false"),
        of(CJString.create("a\"b"), CJString.class, "\"a\\\"b\"", "\"a\\\"b\""),

        // Integers that fit in an int
        of(CJNumber.create(0), CJInt.class, "0", "0"),
        of(CJNumber.create(-7), CJInt.class, "-7", "-7"),
        of(CJNumber.create(Integer.MAX_VALUE), CJInt.class, "2147483647", "2147483647"),
        of(CJNumber.create(Integer.MIN_VALUE), CJInt.class, "-2147483648", "-2147483648"),

        // Integers that fit in a long
        of(CJNumber.create(1L << 40), CJLong.class, "1099511627776", "1099511627776"),
        of(CJNumber.create(Long.MAX_VALUE), CJLong.class, "9223372036854775807", "9223372036854775807"),
        of(CJNumber.create(Long.MIN_VALUE), CJLong.class, "-9223372036854775808", "-9223372036854775808"),

        // Integers too large for a long
        of(CJNumber.cast(new BigInteger("123456789012345678901234567890")), CJBigInteger.class,
            "123456789012345678901234567890", "123456789012345678901234567890"),
        of(CJNumber.cast(new BigInteger("-123456789012345678901234567890")), CJBigInteger.class,
            "-123456789012345678901234567890", "-123456789012345678901234567890"),

        // A big integer with so many trailing zeros that it is held as a decimal
        of(CJNumber.cast(BigInteger.TEN.pow(40)), CJBigDecimal.class, "1E+40", "1.0E40"),

        // Decimals. The canonical form always has an exponent, with trailing zeros removed.
        of(CJNumber.cast(new BigDecimal("1.5")), CJBigDecimal.class, "1.5", "1.5E0"),
        of(CJNumber.cast(new BigDecimal("1.50")), CJBigDecimal.class, "1.5", "1.5E0"),
        of(CJNumber.cast(new BigDecimal("-0.001")), CJBigDecimal.class, "-0.001", "-1.0E-3"),
        of(CJNumber.cast(new BigDecimal("0.1")), CJBigDecimal.class, "0.1", "1.0E-1"),
        of(CJNumber.cast(new BigDecimal("1E+40")), CJBigDecimal.class, "1E+40", "1.0E40"),
        of(CJNumber.cast(new BigDecimal("1.25E-40")), CJBigDecimal.class, "1.25E-40", "1.25E-40"),
        of(CJNumber.cast(new BigDecimal("3.141592653589793238462643383279")), CJBigDecimal.class,
            "3.141592653589793238462643383279", "3.141592653589793238462643383279E0"),
        of(CJNumber.cast(2.5d), CJBigDecimal.class, "2.5", "2.5E0"),

        // Structures. The keys of an object are always in canonical order.
        of(new CJArray(), CJArray.class, "[]", "[]"),
        of(new CJObject(), CJObject.class, "{}", "{}"),
        of(array(1, "x", CJNull.NULL), CJArray.class, "[1,\"x\",null]", "[1,\"x\",null]"),
        of(object, CJObject.class, "{\"a\":true,\"b\":2}", "{\"a\":true,\"b\":2}")
    );
  }


  private static Arguments of(Canonical value, Class<?> type, String plain, String canonical) {
    return Arguments.of(value, type, plain, canonical);
  }


  @ParameterizedTest(name = "{0} as canonical")
  @MethodSource("cases")
  public void canonicalRoundTrip(Canonical value, Class<?> type, String plain, String canonical) throws Exception {
    assertEquals(canonical, CANONICAL.writeValueAsString(value));
    if (type != CJNull.class) {
      JsonValue back = CANONICAL.readValue(canonical, JsonValue.class);
      assertSame(type, back.getClass());
      assertEquals(value, back);
    }
  }


  @ParameterizedTest(name = "{0} inside a structure")
  @MethodSource("cases")
  public void insideStructures(Canonical value, Class<?> type, String plain, String canonical) throws Exception {
    CJObject holder = new CJObject();
    holder.put("v", value);
    holder.put("list", array(value, value));

    for (ObjectMapper mapper : List.of(PLAIN, CANONICAL)) {
      CJObject back = mapper.readValue(mapper.writeValueAsString(holder), CJObject.class);
      assertEquals(holder, back);
      assertSame(type, back.get("v").getClass());
      assertSame(type, back.getJsonArray("list").get(1).getClass());
    }
  }


  @ParameterizedTest(name = "{0} as plain")
  @MethodSource("cases")
  public void plainRoundTrip(Canonical value, Class<?> type, String plain, String canonical) throws Exception {
    assertEquals(plain, PLAIN.writeValueAsString(value));
    if (type != CJNull.class) {
      JsonValue back = PLAIN.readValue(plain, JsonValue.class);
      assertSame(type, back.getClass());
      assertEquals(value, back);
    }
  }


  @Test
  public void structuresReadAsConcreteTypes() throws Exception {
    CJObject object = new CJObject();
    object.put("k", array(1, 2L, CJNull.NULL));
    assertEquals(object, PLAIN.readValue(PLAIN.writeValueAsString(object), CJObject.class));
    assertEquals(object.get("k"), PLAIN.readValue("[1,2,null]", CJArray.class));
  }

}
