package org.shikake.exception;

public final class ProcessOpenException extends ShikakeException {
    public ProcessOpenException(String message, int nativeErrorCode) {
        super(message, nativeErrorCode);
    }
}
