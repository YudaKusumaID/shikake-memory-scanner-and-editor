package org.shikake.domain;

import org.junit.jupiter.api.Test;
import org.shikake.datatype.Float32ValueType;
import org.shikake.datatype.Int32ValueType;
import org.shikake.exception.InvalidValueException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScanModeTest {
    private final Int32ValueType int32 = new Int32ValueType();

    @Test
    void comparesCurrentInt32WithItsPreviousSnapshot() throws InvalidValueException {
        assertTrue(ScanMode.EXACT_VALUE.matches(int32, 25, 10, int32.parse("25")));
        assertTrue(ScanMode.CHANGED.matches(int32, 25, 10, null));
        assertFalse(ScanMode.CHANGED.matches(int32, 25, 25, null));
        assertTrue(ScanMode.UNCHANGED.matches(int32, 25, 25, null));
        assertTrue(ScanMode.INCREASED.matches(int32, 25, 10, null));
        assertTrue(ScanMode.DECREASED.matches(int32, -5, 10, null));
    }

    @Test
    void floatComparisonUsesNumericOrderAndDoesNotOrderNan() {
        Float32ValueType float32 = new Float32ValueType();
        int one = Float.floatToRawIntBits(1.0f);
        int two = Float.floatToRawIntBits(2.0f);
        int nan = Float.floatToRawIntBits(Float.NaN);

        assertTrue(ScanMode.INCREASED.matches(float32, two, one, null));
        assertTrue(ScanMode.DECREASED.matches(float32, one, two, null));
        assertFalse(ScanMode.INCREASED.matches(float32, nan, one, null));
        assertTrue(ScanMode.CHANGED.matches(float32, nan, one, null));
    }
}
