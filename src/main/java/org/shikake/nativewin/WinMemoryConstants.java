package org.shikake.nativewin;

public final class WinMemoryConstants {
    public static final int PROCESS_VM_OPERATION = 0x0008;
    public static final int PROCESS_VM_READ = 0x0010;
    public static final int PROCESS_VM_WRITE = 0x0020;
    public static final int PROCESS_QUERY_INFORMATION = 0x0400;

    public static final int REQUIRED_PROCESS_ACCESS = PROCESS_QUERY_INFORMATION
            | PROCESS_VM_READ
            | PROCESS_VM_WRITE
            | PROCESS_VM_OPERATION;

    public static final int MEM_COMMIT = 0x1000;
    public static final int PAGE_NOACCESS = 0x01;
    public static final int PAGE_READONLY = 0x02;
    public static final int PAGE_READWRITE = 0x04;
    public static final int PAGE_WRITECOPY = 0x08;
    public static final int PAGE_EXECUTE_READ = 0x20;
    public static final int PAGE_EXECUTE_READWRITE = 0x40;
    public static final int PAGE_EXECUTE_WRITECOPY = 0x80;
    public static final int PAGE_GUARD = 0x100;

    public static final int STILL_ACTIVE = 259;
    public static final int ERROR_ACCESS_DENIED = 5;

    private WinMemoryConstants() {
    }

    public static boolean isReadableProtection(int protection) {
        if ((protection & PAGE_GUARD) != 0 || (protection & 0xFF) == PAGE_NOACCESS) {
            return false;
        }
        int baseProtection = protection & 0xFF;
        return baseProtection == PAGE_READONLY
                || baseProtection == PAGE_READWRITE
                || baseProtection == PAGE_WRITECOPY
                || baseProtection == PAGE_EXECUTE_READ
                || baseProtection == PAGE_EXECUTE_READWRITE
                || baseProtection == PAGE_EXECUTE_WRITECOPY;
    }
}
