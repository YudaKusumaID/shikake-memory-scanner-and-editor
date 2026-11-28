package org.shikake.memory;

import org.junit.jupiter.api.Test;
import org.shikake.datatype.Int32ValueType;
import org.shikake.domain.ScanQuery;
import org.shikake.exception.InvalidValueException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemoryScannerBufferTest {
    private final Int32ValueType int32 = new Int32ValueType();

    @Test
    void collectsAlignedMatchesAndTheirValueSnapshots() throws InvalidValueException {
        ByteBuffer bytes = ByteBuffer.allocate(18).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(0, 734_521);
        bytes.putInt(4, 10);
        bytes.putInt(8, 734_521);
        bytes.putInt(12, 20);
        bytes.put(17, (byte) 1);
        ScanQuery query = ScanQuery.exact(int32, int32.parse("734521"));
        CandidateBuffer output = new CandidateBuffer(2, 8);

        assertTrue(MemoryScanner.collectMatches(bytes, 0x1000, query, output));
        assertEquals(2, output.size());
        assertEquals(0x1000, output.addressAt(0));
        assertEquals(734_521, output.rawValueAt(0));
        assertEquals(0x1008, output.addressAt(1));
        assertEquals(734_521, output.rawValueAt(1));
    }

    @Test
    void reportsWhenCandidateLimitIsReached() throws InvalidValueException {
        ByteBuffer bytes = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(0, 7);
        bytes.putInt(4, 7);
        bytes.putInt(8, 7);
        ScanQuery query = ScanQuery.exact(int32, int32.parse("7"));
        CandidateBuffer output = new CandidateBuffer(1, 1);

        assertFalse(MemoryScanner.collectMatches(bytes, 0, query, output));
        assertEquals(1, output.size());
    }

    @Test
    void alignedScanIgnoresUnalignedOccurrence() throws InvalidValueException {
        ByteBuffer bytes = ByteBuffer.allocate(9).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(1, 734_521);
        ScanQuery query = ScanQuery.exact(int32, int32.parse("734521"));
        CandidateBuffer output = new CandidateBuffer(1, 4);

        assertTrue(MemoryScanner.collectMatches(bytes, 0x2000, query, output));
        assertEquals(0, output.size());
    }
}
