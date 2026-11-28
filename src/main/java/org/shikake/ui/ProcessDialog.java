package org.shikake.ui;

import org.shikake.domain.ProcessInfo;
import org.shikake.exception.ShikakeException;
import org.shikake.process.ProcessService;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;

public final class ProcessDialog extends JDialog {
    private final ProcessService processService;
    private final DefaultListModel<ProcessInfo> listModel = new DefaultListModel<>();
    private final JList<ProcessInfo> processList = new JList<>(listModel);
    private final JTextField filterField = new JTextField();
    private final JButton selectButton = new JButton("Pilih proses");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel stateLabel = new JLabel("Memuat daftar proses...");

    private List<ProcessInfo> allProcesses = List.of();
    private ProcessInfo selectedProcess;

    private ProcessDialog(JFrame owner, ProcessService processService) {
        super(owner, "Pilih proses Windows", true);
        this.processService = processService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(520, 520));
        buildUi();
        loadProcesses();
    }

    public static ProcessInfo showDialog(JFrame owner, ProcessService processService) {
        ProcessDialog dialog = new ProcessDialog(owner, processService);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return dialog.selectedProcess;
    }

    private void buildUi() {
        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));
        filterPanel.add(new JLabel("Cari nama atau PID"), BorderLayout.WEST);
        filterPanel.add(filterField, BorderLayout.CENTER);

        processList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        processList.addListSelectionListener(event -> selectButton.setEnabled(processList.getSelectedValue() != null));
        processList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && processList.getSelectedValue() != null) {
                    chooseSelection();
                }
            }
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        footer.add(stateLabel, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelButton = new JButton("Batal");
        buttons.add(refreshButton);
        buttons.add(cancelButton);
        buttons.add(selectButton);
        footer.add(buttons, BorderLayout.EAST);

        selectButton.setEnabled(false);
        refreshButton.addActionListener(event -> loadProcesses());
        selectButton.addActionListener(event -> chooseSelection());
        cancelButton.addActionListener(event -> dispose());
        filterField.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyFilter));
        getRootPane().setDefaultButton(selectButton);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                dispose();
            }
        });

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(processList), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void loadProcesses() {
        refreshButton.setEnabled(false);
        selectButton.setEnabled(false);
        stateLabel.setText("Memuat daftar proses...");
        listModel.clear();
        new SwingWorker<List<ProcessInfo>, Void>() {
            @Override
            protected List<ProcessInfo> doInBackground() throws ShikakeException {
                return processService.listProcesses();
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    allProcesses = get();
                    applyFilter();
                } catch (Exception exception) {
                    stateLabel.setText("Daftar proses gagal dimuat. Klik Refresh untuk mencoba lagi.");
                    JOptionPane.showMessageDialog(
                            ProcessDialog.this,
                            rootMessage(exception),
                            "Gagal membaca proses",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void applyFilter() {
        String filter = filterField.getText().trim().toLowerCase(Locale.ROOT);
        listModel.clear();
        for (ProcessInfo process : allProcesses) {
            if (filter.isEmpty()
                    || process.name().toLowerCase(Locale.ROOT).contains(filter)
                    || Integer.toUnsignedString(process.pid()).contains(filter)) {
                listModel.addElement(process);
            }
        }
        stateLabel.setText(listModel.isEmpty()
                ? "Tidak ada proses yang cocok. Ubah pencarian atau klik Refresh."
                : listModel.size() + " proses ditampilkan.");
    }

    private void chooseSelection() {
        selectedProcess = processList.getSelectedValue();
        if (selectedProcess != null) {
            dispose();
        }
    }

    private static String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage() == null ? current.toString() : current.getMessage();
    }
}
