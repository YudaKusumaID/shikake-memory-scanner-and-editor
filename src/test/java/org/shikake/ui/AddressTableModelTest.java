package org.shikake.ui;

import org.junit.jupiter.api.Test;
import org.shikake.datatype.Int32ValueType;
import org.shikake.domain.SavedAddress;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddressTableModelTest {
    @Test
    void descriptionAndFreezeAreEditableWithoutChangingTheAddress() {
        AddressTableModel model = new AddressTableModel();
        SavedAddress address = new SavedAddress("", 0x8439C0L, new Int32ValueType());
        model.addAddress(address);

        assertEquals(false, model.getValueAt(0, 0));
        assertEquals("Tanpa deskripsi", model.getValueAt(0, 1));
        assertTrue(model.isCellEditable(0, 0));
        assertTrue(model.isCellEditable(0, 1));
        assertFalse(model.isCellEditable(0, 2));

        model.setValueAt(true, 0, 0);
        assertFalse(address.frozen());

        address.updateValue("28");
        model.setValueAt(true, 0, 0);
        model.setValueAt("  Health  ", 0, 1);
        model.setValueAt("0xDEADBEEF", 0, 2);

        assertTrue(address.frozen());
        assertEquals("28", address.frozenValue());
        assertEquals("Health", model.getValueAt(0, 1));
        assertEquals("0x00000000008439C0", model.getValueAt(0, 2));

        address.updateAfterManualWrite("30");
        assertEquals("30", address.frozenValue());
    }
}
