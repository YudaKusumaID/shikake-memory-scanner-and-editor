package org.shikake.ui;

import org.shikake.domain.SavedAddress;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public final class AddressTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Freeze", "Deskripsi", "Address", "Tipe", "Current Value"};
    private final List<SavedAddress> addresses = new ArrayList<>();

    public boolean addAddress(SavedAddress address) {
        for (SavedAddress existing : addresses) {
            if (existing.address() == address.address()) {
                return false;
            }
        }
        int row = addresses.size();
        addresses.add(address);
        fireTableRowsInserted(row, row);
        return true;
    }

    public SavedAddress getAddress(int modelRow) {
        return addresses.get(modelRow);
    }

    public SavedAddress[] snapshot() {
        return addresses.toArray(SavedAddress[]::new);
    }

    public List<SavedAddress> addressesCopy() {
        return List.copyOf(addresses);
    }

    public void replaceAll(List<SavedAddress> replacements) {
        addresses.clear();
        addresses.addAll(replacements);
        fireTableDataChanged();
    }

    public void remove(int modelRow) {
        addresses.remove(modelRow);
        fireTableRowsDeleted(modelRow, modelRow);
    }

    public void clear() {
        int last = addresses.size() - 1;
        addresses.clear();
        if (last >= 0) {
            fireTableRowsDeleted(0, last);
        }
    }

    public void valuesUpdated() {
        if (!addresses.isEmpty()) {
            fireTableRowsUpdated(0, addresses.size() - 1);
        }
    }

    @Override
    public int getRowCount() {
        return addresses.size();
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
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 0 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 0 || columnIndex == 1;
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        SavedAddress address = addresses.get(rowIndex);
        if (columnIndex == 0) {
            address.setFrozen(Boolean.TRUE.equals(value));
        } else if (columnIndex == 1) {
            address.setDescription(value == null ? "" : value.toString());
        } else {
            return;
        }
        fireTableCellUpdated(rowIndex, columnIndex);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SavedAddress address = addresses.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> address.frozen();
            case 1 -> address.description();
            case 2 -> ScanResultTableModel.formatAddress(address.address());
            case 3 -> address.valueType().displayName();
            case 4 -> address.lastKnownValue();
            default -> throw new IndexOutOfBoundsException(columnIndex);
        };
    }
}
