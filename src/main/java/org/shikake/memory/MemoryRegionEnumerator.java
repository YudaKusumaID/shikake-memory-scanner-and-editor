package org.shikake.memory;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.BaseTSD.SIZE_T;
import com.sun.jna.platform.win32.WinNT.MEMORY_BASIC_INFORMATION;
import org.shikake.exception.ProcessClosedException;
import org.shikake.nativewin.Kernel32Ex;
import org.shikake.nativewin.WinMemoryConstants;

import java.util.ArrayList;
import java.util.List;

public final class MemoryRegionEnumerator {
    private final Kernel32Ex kernel32;

    public MemoryRegionEnumerator() {
        this(Kernel32Ex.INSTANCE);
    }

    MemoryRegionEnumerator(Kernel32Ex kernel32) {
        this.kernel32 = kernel32;
    }

    public List<MemoryRegion> enumerate(ProcessMemorySession session) throws ProcessClosedException {
        List<MemoryRegion> regions = new ArrayList<>();
        MEMORY_BASIC_INFORMATION information = new MEMORY_BASIC_INFORMATION();
        long address = 0;

        while (true) {
            information.clear();
            SIZE_T result = kernel32.VirtualQueryEx(
                    session.nativeHandle(),
                    new Pointer(address),
                    information,
                    new SIZE_T(information.size()));
            if (result.longValue() == 0) {
                break;
            }
            information.read();

            long baseAddress = Pointer.nativeValue(information.baseAddress);
            long regionSize = information.regionSize.longValue();
            int state = information.state.intValue();
            int protection = information.protect.intValue();

            if (regionSize > 0
                    && state == WinMemoryConstants.MEM_COMMIT
                    && WinMemoryConstants.isReadableProtection(protection)) {
                regions.add(new MemoryRegion(baseAddress, regionSize, protection));
            }

            long nextAddress = baseAddress + regionSize;
            if (regionSize <= 0 || Long.compareUnsigned(nextAddress, address) <= 0) {
                break;
            }
            address = nextAddress;
        }
        return regions;
    }
}
