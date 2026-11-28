package org.shikake.domain;

import org.shikake.datatype.ValueType;
import org.shikake.memory.CandidateBuffer;

import java.time.Instant;
import java.util.Objects;

public record ScanResults(
        int processId,
        ValueType valueType,
        CandidateBuffer candidates,
        Instant createdAt,
        boolean truncated) {

    public ScanResults {
        Objects.requireNonNull(valueType, "valueType");
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public int size() {
        return candidates.size();
    }

    public long addressAt(int index) {
        return candidates.addressAt(index);
    }

    public int rawValueAt(int index) {
        return candidates.rawValueAt(index);
    }

    public String displayValueAt(int index) {
        return valueType.displayRaw(rawValueAt(index));
    }
}
