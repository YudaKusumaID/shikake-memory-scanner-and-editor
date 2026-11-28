package org.shikake.datatype;

import org.shikake.exception.InvalidValueException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class Float32ValueType implements ValueType {
    @Override
    public String id() {
        return "float32";
    }

    @Override
    public String displayName() {
        return "Float32";
    }

    @Override
    public int byteWidth() {
        return Float.BYTES;
    }

    @Override
    public ParsedValue parse(String input) throws InvalidValueException {
        try {
            float parsed = Float.parseFloat(input.trim());
            if (!Float.isFinite(parsed)) {
                throw new NumberFormatException("Non-finite float");
            }
            return new ParsedValue.Float32Value(parsed);
        } catch (NullPointerException | NumberFormatException exception) {
            throw new InvalidValueException("Nilai Float32 tidak valid.");
        }
    }

    @Override
    public int readRawBits(ByteBuffer buffer, int offset) {
        return Float.floatToRawIntBits(buffer.getFloat(offset));
    }

    @Override
    public int rawBits(ParsedValue value) {
        if (!(value instanceof ParsedValue.Float32Value floating)) {
            throw new IllegalArgumentException("Parsed value bukan Float32.");
        }
        return Float.floatToRawIntBits(floating.value());
    }

    @Override
    public int compareRaw(int currentRaw, int previousRaw) {
        float current = Float.intBitsToFloat(currentRaw);
        float previous = Float.intBitsToFloat(previousRaw);
        if (Float.isNaN(current) || Float.isNaN(previous)) {
            return 0;
        }
        return Float.compare(current, previous);
    }

    @Override
    public String displayRaw(int rawValue) {
        return Float.toString(Float.intBitsToFloat(rawValue));
    }

    @Override
    public byte[] encode(ParsedValue value) {
        return ByteBuffer.allocate(Float.BYTES)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(rawBits(value))
                .array();
    }

    @Override
    public String toString() {
        return displayName();
    }
}
