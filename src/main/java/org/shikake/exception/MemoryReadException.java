package org.shikake.exception;

public final class MemoryReadException extends ShikakeException {
    public MemoryReadException(String message, int nativeErrorCode) {
        super(message, nativeErrorCode);
    }
}
