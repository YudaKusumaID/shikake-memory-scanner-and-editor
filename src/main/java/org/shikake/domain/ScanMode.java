package org.shikake.domain;

import org.shikake.datatype.ParsedValue;
import org.shikake.datatype.ValueType;

public enum ScanMode {
    EXACT_VALUE("Exact Value", true) {
        @Override
        public boolean matches(ValueType type, int currentRaw, int previousRaw, ParsedValue expected) {
            return currentRaw == type.rawBits(expected);
        }
    },
    CHANGED("Changed", false) {
        @Override
        public boolean matches(ValueType type, int currentRaw, int previousRaw, ParsedValue expected) {
            return currentRaw != previousRaw;
        }
    },
    UNCHANGED("Unchanged", false) {
        @Override
        public boolean matches(ValueType type, int currentRaw, int previousRaw, ParsedValue expected) {
            return currentRaw == previousRaw;
        }
    },
    INCREASED("Increased", false) {
        @Override
        public boolean matches(ValueType type, int currentRaw, int previousRaw, ParsedValue expected) {
            return type.compareRaw(currentRaw, previousRaw) > 0;
        }
    },
    DECREASED("Decreased", false) {
        @Override
        public boolean matches(ValueType type, int currentRaw, int previousRaw, ParsedValue expected) {
            return type.compareRaw(currentRaw, previousRaw) < 0;
        }
    };

    private final String displayName;
    private final boolean requiresInput;

    ScanMode(String displayName, boolean requiresInput) {
        this.displayName = displayName;
        this.requiresInput = requiresInput;
    }

    public boolean requiresInput() {
        return requiresInput;
    }

    public abstract boolean matches(
            ValueType type,
            int currentRaw,
            int previousRaw,
            ParsedValue expected);

    @Override
    public String toString() {
        return displayName;
    }
}
