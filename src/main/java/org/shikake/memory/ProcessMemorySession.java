package org.shikake.memory;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import org.shikake.domain.ProcessInfo;
import org.shikake.exception.MemoryReadException;
import org.shikake.exception.MemoryWriteException;
import org.shikake.exception.ProcessClosedException;
import org.shikake.exception.ProcessOpenException;
import org.shikake.nativewin.Kernel32Ex;
import org.shikake.nativewin.WinMemoryConstants;

import java.util.Objects;

public final class ProcessMemorySession implements AutoCloseable {
    private final Kernel32Ex kernel32;
    private final ProcessInfo process;
    private HANDLE handle;

    private ProcessMemorySession(Kernel32Ex kernel32, ProcessInfo process, HANDLE handle) {
        this.kernel32 = kernel32;
        this.process = process;
        this.handle = handle;
    }

    public static ProcessMemorySession open(ProcessInfo process) throws ProcessOpenException {
        Objects.requireNonNull(process, "process");
        Kernel32Ex kernel32 = Kernel32Ex.INSTANCE;
        HANDLE handle = kernel32.OpenProcess(
                WinMemoryConstants.REQUIRED_PROCESS_ACCESS,
                false,
                process.pid());
        if (isNull(handle)) {
            int error = kernel32.GetLastError();
            String message = error == WinMemoryConstants.ERROR_ACCESS_DENIED
                    ? "Access denied. Jalankan Shikake dengan level izin yang sama seperti proses target."
                    : "Proses tidak dapat dibuka.";
            throw new ProcessOpenException(message, error);
        }
        return new ProcessMemorySession(kernel32, process, handle);
    }

    public ProcessInfo process() {
        return process;
    }

    public int readInto(long address, Memory target, int byteCount) throws ProcessClosedException {
        ensureOpen();
        if (byteCount < 0 || byteCount > target.size()) {
            throw new IllegalArgumentException("Ukuran read melebihi buffer.");
        }
        IntByReference bytesRead = new IntByReference();
        kernel32.ReadProcessMemory(handle, new Pointer(address), target, byteCount, bytesRead);
        return Math.max(0, bytesRead.getValue());
    }

    public byte[] readExact(long address, int byteCount)
            throws ProcessClosedException, MemoryReadException {
        Memory memory = new Memory(byteCount);
        int bytesRead = readInto(address, memory, byteCount);
        if (bytesRead != byteCount) {
            int error = kernel32.GetLastError();
            if (!isAlive()) {
                throw new ProcessClosedException("Proses sudah berhenti. Pilih proses lain.");
            }
            throw new MemoryReadException("Alamat tidak dapat dibaca atau sudah tidak valid.", error);
        }
        return memory.getByteArray(0, byteCount);
    }

    public void writeExact(long address, byte[] bytes)
            throws ProcessClosedException, MemoryWriteException {
        ensureOpen();
        Memory source = new Memory(bytes.length);
        source.write(0, bytes, 0, bytes.length);
        IntByReference bytesWritten = new IntByReference();
        boolean success = kernel32.WriteProcessMemory(
                handle,
                new Pointer(address),
                source,
                bytes.length,
                bytesWritten);
        if (!success || bytesWritten.getValue() != bytes.length) {
            int error = kernel32.GetLastError();
            if (!isAlive()) {
                throw new ProcessClosedException("Proses sudah berhenti. Pilih proses lain.");
            }
            throw new MemoryWriteException("Windows menolak penulisan ke alamat tersebut.", error);
        }
    }

    public boolean isAlive() {
        if (isNull(handle)) {
            return false;
        }
        IntByReference exitCode = new IntByReference();
        return kernel32.GetExitCodeProcess(handle, exitCode)
                && exitCode.getValue() == WinMemoryConstants.STILL_ACTIVE;
    }

    public HANDLE nativeHandle() throws ProcessClosedException {
        ensureOpen();
        return handle;
    }

    public int lastError() {
        return kernel32.GetLastError();
    }

    @Override
    public void close() {
        if (!isNull(handle)) {
            kernel32.CloseHandle(handle);
            handle = null;
        }
    }

    private void ensureOpen() throws ProcessClosedException {
        if (isNull(handle)) {
            throw new ProcessClosedException("Sesi proses sudah ditutup.");
        }
    }

    private static boolean isNull(HANDLE value) {
        return value == null || value.getPointer() == null || Pointer.nativeValue(value.getPointer()) == 0;
    }
}
