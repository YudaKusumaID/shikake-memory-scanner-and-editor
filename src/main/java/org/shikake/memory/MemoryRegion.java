package org.shikake.memory;

public record MemoryRegion(long baseAddress, long size, int protection) {
    public MemoryRegion {
        if (size <= 0) {
            throw new IllegalArgumentException("Ukuran region harus positif.");
        }
    }

    public long endExclusive() {
        long end = baseAddress + size;
        return Long.compareUnsigned(end, baseAddress) > 0 ? end : Long.MAX_VALUE;
    }
}
