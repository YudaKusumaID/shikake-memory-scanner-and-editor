package org.shikake.memory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidateBufferTest {
    @Test
    void growsWithoutSeparatingAddressesFromValues() {
        CandidateBuffer buffer = new CandidateBuffer(2, 8);

        for (int index = 0; index < 8; index++) {
            assertTrue(buffer.add(0x1000L + index * 4L, index * 10));
        }

        assertEquals(8, buffer.size());
        for (int index = 0; index < 8; index++) {
            assertEquals(0x1000L + index * 4L, buffer.addressAt(index));
            assertEquals(index * 10, buffer.rawValueAt(index));
        }
        assertFalse(buffer.add(0x2000, 90));
    }

    @Test
    void rejectsInvalidIndexes() {
        CandidateBuffer buffer = new CandidateBuffer(1, 2);
        buffer.add(7, 11);

        assertThrows(IndexOutOfBoundsException.class, () -> buffer.addressAt(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.rawValueAt(1));
    }
}
