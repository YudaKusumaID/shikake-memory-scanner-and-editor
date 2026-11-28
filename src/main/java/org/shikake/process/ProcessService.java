package org.shikake.process;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Tlhelp32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import org.shikake.domain.ProcessInfo;
import org.shikake.exception.ShikakeException;
import org.shikake.nativewin.Kernel32Ex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ProcessService {
    private final Kernel32Ex kernel32;

    public ProcessService() {
        this(Kernel32Ex.INSTANCE);
    }

    ProcessService(Kernel32Ex kernel32) {
        this.kernel32 = kernel32;
    }

    public List<ProcessInfo> listProcesses() throws ShikakeException {
        HANDLE snapshot = kernel32.CreateToolhelp32Snapshot(
                Tlhelp32.TH32CS_SNAPPROCESS,
                new DWORD(0));
        if (isInvalid(snapshot)) {
            throw new ShikakeException("Daftar proses Windows tidak dapat dibaca.", kernel32.GetLastError());
        }

        List<ProcessInfo> processes = new ArrayList<>();
        try {
            Tlhelp32.PROCESSENTRY32 entry = new Tlhelp32.PROCESSENTRY32();
            if (kernel32.Process32First(snapshot, entry)) {
                do {
                    int pid = entry.th32ProcessID.intValue();
                    if (pid > 0) {
                        processes.add(new ProcessInfo(pid, Native.toString(entry.szExeFile)));
                    }
                } while (kernel32.Process32Next(snapshot, entry));
            }
        } finally {
            kernel32.CloseHandle(snapshot);
        }
        Collections.sort(processes);
        return List.copyOf(processes);
    }

    private static boolean isInvalid(HANDLE handle) {
        if (handle == null || handle.getPointer() == null) {
            return true;
        }
        return Pointer.nativeValue(handle.getPointer()) == Pointer.nativeValue(WinBase.INVALID_HANDLE_VALUE.getPointer());
    }
}
