package org.shikake.controller;

import org.shikake.datatype.ValueType;
import org.shikake.domain.ProcessInfo;
import org.shikake.domain.ScanQuery;
import org.shikake.domain.ScanResults;
import org.shikake.domain.ScanStatus;
import org.shikake.exception.MemoryReadException;
import org.shikake.exception.MemoryWriteException;
import org.shikake.exception.ProcessClosedException;
import org.shikake.exception.ProcessOpenException;
import org.shikake.exception.ScanCancelledException;
import org.shikake.exception.ShikakeException;
import org.shikake.memory.MemoryEditor;
import org.shikake.memory.MemoryScanner;
import org.shikake.memory.ProcessMemorySession;
import org.shikake.memory.ScanProgressListener;

import javax.swing.SwingUtilities;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ScanController implements AutoCloseable {
    private final MemoryScanner scanner;
    private final MemoryEditor editor;
    private final ScanControllerListener listener;
    private final ExecutorService executor;

    private volatile ProcessMemorySession session;
    private volatile ScanResults results;
    private volatile ScanStatus state = ScanStatus.NO_PROCESS;
    private volatile AtomicBoolean cancellation = new AtomicBoolean();
    private long generation;

    public ScanController(ScanControllerListener listener) {
        this(new MemoryScanner(), new MemoryEditor(), listener);
    }

    ScanController(MemoryScanner scanner, MemoryEditor editor, ScanControllerListener listener) {
        this.scanner = scanner;
        this.editor = editor;
        this.listener = Objects.requireNonNull(listener, "listener");
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, "shikake-memory-scan");
            thread.setDaemon(true);
            return thread;
        };
        this.executor = Executors.newSingleThreadExecutor(factory);
    }

    public synchronized void selectProcess(ProcessInfo process) throws ProcessOpenException {
        ProcessMemorySession replacement = ProcessMemorySession.open(process);
        generation++;
        cancellation.set(true);
        closeSession();
        session = replacement;
        results = null;
        cancellation = new AtomicBoolean();
        setState(ScanStatus.READY);
    }

    public synchronized void startFirstScan(ScanQuery query) {
        requireReadyForScan();
        ProcessMemorySession activeSession = session;
        long taskGeneration = ++generation;
        AtomicBoolean taskCancellation = new AtomicBoolean();
        cancellation = taskCancellation;
        results = null;
        setState(ScanStatus.SCANNING);
        executor.execute(() -> executeScan(
                taskGeneration,
                taskCancellation,
                activeSession,
                query,
                null));
    }

    public synchronized void startNextScan(ScanQuery query) {
        requireReadyForScan();
        if (results == null) {
            throw new IllegalStateException("First Scan belum dijalankan.");
        }
        ProcessMemorySession activeSession = session;
        ScanResults previous = results;
        long taskGeneration = ++generation;
        AtomicBoolean taskCancellation = new AtomicBoolean();
        cancellation = taskCancellation;
        setState(ScanStatus.SCANNING);
        executor.execute(() -> executeScan(
                taskGeneration,
                taskCancellation,
                activeSession,
                query,
                previous));
    }

    public void cancelScan() {
        cancellation.set(true);
    }

    public String readValue(long address, ValueType valueType)
            throws ProcessClosedException, MemoryReadException {
        ProcessMemorySession active = requireSession();
        return editor.readDisplayValue(active, address, valueType);
    }

    public String writeValue(long address, ValueType valueType, String input)
            throws ShikakeException {
        ProcessMemorySession active = requireSession();
        return editor.writeValue(active, address, valueType, input);
    }

    public ScanStatus state() {
        return state;
    }

    public ScanResults results() {
        return results;
    }

    public ProcessInfo selectedProcess() {
        ProcessMemorySession active = session;
        return active == null ? null : active.process();
    }

    public boolean isProcessAlive() {
        ProcessMemorySession active = session;
        return active != null && active.isAlive();
    }
    public synchronized void clearProcess() {
        generation++;
        cancellation.set(true);
        closeSession();
        results = null;
        setState(ScanStatus.NO_PROCESS);
    }


    @Override
    public synchronized void close() {
        generation++;
        cancellation.set(true);
        executor.shutdownNow();
        closeSession();
        results = null;
        setState(ScanStatus.NO_PROCESS);
    }

    private void executeScan(
            long taskGeneration,
            AtomicBoolean taskCancellation,
            ProcessMemorySession activeSession,
            ScanQuery query,
            ScanResults previous) {
        ScanProgressListener progress = new ScanProgressListener() {
            @Override
            public void onProgress(int percent, long current, long total) {
                if (isCurrent(taskGeneration)) {
                    onEdt(() -> listener.onProgress(percent, current, total));
                }
            }

            @Override
            public boolean isCancelled() {
                return taskCancellation.get() || !isCurrent(taskGeneration);
            }
        };

        try {
            ScanResults completed = previous == null
                    ? scanner.firstScan(activeSession, query, progress)
                    : scanner.nextScan(activeSession, previous, query, progress);
            synchronized (this) {
                if (!isCurrent(taskGeneration)) {
                    return;
                }
                results = completed;
                setState(ScanStatus.HAS_RESULTS);
            }
            onEdt(() -> listener.onResults(completed));
        } catch (ScanCancelledException exception) {
            if (isCurrent(taskGeneration)) {
                setState(ScanStatus.CANCELLED);
            }
        } catch (ShikakeException exception) {
            if (isCurrent(taskGeneration)) {
                setState(ScanStatus.ERROR);
                onEdt(() -> listener.onError(exception));
            }
        } catch (RuntimeException exception) {
            if (isCurrent(taskGeneration)) {
                ShikakeException wrapped = new ShikakeException("Pemindaian gagal karena kesalahan internal.", exception);
                setState(ScanStatus.ERROR);
                onEdt(() -> listener.onError(wrapped));
            }
        }
    }

    private synchronized boolean isCurrent(long taskGeneration) {
        return generation == taskGeneration;
    }

    private synchronized ProcessMemorySession requireSession() throws ProcessClosedException {
        if (session == null) {
            throw new ProcessClosedException("Pilih proses terlebih dahulu.");
        }
        return session;
    }

    private void requireReadyForScan() {
        if (session == null) {
            throw new IllegalStateException("Pilih proses terlebih dahulu.");
        }
        if (state == ScanStatus.SCANNING) {
            throw new IllegalStateException("Pemindaian masih berjalan.");
        }
    }

    private synchronized void closeSession() {
        if (session != null) {
            session.close();
            session = null;
        }
    }

    private void setState(ScanStatus newState) {
        state = newState;
        onEdt(() -> listener.onStateChanged(newState));
    }

    private static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
