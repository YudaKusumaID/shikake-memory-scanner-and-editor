package org.shikake.memory;

import com.sun.jna.Memory;
import org.shikake.datatype.ParsedValue;
import org.shikake.datatype.ValueType;
import org.shikake.exception.InvalidValueException;
import org.shikake.exception.MemoryReadException;
import org.shikake.exception.MemoryWriteException;
import org.shikake.exception.ProcessClosedException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class MemoryEditor {
    private static final int BUFFER_SIZE = 16;
    private final Memory buffer = new Memory(BUFFER_SIZE);

    public synchronized String readDisplayValue(
            ProcessMemorySession session,
            long address,
            ValueType valueType) throws ProcessClosedException, MemoryReadException {
        int width = valueType.byteWidth();
        int bytesRead = session.readInto(address, buffer, width);
        if (bytesRead != width) {
            if (!session.isAlive()) {
                throw new ProcessClosedException("Proses sudah berhenti. Pilih proses lain.");
            }
            throw new MemoryReadException(
                    "Alamat tidak dapat dibaca atau sudah tidak valid.",
                    session.lastError());
        }
        ByteBuffer bytes = buffer.getByteBuffer(0, width).order(ByteOrder.LITTLE_ENDIAN);
        return valueType.readDisplayValue(bytes, 0);
    }

    public synchronized String writeValue(
            ProcessMemorySession session,
            long address,
            ValueType valueType,
            String input) throws InvalidValueException, ProcessClosedException,
            MemoryWriteException, MemoryReadException {
        ParsedValue parsed = valueType.parse(input);
        byte[] encoded = valueType.encode(parsed);
        session.writeExact(address, encoded);

        int bytesRead = session.readInto(address, buffer, encoded.length);
        if (bytesRead != encoded.length) {
            throw new MemoryReadException(
                    "Nilai ditulis, tetapi verifikasi baca ulang gagal.",
                    session.lastError());
        }
        ByteBuffer bytes = buffer.getByteBuffer(0, encoded.length).order(ByteOrder.LITTLE_ENDIAN);
        if (!valueType.matches(bytes, 0, parsed)) {
            throw new MemoryWriteException("Nilai hasil baca tidak cocok dengan nilai yang ditulis.");
        }
        return valueType.readDisplayValue(bytes, 0);
    }
}
