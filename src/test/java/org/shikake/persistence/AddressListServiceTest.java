package org.shikake.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.shikake.datatype.Float32ValueType;
import org.shikake.datatype.Int32ValueType;
import org.shikake.domain.ProcessInfo;
import org.shikake.domain.SavedAddress;
import org.shikake.persistence.AddressListService.AddressListDocument;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AddressListServiceTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void roundTripPreservesAddressMetadataButDisablesFreeze() throws Exception {
        SavedAddress health = new SavedAddress("Health pemain", 0x1234ABCDL, new Int32ValueType());
        health.updateValue("30");
        health.setFrozen(true);
        SavedAddress speed = new SavedAddress("Kecepatan", 0xFFFF_FFFF_8123_4567L, new Float32ValueType());
        AddressListService service = new AddressListService();
        Path file = temporaryDirectory.resolve("demo.shikake");

        service.save(file, new ProcessInfo(42, "DemoTarget.exe"), List.of(health, speed));
        AddressListDocument loaded = service.load(file);

        assertEquals("DemoTarget.exe", loaded.sourceProcessName());
        assertEquals(2, loaded.addresses().size());
        assertEquals("Health pemain", loaded.addresses().get(0).description());
        assertEquals(0x1234ABCDL, loaded.addresses().get(0).address());
        assertEquals("int32", loaded.addresses().get(0).valueType().id());
        assertEquals(0xFFFF_FFFF_8123_4567L, loaded.addresses().get(1).address());
        assertEquals("float32", loaded.addresses().get(1).valueType().id());
        assertFalse(loaded.addresses().get(0).frozen());
        assertFalse(loaded.addresses().get(0).readable());
    }
}
