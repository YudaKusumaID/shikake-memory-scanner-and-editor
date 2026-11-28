package org.shikake;

import org.shikake.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.Locale;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        if (!isSupportedPlatform()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Shikake membutuhkan Windows x64 dan JVM 64-bit.",
                    "Platform tidak didukung",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        installSystemLookAndFeel();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }

    private static boolean isSupportedPlatform() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String dataModel = System.getProperty("sun.arch.data.model", "");
        String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        boolean is64Bit = "64".equals(dataModel) || architecture.contains("64");
        return os.contains("windows") && is64Bit;
    }

    private static void installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
            // Swing's cross-platform look and feel remains usable when the Windows theme cannot load.
        }
    }
}
