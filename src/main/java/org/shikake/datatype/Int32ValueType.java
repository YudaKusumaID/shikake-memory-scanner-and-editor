package org.shikake.datatype;

import org.shikake.exception.InvalidValueException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class Int32ValueType implements ValueType {
    @Override
    public String id() {
        return "int32";
    }

    @Override
    public String displayName() {
        return "Int32";
    }

    @Override
    public int byteWidth() {
        return Integer.BYTES;
    }

    @Override
    public ParsedValue parse(String input) throws InvalidValueException {
        try {
            return new ParsedValue.Int32Value(Integer.parseInt(input.trim()));
        } catch (NullPointerException | NumberFormatException exception) {
            throw new InvalidValueException("Nilai Int32 harus berada pada rentang -2147483648 sampai 2147483647.");
        }
    }

    @Override
    public int readRawBits(ByteBuffer buffer, int offset) {
        return buffer.getInt(offset);
    }

    @Override
    public int rawBits(ParsedValue value) {
        if (!(value instanceof ParsedValue.Int32Value integer)) {
            throw new IllegalArgumentException("Parsed value bukan Int32.");
        }
        return integer.value();
    }

    @Override
    public int compareRaw(int currentRaw, int previousRaw) {
        return Integer.compare(currentRaw, previousRaw);
    }

    @Override
    public String displayRaw(int rawValue) {
        return Integer.toString(rawValue);
    }

    @Override
    public byte[] encode(ParsedValue value) {
        return ByteBuffer.allocate(Integer.BYTES)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(rawBits(value))
                .array();
    }

    @Override
    public String toString() {
        return displayName();
    }
}
