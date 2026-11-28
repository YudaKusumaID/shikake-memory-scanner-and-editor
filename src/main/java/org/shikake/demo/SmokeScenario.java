package org.shikake.demo;

import org.shikake.datatype.Int32ValueType;
import org.shikake.domain.ProcessInfo;
import org.shikake.domain.ScanMode;
import org.shikake.domain.ScanQuery;
import org.shikake.domain.ScanResults;
import org.shikake.memory.MemoryEditor;
import org.shikake.memory.MemoryScanner;
import org.shikake.memory.ProcessMemorySession;
import org.shikake.memory.ScanProgressListener;
import org.shikake.process.ProcessService;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class SmokeScenario {
    private SmokeScenario() {
    }

    public static void main(String[] args) throws Exception {
        String javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java.exe").toString();
        Process target = new ProcessBuilder(
                javaExecutable,
                "--enable-native-access=ALL-UNNAMED",
                "-cp",
                System.getProperty("java.class.path"),
                DemoTargetApp.class.getName(),
                "--smoke-target")
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start();

        try (BufferedReader output = target.inputReader(StandardCharsets.UTF_8);
             PrintWriter input = new PrintWriter(target.outputWriter(StandardCharsets.UTF_8), true)) {
            String ready = requireLine(output, "READY");
            String[] readyParts = ready.split(" ");
            int pid = Math.toIntExact(Long.parseLong(readyParts[1]));
            long expectedAddress = Long.parseUnsignedLong(readyParts[2]);
            boolean processListed = new ProcessService().listProcesses().stream()
                    .anyMatch(process -> process.pid() == pid);
            if (!processListed) {
                throw new IllegalStateException("ProcessService tidak menemukan Demo Target.");
            }


            Int32ValueType type = new Int32ValueType();
            MemoryScanner scanner = new MemoryScanner();
            MemoryEditor editor = new MemoryEditor();

            try (ProcessMemorySession session = ProcessMemorySession.open(new ProcessInfo(pid, "DemoTargetApp"))) {
                ScanQuery initial = ScanQuery.exact(type, type.parse(Integer.toString(DemoTargetApp.INITIAL_INT)));
                ScanResults first = scanner.firstScan(session, initial, ScanProgressListener.NONE);
                requireAddress(first, expectedAddress, "First Scan");

                input.println("change");
                requireLine(output, "CHANGED");

                ScanQuery changed = ScanQuery.comparison(type, ScanMode.CHANGED);
                ScanResults next = scanner.nextScan(session, first, changed, ScanProgressListener.NONE);
                requireAddress(next, expectedAddress, "Next Scan");

                String written = editor.writeValue(
                        session,
                        expectedAddress,
                        type,
                        Integer.toString(DemoTargetApp.FINAL_INT));
                if (!Integer.toString(DemoTargetApp.FINAL_INT).equals(written)) {
                    throw new IllegalStateException("Read-back Write Value tidak cocok: " + written);
                }

                input.println("value");
                String value = requireLine(output, "VALUE");
                if (!value.equals("VALUE " + DemoTargetApp.FINAL_INT)) {
                    throw new IllegalStateException("Demo Target tidak menerima nilai hasil edit: " + value);
                }

                System.out.println("SMOKE PASS first=" + first.size() + " next=" + next.size());
            }
            input.println("exit");
            if (!target.waitFor(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Demo Target tidak berhenti setelah smoke scenario.");
            }
        } finally {
            target.destroyForcibly();
        }
    }

    private static String requireLine(BufferedReader output, String prefix) throws Exception {
        String line = output.readLine();
        if (line == null || !line.startsWith(prefix)) {
            throw new IllegalStateException("Output Demo Target tidak sesuai. Diharapkan " + prefix + ", diterima " + line);
        }
        return line;
    }

    private static void requireAddress(ScanResults results, long expectedAddress, String operation) {
        for (int index = 0; index < results.size(); index++) {
            if (results.addressAt(index) == expectedAddress) {
                return;
            }
        }
        throw new IllegalStateException(operation + " tidak menemukan alamat Demo Target.");
    }
}
