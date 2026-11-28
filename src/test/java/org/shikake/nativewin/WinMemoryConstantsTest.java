package org.shikake.nativewin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WinMemoryConstantsTest {
    @Test
    void readableProtectionRejectsGuardedAndNoAccessPages() {
        assertTrue(WinMemoryConstants.isReadableProtection(WinMemoryConstants.PAGE_READWRITE));
        assertTrue(WinMemoryConstants.isReadableProtection(WinMemoryConstants.PAGE_EXECUTE_READ));
        assertFalse(WinMemoryConstants.isReadableProtection(WinMemoryConstants.PAGE_NOACCESS));
        assertFalse(WinMemoryConstants.isReadableProtection(
                WinMemoryConstants.PAGE_READWRITE | WinMemoryConstants.PAGE_GUARD));
    }
}
