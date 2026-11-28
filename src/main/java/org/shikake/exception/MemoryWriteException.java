package org.shikake.exception;

public final class MemoryWriteException extends ShikakeException {
    public MemoryWriteException(String message, int nativeErrorCode) {
        super(message, nativeErrorCode);
    }

    public MemoryWriteException(String message) {
        super(message);
    }
}
