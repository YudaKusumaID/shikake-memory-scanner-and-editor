package org.shikake.ui;

import org.shikake.domain.ScanResults;

import javax.swing.table.AbstractTableModel;

public final class ScanResultTableModel extends AbstractTableModel {
    private static final int DISPLAY_LIMIT = 10_000;
    private static final String[] COLUMNS = {"Address", "Nilai saat scan", "Tipe"};

    private ScanResults results;

    public void setResults(ScanResults results) {
        this.results = results;
        fireTableDataChanged();
    }

    public void clear() {
        results = null;
        fireTableDataChanged();
    }

    public long addressAt(int modelRow) {
        if (results == null) {
            throw new IndexOutOfBoundsException(modelRow);
        }
        return results.addressAt(modelRow);
    }

    public ScanResults results() {
        return results;
    }

    @Override
    public int getRowCount() {
        return results == null ? 0 : Math.min(DISPLAY_LIMIT, results.size());
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return switch (columnIndex) {
            case 0 -> formatAddress(addressAt(rowIndex));
            case 1 -> results.displayValueAt(rowIndex);
            case 2 -> results.valueType().displayName();
            default -> throw new IndexOutOfBoundsException(columnIndex);
        };
    }

    public static String formatAddress(long address) {
        return String.format("0x%016X", address);
    }
}
