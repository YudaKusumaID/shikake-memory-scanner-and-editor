package org.shikake.datatype;

import org.junit.jupiter.api.Test;
import org.shikake.exception.InvalidValueException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueTypeTest {
    private final Int32ValueType int32 = new Int32ValueType();
    private final Float32ValueType float32 = new Float32ValueType();

    @Test
    void int32ParsesItsFullRange() throws InvalidValueException {
        assertEquals(Integer.MIN_VALUE, ((ParsedValue.Int32Value) int32.parse("-2147483648")).value());
        assertEquals(Integer.MAX_VALUE, ((ParsedValue.Int32Value) int32.parse("2147483647")).value());
    }

    @Test
    void int32RejectsValuesOutsideItsRange() {
        assertThrows(InvalidValueException.class, () -> int32.parse("2147483648"));
        assertThrows(InvalidValueException.class, () -> int32.parse("not-a-number"));
    }

    @Test
    void int32UsesLittleEndianEncoding() {
        byte[] encoded = int32.encode(new ParsedValue.Int32Value(0x01020304));
        assertArrayEquals(new byte[]{0x04, 0x03, 0x02, 0x01}, encoded);
        assertEquals("16909060", int32.readDisplayValue(int32.littleEndian(encoded), 0));
    }

    @Test
    void float32UsesLittleEndianEncodingAndExactBits() throws InvalidValueException {
        ParsedValue parsed = float32.parse("7345.25");
        byte[] encoded = float32.encode(parsed);
        ByteBuffer bytes = ByteBuffer.wrap(encoded).order(ByteOrder.LITTLE_ENDIAN);

        assertTrue(float32.matches(bytes, 0, parsed));
        assertEquals("7345.25", float32.readDisplayValue(bytes, 0));

        float adjacent = Math.nextUp(7345.25f);
        assertFalse(float32.matches(bytes, 0, new ParsedValue.Float32Value(adjacent)));
    }

    @Test
    void float32RejectsNonFiniteValues() {
        assertThrows(InvalidValueException.class, () -> float32.parse("NaN"));
        assertThrows(InvalidValueException.class, () -> float32.parse("Infinity"));
    }
}
