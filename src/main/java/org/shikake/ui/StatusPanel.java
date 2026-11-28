package org.shikake.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;

public final class StatusPanel extends JPanel {
    private final JLabel statusLabel = new JLabel("Pilih proses untuk memulai.");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    public StatusPanel() {
        super(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        add(statusLabel, BorderLayout.CENTER);
        add(progressBar, BorderLayout.EAST);
    }

    public void showMessage(String message) {
        statusLabel.setText(message);
    }

    public void showProgress(int percent) {
        progressBar.setVisible(true);
        progressBar.setValue(percent);
    }

    public void hideProgress() {
        progressBar.setVisible(false);
        progressBar.setValue(0);
    }
}
