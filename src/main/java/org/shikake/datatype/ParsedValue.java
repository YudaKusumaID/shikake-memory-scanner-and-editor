package org.shikake.datatype;

public sealed interface ParsedValue permits ParsedValue.Int32Value, ParsedValue.Float32Value {
    record Int32Value(int value) implements ParsedValue {
    }

    record Float32Value(float value) implements ParsedValue {
    }
}
