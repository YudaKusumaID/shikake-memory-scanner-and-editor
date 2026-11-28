package org.shikake.exception;

public class ShikakeException extends Exception {
    private final Integer nativeErrorCode;

    public ShikakeException(String message) {
        this(message, null, null);
    }

    public ShikakeException(String message, Throwable cause) {
        this(message, null, cause);
    }

    public ShikakeException(String message, Integer nativeErrorCode) {
        this(message, nativeErrorCode, null);
    }

    public ShikakeException(String message, Integer nativeErrorCode, Throwable cause) {
        super(message, cause);
        this.nativeErrorCode = nativeErrorCode;
    }

    public Integer nativeErrorCode() {
        return nativeErrorCode;
    }

    public String detailedMessage() {
        return nativeErrorCode == null ? getMessage() : getMessage() + " (Windows error " + nativeErrorCode + ")";
    }
}
