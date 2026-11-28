package org.shikake.memory;

import java.util.Arrays;

public final class CandidateBuffer {
    public static final int DEFAULT_MAX_SIZE = 2_000_000;

    private final int maxSize;
    private long[] addresses;
    private int[] rawValues;
    private int size;

    public CandidateBuffer() {
        this(1_024, DEFAULT_MAX_SIZE);
    }

    public CandidateBuffer(int initialCapacity, int maxSize) {
        if (initialCapacity < 1 || maxSize < initialCapacity) {
            throw new IllegalArgumentException("Kapasitas candidate buffer tidak valid.");
        }
        addresses = new long[initialCapacity];
        rawValues = new int[initialCapacity];
        this.maxSize = maxSize;
    }

    public boolean add(long address, int rawValue) {
        if (size == maxSize) {
            return false;
        }
        if (size == addresses.length) {
            int nextCapacity = Math.min(maxSize, Math.max(size + 1, size + (size >> 1)));
            addresses = Arrays.copyOf(addresses, nextCapacity);
            rawValues = Arrays.copyOf(rawValues, nextCapacity);
        }
        addresses[size] = address;
        rawValues[size] = rawValue;
        size++;
        return true;
    }

    public long addressAt(int index) {
        checkIndex(index);
        return addresses[index];
    }

    public int rawValueAt(int index) {
        checkIndex(index);
        return rawValues[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(index);
        }
    }
}
