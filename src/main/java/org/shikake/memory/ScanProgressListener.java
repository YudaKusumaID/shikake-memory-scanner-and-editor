package org.shikake.memory;

public interface ScanProgressListener {
    ScanProgressListener NONE = new ScanProgressListener() {
        @Override
        public void onProgress(int percent, long scannedBytes, long totalBytes) {
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    };

    void onProgress(int percent, long scannedBytes, long totalBytes);

    boolean isCancelled();
}
