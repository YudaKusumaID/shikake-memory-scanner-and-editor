package org.shikake.ui;

import org.shikake.datatype.Float32ValueType;
import org.shikake.datatype.Int32ValueType;
import org.shikake.datatype.ValueType;
import org.shikake.domain.ScanStatus;
import org.shikake.domain.ScanMode;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public final class ScanPanel extends JPanel {
    private final JTextField valueField = new JTextField(14);
    private final JComboBox<ValueType> valueTypeBox = new JComboBox<>(new ValueType[]{
            new Int32ValueType(),
            new Float32ValueType()
    });
    private final JComboBox<ScanMode> scanModeBox = new JComboBox<>(ScanMode.values());
    private final JButton firstScanButton = new JButton("First Scan");
    private final JButton nextScanButton = new JButton("Next Scan");
    private final JButton cancelButton = new JButton("Cancel");

    private ScanStatus currentState = ScanStatus.NO_PROCESS;
    private boolean currentHasResults;
    private Class<?> resultValueTypeClass;

    public ScanPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Scan"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 4, 5, 4);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 0;
        add(new JLabel("Value"), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        add(valueField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.weightx = 0;
        add(new JLabel("Value Type"), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        add(valueTypeBox, constraints);

        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.weightx = 0;
        add(new JLabel("Scan Mode"), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        add(scanModeBox, constraints);

        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 2;
        add(firstScanButton, constraints);
        constraints.gridy = 4;
        add(nextScanButton, constraints);
        constraints.gridy = 5;
        add(cancelButton, constraints);
        constraints.gridy = 6;
        constraints.weighty = 1;
        add(new JPanel(), constraints);

        valueTypeBox.addActionListener(event -> {
            if (currentHasResults && !matchesResultValueType()) {
                resetScanMode();
            }
            applyState();
        });
        scanModeBox.addActionListener(event -> applyState());
        setState(ScanStatus.NO_PROCESS, false);
    }

    public JTextField valueField() {
        return valueField;
    }

    public ValueType selectedValueType() {
        return (ValueType) valueTypeBox.getSelectedItem();
    }

    public JComboBox<ValueType> valueTypeBox() {
        return valueTypeBox;
    }

    public ScanMode selectedScanMode() {
        return (ScanMode) scanModeBox.getSelectedItem();
    }

    public JButton firstScanButton() {
        return firstScanButton;
    }

    public JButton nextScanButton() {
        return nextScanButton;
    }

    public JButton cancelButton() {
        return cancelButton;
    }

    public void resetScanMode() {
        scanModeBox.setSelectedItem(ScanMode.EXACT_VALUE);
    }

    public void setResultValueType(ValueType valueType) {
        resultValueTypeClass = valueType == null ? null : valueType.getClass();
        applyState();
    }

    public void setState(ScanStatus state, boolean hasResults) {
        currentState = state;
        currentHasResults = hasResults;
        if (!hasResults) {
            resultValueTypeClass = null;
        }
        applyState();
    }

    private void applyState() {
        boolean hasProcess = currentState != ScanStatus.NO_PROCESS;
        boolean scanning = currentState == ScanStatus.SCANNING;
        ScanMode mode = selectedScanMode();
        boolean exactMode = mode == ScanMode.EXACT_VALUE;
        boolean matchesResultType = matchesResultValueType();
        valueField.setEnabled(hasProcess && !scanning && mode != null && mode.requiresInput());
        valueTypeBox.setEnabled(hasProcess && !scanning);
        scanModeBox.setEnabled(hasProcess && !scanning && currentHasResults && matchesResultType);
        firstScanButton.setEnabled(hasProcess && !scanning && exactMode);
        nextScanButton.setEnabled(hasProcess && !scanning && currentHasResults && matchesResultType);
        cancelButton.setEnabled(scanning);
    }

    private boolean matchesResultValueType() {
        ValueType selected = selectedValueType();
        return resultValueTypeClass != null
                && selected != null
                && resultValueTypeClass.equals(selected.getClass());
    }
}
