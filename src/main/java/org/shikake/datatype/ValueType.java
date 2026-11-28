package org.shikake.datatype;

import org.shikake.exception.InvalidValueException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public interface ValueType {
    String id();

    String displayName();

    int byteWidth();

    ParsedValue parse(String input) throws InvalidValueException;

    int readRawBits(ByteBuffer buffer, int offset);

    int rawBits(ParsedValue value);

    int compareRaw(int currentRaw, int previousRaw);

    String displayRaw(int rawValue);

    byte[] encode(ParsedValue value);

    default boolean matches(ByteBuffer buffer, int offset, ParsedValue expected) {
        return readRawBits(buffer, offset) == rawBits(expected);
    }

    default String readDisplayValue(ByteBuffer buffer, int offset) {
        return displayRaw(readRawBits(buffer, offset));
    }

    default ByteBuffer littleEndian(byte[] bytes) {
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
    }
}
