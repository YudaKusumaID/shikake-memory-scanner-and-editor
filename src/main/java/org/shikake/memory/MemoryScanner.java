package org.shikake.memory;

import com.sun.jna.Memory;
import org.shikake.domain.ScanQuery;
import org.shikake.domain.ScanResults;
import org.shikake.domain.ScanMode;
import org.shikake.exception.ProcessClosedException;
import org.shikake.exception.ScanCancelledException;
import org.shikake.exception.ShikakeException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Instant;
import java.util.List;

public final class MemoryScanner {
    static final int READ_BLOCK_SIZE = 1024 * 1024;

    private final MemoryRegionEnumerator regionEnumerator;

    public MemoryScanner() {
        this(new MemoryRegionEnumerator());
    }

    MemoryScanner(MemoryRegionEnumerator regionEnumerator) {
        this.regionEnumerator = regionEnumerator;
    }

    public ScanResults firstScan(
            ProcessMemorySession session,
            ScanQuery query,
            ScanProgressListener listener) throws ShikakeException {
        if (query.mode() != ScanMode.EXACT_VALUE) {
            throw new IllegalArgumentException("First Scan harus menggunakan Exact Value.");
        }
        List<MemoryRegion> regions = regionEnumerator.enumerate(session);
        long totalBytes = totalRegionBytes(regions);
        long scannedBytes = 0;
        CandidateBuffer matches = new CandidateBuffer();
        Memory nativeBuffer = new Memory(READ_BLOCK_SIZE);
        boolean truncated = false;

        scan:
        for (MemoryRegion region : regions) {
            long regionOffset = 0;
            while (regionOffset < region.size()) {
                checkCancelled(listener);
                int requested = (int) Math.min(READ_BLOCK_SIZE, region.size() - regionOffset);
                long blockAddress = region.baseAddress() + regionOffset;
                int bytesRead = session.readInto(blockAddress, nativeBuffer, requested);
                if (bytesRead >= query.valueType().byteWidth()) {
                    ByteBuffer bytes = nativeBuffer.getByteBuffer(0, bytesRead)
                            .order(ByteOrder.LITTLE_ENDIAN);
                    if (!collectMatches(bytes, blockAddress, query, matches)) {
                        truncated = true;
                        break scan;
                    }
                } else if (!session.isAlive()) {
                    throw new ProcessClosedException("Proses sudah berhenti. Pilih proses lain.");
                }
                regionOffset += requested;
                scannedBytes = saturatedAdd(scannedBytes, requested);
                reportProgress(listener, scannedBytes, totalBytes);
            }
        }

        reportProgress(listener, truncated ? scannedBytes : totalBytes, totalBytes);
        return new ScanResults(
                session.process().pid(),
                query.valueType(),
                matches,
                Instant.now(),
                truncated);
    }

    public ScanResults nextScan(
            ProcessMemorySession session,
            ScanResults previous,
            ScanQuery query,
            ScanProgressListener listener) throws ShikakeException {
        if (previous.processId() != session.process().pid()) {
            throw new IllegalArgumentException("Hasil scan berasal dari proses lain.");
        }
        if (!previous.valueType().getClass().equals(query.valueType().getClass())) {
            throw new IllegalArgumentException("Tipe data tidak boleh berubah saat Next Scan.");
        }

        CandidateBuffer matches = new CandidateBuffer();
        int width = query.valueType().byteWidth();
        Memory nativeBuffer = new Memory(width);
        int candidateCount = previous.size();

        for (int index = 0; index < candidateCount; index++) {
            checkCancelled(listener);
            long address = previous.addressAt(index);
            int bytesRead = session.readInto(address, nativeBuffer, width);
            if (bytesRead == width) {
                ByteBuffer bytes = nativeBuffer.getByteBuffer(0, width)
                        .order(ByteOrder.LITTLE_ENDIAN);
                int currentRaw = query.valueType().readRawBits(bytes, 0);
                int previousRaw = previous.rawValueAt(index);
                if (query.mode().matches(query.valueType(), currentRaw, previousRaw, query.expectedValue())) {
                    matches.add(address, currentRaw);
                }
            } else if (!session.isAlive()) {
                throw new ProcessClosedException("Proses sudah berhenti. Pilih proses lain.");
            }
            if ((index & 0xFF) == 0 || index + 1 == candidateCount) {
                listener.onProgress(percent(index + 1L, candidateCount), index + 1L, candidateCount);
            }
        }

        return new ScanResults(
                session.process().pid(),
                query.valueType(),
                matches,
                Instant.now(),
                false);
    }

    static boolean collectMatches(
            ByteBuffer bytes,
            long baseAddress,
            ScanQuery query,
            CandidateBuffer output) {
        int width = query.valueType().byteWidth();
        int lastOffset = bytes.limit() - width;
        for (int offset = 0; offset <= lastOffset; offset += width) {
            int currentRaw = query.valueType().readRawBits(bytes, offset);
            if (query.mode().matches(query.valueType(), currentRaw, currentRaw, query.expectedValue())
                    && !output.add(baseAddress + offset, currentRaw)) {
                return false;
            }
        }
        return true;
    }

    private static void checkCancelled(ScanProgressListener listener) throws ScanCancelledException {
        if (listener.isCancelled()) {
            throw new ScanCancelledException();
        }
    }

    private static void reportProgress(ScanProgressListener listener, long scanned, long total) {
        listener.onProgress(percent(scanned, total), scanned, total);
    }

    private static int percent(long current, long total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.min(100, (current * 100.0) / total);
    }

    private static long totalRegionBytes(List<MemoryRegion> regions) {
        long total = 0;
        for (MemoryRegion region : regions) {
            total = saturatedAdd(total, region.size());
        }
        return total;
    }

    private static long saturatedAdd(long left, long right) {
        if (right > 0 && left > Long.MAX_VALUE - right) {
            return Long.MAX_VALUE;
        }
        return left + right;
    }
}
