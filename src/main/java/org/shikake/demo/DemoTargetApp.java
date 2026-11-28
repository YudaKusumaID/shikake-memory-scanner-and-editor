package org.shikake.demo;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.ByteOrder;

public final class DemoTargetApp {
    public static final int INITIAL_INT = 734_521;
    public static final int SECOND_INT = 845_632;
    public static final int FINAL_INT = 956_743;
    public static final float INITIAL_FLOAT = 7_345.25f;

    private final Memory integerMemory = new Memory(Integer.BYTES);
    private final Memory floatMemory = new Memory(Float.BYTES);
    private final JLabel integerValueLabel = new JLabel();
    private final JLabel floatValueLabel = new JLabel();

    private DemoTargetApp() {
        integerMemory.setInt(0, toNativeInt(INITIAL_INT));
        floatMemory.setInt(0, toNativeInt(Float.floatToRawIntBits(INITIAL_FLOAT)));
    }

    public static void main(String[] args) throws Exception {
        DemoTargetApp app = new DemoTargetApp();
        if (args.length > 0 && ("--headless".equals(args[0]) || "--smoke-target".equals(args[0]))) {
            app.runHeadless("--smoke-target".equals(args[0]));
            return;
        }
        SwingUtilities.invokeLater(app::showWindow);
    }

    private void showWindow() {
        JFrame frame = new JFrame("Shikake Demo Target");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(430, 250));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        JSpinner integerInput = new JSpinner(new SpinnerNumberModel(INITIAL_INT, Integer.MIN_VALUE, Integer.MAX_VALUE, 1));
        JSpinner floatInput = new JSpinner(new SpinnerNumberModel((double) INITIAL_FLOAT, -Float.MAX_VALUE, Float.MAX_VALUE, 0.25));

        addRow(content, constraints, 0, "Int32 saat ini", integerValueLabel);
        addRow(content, constraints, 1, "Nilai Int32 baru", integerInput);
        addRow(content, constraints, 2, "Float32 saat ini", floatValueLabel);
        addRow(content, constraints, 3, "Nilai Float32 baru", floatInput);

        JButton applyButton = new JButton("Ubah nilai target");
        applyButton.addActionListener(event -> {
            try {
                setInteger(((Number) integerInput.getValue()).intValue());
                setFloat(((Number) floatInput.getValue()).floatValue());
                refreshLabels();
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(frame, exception.getMessage(), "Nilai tidak valid", JOptionPane.ERROR_MESSAGE);
            }
        });
        constraints.gridx = 1;
        constraints.gridy = 4;
        constraints.weightx = 1;
        content.add(applyButton, constraints);

        JLabel explanation = new JLabel("Nilai disimpan pada native memory dan dapat dipindai dari Shikake.");
        explanation.setBorder(BorderFactory.createEmptyBorder(8, 18, 12, 18));

        frame.add(content, BorderLayout.CENTER);
        frame.add(explanation, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationByPlatform(true);
        refreshLabels();
        new Timer(500, event -> refreshLabels()).start();
        frame.setVisible(true);
    }

    private void runHeadless(boolean revealAddress) throws Exception {
        String address = revealAddress ? " " + Long.toUnsignedString(Pointer.nativeValue(integerMemory)) : "";
        System.out.println("READY " + ProcessHandle.current().pid() + address);
        System.out.flush();
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        String command;
        while ((command = input.readLine()) != null) {
            if ("change".equals(command)) {
                setInteger(SECOND_INT);
                System.out.println("CHANGED");
                System.out.flush();
            } else if ("value".equals(command)) {
                System.out.println("VALUE " + getInteger());
                System.out.flush();
            } else if ("exit".equals(command)) {
                return;
            }
        }
    }

    private void setInteger(int value) {
        integerMemory.setInt(0, toNativeInt(value));
    }

    private int getInteger() {
        return fromNativeInt(integerMemory.getInt(0));
    }

    private void setFloat(float value) {
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException("Nilai Float32 harus finite.");
        }
        floatMemory.setInt(0, toNativeInt(Float.floatToRawIntBits(value)));
    }

    private float getFloat() {
        int bits = fromNativeInt(floatMemory.getInt(0));
        return Float.intBitsToFloat(bits);
    }

    private void refreshLabels() {
        integerValueLabel.setText(Integer.toString(getInteger()));
        floatValueLabel.setText(Float.toString(getFloat()));
    }

    private static int toNativeInt(int value) {
        return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? value : Integer.reverseBytes(value);
    }

    private static int fromNativeInt(int value) {
        return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? value : Integer.reverseBytes(value);
    }

    private static void addRow(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String label,
            java.awt.Component component) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        panel.add(component, constraints);
    }
}
