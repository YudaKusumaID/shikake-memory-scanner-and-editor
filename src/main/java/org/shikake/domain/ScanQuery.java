package org.shikake.domain;

import org.shikake.datatype.ParsedValue;
import org.shikake.datatype.ValueType;

import java.util.Objects;

public record ScanQuery(ValueType valueType, ScanMode mode, ParsedValue expectedValue) {
    public ScanQuery {
        Objects.requireNonNull(valueType, "valueType");
        Objects.requireNonNull(mode, "mode");
        if (mode.requiresInput()) {
            Objects.requireNonNull(expectedValue, "expectedValue");
        }
    }

    public static ScanQuery exact(ValueType valueType, ParsedValue expectedValue) {
        return new ScanQuery(valueType, ScanMode.EXACT_VALUE, expectedValue);
    }

    public static ScanQuery comparison(ValueType valueType, ScanMode mode) {
        if (mode.requiresInput()) {
            throw new IllegalArgumentException("Mode tersebut membutuhkan nilai input.");
        }
        return new ScanQuery(valueType, mode, null);
    }
}
