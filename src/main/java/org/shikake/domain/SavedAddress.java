package org.shikake.domain;

import org.shikake.datatype.ValueType;

import java.util.Objects;

public final class SavedAddress {
    private String description;
    private final long address;
    private final ValueType valueType;
    private String lastKnownValue = "Belum dibaca";
    private boolean readable;
    private boolean frozen;
    private String frozenValue;

    public SavedAddress(String description, long address, ValueType valueType) {
        this.description = normalizeDescription(description);
        this.address = address;
        this.valueType = Objects.requireNonNull(valueType, "valueType");
    }

    public synchronized String description() {
        return description;
    }

    public synchronized void setDescription(String description) {
        this.description = normalizeDescription(description);
    }

    public long address() {
        return address;
    }

    public ValueType valueType() {
        return valueType;
    }

    public synchronized String lastKnownValue() {
        return lastKnownValue;
    }

    public synchronized boolean readable() {
        return readable;
    }

    public synchronized boolean frozen() {
        return frozen;
    }

    public synchronized String frozenValue() {
        return frozenValue;
    }

    public synchronized void setFrozen(boolean requested) {
        frozen = requested && readable;
        frozenValue = frozen ? lastKnownValue : null;
    }

    public synchronized void updateValue(String value) {
        lastKnownValue = Objects.requireNonNull(value, "value");
        readable = true;
    }

    public synchronized void updateAfterManualWrite(String value) {
        updateValue(value);
        if (frozen) {
            frozenValue = value;
        }
    }

    public synchronized void markUnreadable() {
        lastKnownValue = "Tidak dapat dibaca";
        readable = false;
        frozen = false;
        frozenValue = null;
    }

    private static String normalizeDescription(String value) {
        String normalized = value == null ? "" : value.trim();
        return normalized.isEmpty() ? "Tanpa deskripsi" : normalized;
    }
}
