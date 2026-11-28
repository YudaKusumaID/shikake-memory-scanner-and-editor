package org.shikake.controller;

import org.shikake.domain.ScanResults;
import org.shikake.domain.ScanStatus;
import org.shikake.exception.ShikakeException;

public interface ScanControllerListener {
    void onStateChanged(ScanStatus state);

    void onProgress(int percent, long current, long total);

    void onResults(ScanResults results);

    void onError(ShikakeException exception);
}
