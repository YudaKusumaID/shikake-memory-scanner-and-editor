package org.shikake.exception;

public final class ScanCancelledException extends ShikakeException {
    public ScanCancelledException() {
        super("Pemindaian dibatalkan.");
    }
}
