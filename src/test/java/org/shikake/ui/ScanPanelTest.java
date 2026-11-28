package org.shikake.ui;

import org.junit.jupiter.api.Test;
import org.shikake.datatype.Int32ValueType;
import org.shikake.domain.ScanMode;
import org.shikake.domain.ScanStatus;

import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScanPanelTest {
    @Test
    void changingValueTypeStartsANewExactScanInsteadOfCorruptingNextScan() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ScanPanel panel = new ScanPanel();
            panel.setState(ScanStatus.READY, false);
            panel.setState(ScanStatus.HAS_RESULTS, true);
            panel.setResultValueType(new Int32ValueType());

            assertTrue(panel.valueTypeBox().isEnabled());
            assertTrue(panel.nextScanButton().isEnabled());

            panel.valueTypeBox().setSelectedIndex(1);

            assertEquals(ScanMode.EXACT_VALUE, panel.selectedScanMode());
            assertTrue(panel.firstScanButton().isEnabled());
            assertFalse(panel.nextScanButton().isEnabled());

            panel.valueTypeBox().setSelectedIndex(0);
            assertTrue(panel.nextScanButton().isEnabled());
        });
    }
}
