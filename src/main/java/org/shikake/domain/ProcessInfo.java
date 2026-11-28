package org.shikake.domain;

import java.util.Objects;

public record ProcessInfo(int pid, String name) implements Comparable<ProcessInfo> {
    public ProcessInfo {
        if (pid <= 0) {
            throw new IllegalArgumentException("PID harus positif.");
        }
        name = Objects.requireNonNullElse(name, "Unknown process").trim();
        if (name.isEmpty()) {
            name = "Unknown process";
        }
    }

    @Override
    public int compareTo(ProcessInfo other) {
        int byName = name.compareToIgnoreCase(other.name);
        return byName != 0 ? byName : Integer.compareUnsigned(pid, other.pid);
    }

    @Override
    public String toString() {
        return name + " - PID " + Integer.toUnsignedString(pid);
    }
}
