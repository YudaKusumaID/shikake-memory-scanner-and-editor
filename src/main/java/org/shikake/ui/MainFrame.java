package org.shikake.ui;

import org.shikake.controller.ScanController;
import org.shikake.controller.ScanControllerListener;
import org.shikake.domain.ScanMode;
import org.shikake.datatype.ValueType;
import org.shikake.domain.ProcessInfo;
import org.shikake.domain.SavedAddress;
import org.shikake.domain.ScanQuery;
import org.shikake.domain.ScanResults;
import org.shikake.domain.ScanStatus;
import org.shikake.exception.InvalidValueException;
import org.shikake.persistence.AddressListService;
import org.shikake.persistence.AddressListService.AddressListDocument;
import org.shikake.process.ProcessService;
import org.shikake.exception.ProcessClosedException;
import org.shikake.exception.ProcessOpenException;
import org.shikake.exception.ShikakeException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public final class MainFrame extends JFrame {
    private static final String EMPTY_CARD = "empty";
    private static final String TABLE_CARD = "table";

    private final ProcessService processService = new ProcessService();
    private final AddressListService addressListService = new AddressListService();
    private final ScanPanel scanPanel = new ScanPanel();
    private final StatusPanel statusPanel = new StatusPanel();
    private final ScanResultTableModel resultModel = new ScanResultTableModel();
    private final AddressTableModel addressModel = new AddressTableModel();
    private final JTable resultTable = new JTable(resultModel);
    private final JTable addressTable = new JTable(addressModel);
    private final JLabel processLabel = new JLabel("Belum ada proses dipilih");
    private final JButton selectProcessButton = new JButton("Select Process");
    private final JButton addAddressButton = new JButton("Add Address");
    private final JButton editValueButton = new JButton("Edit Value");
    private final JButton removeAddressButton = new JButton("Remove Address");
    private final JButton openListButton = new JButton("Open List");
    private final JButton saveListButton = new JButton("Save List");
    private final CardLayout resultCardsLayout = new CardLayout();
    private final CardLayout addressCardsLayout = new CardLayout();
    private final JPanel resultCards = new JPanel(resultCardsLayout);
    private final JPanel addressCards = new JPanel(addressCardsLayout);
    private final ScanController controller;
    private final Timer addressRefreshTimer;

    private boolean addressRefreshActive;

    public MainFrame() {
        super("Shikake Memory Scanner and Editor");
        controller = new ScanController(new UiControllerListener());
        addressRefreshTimer = new Timer(750, event -> refreshSavedAddresses());
        buildUi();
        bindActions();
        configureWindow();
        addressRefreshTimer.start();
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        add(buildProcessBar(), BorderLayout.NORTH);

        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setFillsViewportHeight(true);
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(210);

        addressTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        addressTable.setFillsViewportHeight(true);
        addressTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        addressTable.getColumnModel().getColumn(0).setMaxWidth(70);
        addressTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        addressTable.getColumnModel().getColumn(2).setPreferredWidth(210);

        JPanel resultSection = buildResultSection();
        JPanel addressSection = buildAddressSection();
        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultSection, addressSection);
        verticalSplit.setResizeWeight(0.68);
        verticalSplit.setOneTouchExpandable(true);

        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scanPanel, verticalSplit);
        horizontalSplit.setResizeWeight(0);
        horizontalSplit.setDividerLocation(255);
        horizontalSplit.setOneTouchExpandable(true);
        horizontalSplit.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(horizontalSplit, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        showEmptyResults();
        showEmptyAddresses();
        updateActionButtons();
    }

    private JPanel buildProcessBar() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, getForeground()),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel title = new JLabel("Process");
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        JPanel identity = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        identity.add(title);
        identity.add(processLabel);
        panel.add(identity, BorderLayout.CENTER);
        panel.add(selectProcessButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildResultSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createTitledBorder("Scan Results"));
        resultCards.add(emptyLabel("Belum ada hasil. Pilih proses, masukkan nilai, lalu jalankan First Scan."), EMPTY_CARD);
        resultCards.add(new JScrollPane(resultTable), TABLE_CARD);
        section.add(resultCards, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildAddressSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createTitledBorder("Address List"));
        addressCards.add(emptyLabel("Belum ada alamat tersimpan. Pilih hasil scan lalu klik Add Address."), EMPTY_CARD);
        addressCards.add(new JScrollPane(addressTable), TABLE_CARD);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        actions.add(openListButton);
        actions.add(saveListButton);
        actions.add(addAddressButton);
        actions.add(editValueButton);
        actions.add(removeAddressButton);
        section.add(addressCards, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private void bindActions() {
        selectProcessButton.addActionListener(event -> chooseProcess());
        scanPanel.firstScanButton().addActionListener(event -> startFirstScan());
        scanPanel.nextScanButton().addActionListener(event -> startNextScan());
        scanPanel.cancelButton().addActionListener(event -> controller.cancelScan());
        scanPanel.valueField().addActionListener(event -> {
            if (scanPanel.nextScanButton().isEnabled()) {
                startNextScan();
            } else if (scanPanel.firstScanButton().isEnabled()) {
                startFirstScan();
            }
        });

        openListButton.addActionListener(event -> openAddressList());
        saveListButton.addActionListener(event -> saveAddressList());
        addAddressButton.addActionListener(event -> addSelectedAddress());
        editValueButton.addActionListener(event -> editSelectedAddress());
        removeAddressButton.addActionListener(event -> removeSelectedAddress());
        resultTable.getSelectionModel().addListSelectionListener(event -> updateActionButtons());
        addressTable.getSelectionModel().addListSelectionListener(event -> updateActionButtons());
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && resultTable.getSelectedRow() >= 0) {
                    addSelectedAddress();
                }
            }
        });
    }

    private void configureWindow() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setSize(1120, 760);
        setLocationByPlatform(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                addressRefreshTimer.stop();
                controller.close();
                dispose();
            }
        });
    }

    private void chooseProcess() {
        ProcessInfo selected = ProcessDialog.showDialog(this, processService);
        if (selected == null) {
            return;
        }
        try {
            controller.selectProcess(selected);
            processLabel.setText(selected.toString());
            clearProcessData();
            statusPanel.showMessage("Terhubung ke " + selected + ". Masukkan nilai untuk memulai scan.");
        } catch (ProcessOpenException exception) {
            showError("Proses tidak dapat dibuka", exception);
        }
    }

    private void startFirstScan() {
        try {
            ScanQuery query = createQuery(true);
            resultModel.clear();
            showEmptyResults();
            controller.startFirstScan(query);
        } catch (InvalidValueException | IllegalStateException exception) {
            showInputError(exception.getMessage());
        }
    }

    private void startNextScan() {
        try {
            controller.startNextScan(createQuery(false));
        } catch (InvalidValueException | IllegalStateException exception) {
            showInputError(exception.getMessage());
        }
    }

    private ScanQuery createQuery(boolean firstScan) throws InvalidValueException {
        ValueType type = scanPanel.selectedValueType();
        ScanMode mode = firstScan ? ScanMode.EXACT_VALUE : scanPanel.selectedScanMode();
        if (mode.requiresInput()) {
            return ScanQuery.exact(type, type.parse(scanPanel.valueField().getText()));
        }
        return ScanQuery.comparison(type, mode);
    }

    private void addSelectedAddress() {
        int viewRow = resultTable.getSelectedRow();
        if (viewRow < 0 || resultModel.results() == null) {
            return;
        }
        int modelRow = resultTable.convertRowIndexToModel(viewRow);
        long address = resultModel.addressAt(modelRow);
        String description = JOptionPane.showInputDialog(
                this,
                "Deskripsi alamat",
                "");
        if (description == null) {
            return;
        }
        SavedAddress saved = new SavedAddress(description, address, resultModel.results().valueType());
        if (addressModel.addAddress(saved)) {
            showAddressTable();
            refreshSavedAddresses();
        } else {
            statusPanel.showMessage("Alamat tersebut sudah ada di Address List.");
        }
        updateActionButtons();
    }

    private void editSelectedAddress() {
        SavedAddress address = selectedSavedAddress();
        if (address == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(
                this,
                "Nilai " + address.valueType().displayName() + " baru untuk " + address.description(),
                address.readable() ? address.lastKnownValue() : "");
        if (input == null) {
            return;
        }
        try {
            String written;
            synchronized (address) {
                written = controller.writeValue(address.address(), address.valueType(), input);
                address.updateAfterManualWrite(written);
            }
            addressModel.valuesUpdated();
            statusPanel.showMessage("Nilai berhasil ditulis dan diverifikasi: " + written);
        } catch (ShikakeException exception) {
            showError("Write Value gagal", exception);
            if (exception instanceof ProcessClosedException) {
                resetDisconnectedProcess();
            }
        }
    }

    private void removeSelectedAddress() {
        int viewRow = addressTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = addressTable.convertRowIndexToModel(viewRow);
        addressModel.remove(modelRow);
        if (addressModel.getRowCount() == 0) {
            showEmptyAddresses();
        }
        updateActionButtons();
    }

    private void saveAddressList() {
        ProcessInfo process = controller.selectedProcess();
        if (process == null || addressModel.getRowCount() == 0) {
            return;
        }
        JFileChooser chooser = createAddressListChooser();
        chooser.setDialogTitle("Save Address List");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = withAddressListExtension(chooser.getSelectedFile().toPath());
        try {
            addressListService.save(path, process, addressModel.addressesCopy());
            statusPanel.showMessage(addressModel.getRowCount() + " address disimpan ke " + path.getFileName() + ".");
        } catch (IOException exception) {
            showFileError("Address List tidak dapat disimpan", exception);
        }
    }

    private void openAddressList() {
        ProcessInfo process = controller.selectedProcess();
        if (process == null) {
            return;
        }
        JFileChooser chooser = createAddressListChooser();
        chooser.setDialogTitle("Open Address List");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            AddressListDocument document = addressListService.load(chooser.getSelectedFile().toPath());
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "File dibuat untuk proses '" + document.sourceProcessName()
                            + "'. Address memori dapat berubah setelah proses dimulai ulang.\n"
                            + "Ganti Address List saat ini dan muat ke " + process.name() + "?",
                    "Muat Address List",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            addressModel.replaceAll(document.addresses());
            if (document.addresses().isEmpty()) {
                showEmptyAddresses();
            } else {
                showAddressTable();
                refreshSavedAddresses();
            }
            updateActionButtons();
            statusPanel.showMessage(document.addresses().size()
                    + " address dimuat. Freeze dinonaktifkan sampai nilai berhasil dibaca.");
        } catch (IOException exception) {
            showFileError("Address List tidak dapat dibuka", exception);
        }
    }

    private static JFileChooser createAddressListChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Shikake Address List (*." + AddressListService.FILE_EXTENSION + ")",
                AddressListService.FILE_EXTENSION));
        return chooser;
    }

    private static Path withAddressListExtension(Path path) {
        String suffix = "." + AddressListService.FILE_EXTENSION;
        if (path.getFileName().toString().toLowerCase().endsWith(suffix)) {
            return path;
        }
        return path.resolveSibling(path.getFileName() + suffix);
    }

    private SavedAddress selectedSavedAddress() {
        int viewRow = addressTable.getSelectedRow();
        return viewRow < 0 ? null : addressModel.getAddress(addressTable.convertRowIndexToModel(viewRow));
    }

    private void refreshSavedAddresses() {
        if (addressRefreshActive
                || addressModel.getRowCount() == 0
                || controller.state() == ScanStatus.SCANNING) {
            return;
        }
        if (!controller.isProcessAlive()) {
            resetDisconnectedProcess();
            return;
        }
        addressRefreshActive = true;
        SavedAddress[] snapshot = addressModel.snapshot();
        new SwingWorker<RefreshBatch, Void>() {
            @Override
            protected RefreshBatch doInBackground() {
                List<AddressRead> reads = new ArrayList<>(snapshot.length);
                for (SavedAddress address : snapshot) {
                    try {
                        String value;
                        synchronized (address) {
                            value = controller.readValue(address.address(), address.valueType());
                            if (address.frozen() && !address.frozenValue().equals(value)) {
                                value = controller.writeValue(
                                        address.address(),
                                        address.valueType(),
                                        address.frozenValue());
                            }
                        }
                        reads.add(new AddressRead(address, value, true));
                    } catch (ProcessClosedException exception) {
                        return new RefreshBatch(reads, true);
                    } catch (ShikakeException exception) {
                        reads.add(new AddressRead(address, "", false));
                    }
                }
                return new RefreshBatch(reads, false);
            }

            @Override
            protected void done() {
                addressRefreshActive = false;
                try {
                    RefreshBatch batch = get();
                    if (batch.processClosed()) {
                        resetDisconnectedProcess();
                        return;
                    }
                    for (AddressRead read : batch.reads()) {
                        if (read.readable()) {
                            read.address().updateValue(read.value());
                        } else {
                            read.address().markUnreadable();
                        }
                    }
                    addressModel.valuesUpdated();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    statusPanel.showMessage("Refresh alamat gagal. Nilai akan dicoba kembali otomatis.");
                }
            }
        }.execute();
    }

    private void clearProcessData() {
        resultModel.clear();
        addressModel.clear();
        scanPanel.resetScanMode();
        showEmptyResults();
        showEmptyAddresses();
        updateActionButtons();
    }

    private void resetDisconnectedProcess() {
        if (controller.selectedProcess() == null) {
            return;
        }
        controller.clearProcess();
        processLabel.setText("Belum ada proses dipilih");
        clearProcessData();
        statusPanel.hideProgress();
        statusPanel.showMessage("Proses sudah berhenti. Pilih proses lain untuk melanjutkan.");
    }

    private void updateActionButtons() {
        boolean scanning = controller.state() == ScanStatus.SCANNING;
        boolean hasProcess = controller.selectedProcess() != null;
        addAddressButton.setEnabled(!scanning && resultTable.getSelectedRow() >= 0);
        boolean addressSelected = addressTable.getSelectedRow() >= 0;
        editValueButton.setEnabled(!scanning && addressSelected);
        removeAddressButton.setEnabled(!scanning && addressSelected);
        openListButton.setEnabled(!scanning && hasProcess);
        saveListButton.setEnabled(!scanning && hasProcess && addressModel.getRowCount() > 0);
        selectProcessButton.setEnabled(!scanning);
    }

    private void showEmptyResults() {
        resultCardsLayout.show(resultCards, EMPTY_CARD);
    }

    private void showResultTable() {
        resultCardsLayout.show(resultCards, TABLE_CARD);
    }

    private void showEmptyAddresses() {
        addressCardsLayout.show(addressCards, EMPTY_CARD);
    }

    private void showAddressTable() {
        addressCardsLayout.show(addressCards, TABLE_CARD);
    }

    private void showInputError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        scanPanel.valueField().requestFocusInWindow();
        scanPanel.valueField().selectAll();
    }

    private void showError(String title, ShikakeException exception) {
        JOptionPane.showMessageDialog(this, exception.detailedMessage(), title, JOptionPane.ERROR_MESSAGE);
        statusPanel.showMessage(exception.getMessage());
    }

    private void showFileError(String title, IOException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), title, JOptionPane.ERROR_MESSAGE);
        statusPanel.showMessage(exception.getMessage());
    }

    private static JLabel emptyLabel(String message) {
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        return label;
    }

    private final class UiControllerListener implements ScanControllerListener {
        @Override
        public void onStateChanged(ScanStatus state) {
            boolean hasResults = controller.results() != null;
            scanPanel.setState(state, hasResults);
            updateActionButtons();
            switch (state) {
                case SCANNING -> {
                    statusPanel.showMessage("Memindai memori proses. Cancel dapat menghentikan pemindaian.");
                    statusPanel.showProgress(0);
                }
                case HAS_RESULTS -> statusPanel.hideProgress();
                case CANCELLED -> {
                    statusPanel.hideProgress();
                    statusPanel.showMessage("Pemindaian dibatalkan. Ubah nilai atau mulai scan kembali.");
                }
                case ERROR -> statusPanel.hideProgress();
            }
        }

        @Override
        public void onProgress(int percent, long current, long total) {
            statusPanel.showProgress(percent);
        }

        @Override
        public void onResults(ScanResults results) {
            scanPanel.setResultValueType(results.valueType());
            resultModel.setResults(results);
            if (results.size() == 0) {
                showEmptyResults();
                statusPanel.showMessage("Tidak ada alamat yang cocok. Periksa nilai, tipe data, atau proses target.");
            } else {
                showResultTable();
                String message = results.size() + " alamat cocok.";
                if (results.size() > resultModel.getRowCount()) {
                    message += " Tabel menampilkan " + resultModel.getRowCount() + " hasil pertama.";
                }
                if (results.truncated()) {
                    message += " Batas kandidat tercapai. Gunakan nilai yang lebih unik.";
                }
                statusPanel.showMessage(message);
            }
            updateActionButtons();
        }

        @Override
        public void onError(ShikakeException exception) {
            showError("Pemindaian gagal", exception);
            if (exception instanceof ProcessClosedException) {
                resetDisconnectedProcess();
            }
        }
    }

    private record AddressRead(SavedAddress address, String value, boolean readable) {
    }

    private record RefreshBatch(List<AddressRead> reads, boolean processClosed) {
    }
}
