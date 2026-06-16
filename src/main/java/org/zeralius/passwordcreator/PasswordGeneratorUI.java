package org.zeralius.passwordcreator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;

/**
 * Main Swing UI for the password generator application.
 */
public final class PasswordGeneratorUI extends JPanel {

    private static final int DEFAULT_LENGTH = 12;
    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 32;

    private final PasswordGenerator generator = new PasswordGenerator();

    private final JSlider lengthSlider = new JSlider(JSlider.HORIZONTAL, MIN_LENGTH, MAX_LENGTH, DEFAULT_LENGTH);
    private final JLabel lengthValueLabel = new JLabel(String.valueOf(DEFAULT_LENGTH), SwingConstants.CENTER);
    private final JCheckBox upperCheck  = new JCheckBox("Uppercase (A-Z)", true);
    private final JCheckBox lowerCheck  = new JCheckBox("Lowercase (a-z)", true);
    private final JCheckBox digitCheck  = new JCheckBox("Digits (0-9)", true);
    private final JCheckBox specialCheck = new JCheckBox("Special (!@#...)", true);
    private final JTextField passwordField = new JTextField();
    private final JButton generateButton = new JButton("Generate Password");
    private final JButton copyButton = new JButton("Copy to Clipboard");

    public PasswordGeneratorUI() {
        super(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        buildUI();
        wireEvents();
    }

    // ---------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------

    private void buildUI() {
        add(createSettingsPanel(), BorderLayout.NORTH);
        add(createOutputPanel(), BorderLayout.SOUTH);
    }

    /** Top section: length control + character-set checkboxes. */
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Settings"));

        // --- Length row ---
        JPanel lengthPanel = new JPanel(new BorderLayout(8, 4));
        lengthPanel.setBorder(new EmptyBorder(0, 0, 8, 0));
        lengthSlider.setMajorTickSpacing(5);
        lengthSlider.setMinorTickSpacing(1);
        lengthSlider.setPaintTicks(true);
        lengthSlider.setPaintLabels(true);
        lengthSlider.setSnapToTicks(false);

        JPanel lengthLabelRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        lengthLabelRow.add(new JLabel("Password length:"));
        lengthLabelRow.add(lengthValueLabel);

        lengthPanel.add(lengthLabelRow, BorderLayout.NORTH);
        lengthPanel.add(lengthSlider, BorderLayout.CENTER);

        panel.add(lengthPanel);

        // --- Checkboxes ---
        JPanel checkPanel = new JPanel(new GridLayout(2, 2, 8, 4));
        checkPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
        checkPanel.add(upperCheck);
        checkPanel.add(lowerCheck);
        checkPanel.add(digitCheck);
        checkPanel.add(specialCheck);

        panel.add(checkPanel);
        return panel;
    }

    /** Bottom section: password display, generate + copy buttons. */
    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Result"));

        passwordField.setEditable(false);
        passwordField.setFont(new Font("Monospaced", Font.PLAIN, 14));
        passwordField.setHorizontalAlignment(JTextField.CENTER);
        passwordField.setText("Click \u201CGenerate Password\u201D to start");

        panel.add(passwordField, BorderLayout.NORTH);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttonRow.add(generateButton);
        buttonRow.add(copyButton);
        panel.add(buttonRow, BorderLayout.SOUTH);

        return panel;
    }

    // ---------------------------------------------------------------
    // Event wiring
    // ---------------------------------------------------------------

    private void wireEvents() {
        lengthSlider.addChangeListener(e -> {
            lengthValueLabel.setText(String.valueOf(lengthSlider.getValue()));
        });

        generateButton.addActionListener(this::onGenerate);
        copyButton.addActionListener(this::onCopy);
    }

    private void onGenerate(ActionEvent e) {
        if (!anyCheckboxSelected()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one character set.",
                    "No character set selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int length = lengthSlider.getValue();
        String password = generator.generate(
                length,
                upperCheck.isSelected(),
                lowerCheck.isSelected(),
                digitCheck.isSelected(),
                specialCheck.isSelected());

        passwordField.setText(password);
        passwordField.setCaretPosition(0);
    }

    private void onCopy(ActionEvent e) {
        String text = passwordField.getText();
        if (text == null || text.isEmpty() || text.startsWith("Click")) {
            return;
        }

        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(text), null);

        String original = copyButton.getText();
        copyButton.setText("Copied!");
        copyButton.setEnabled(false);

        Timer timer = new Timer(2000, ev -> {
            copyButton.setText(original);
            copyButton.setEnabled(true);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private boolean anyCheckboxSelected() {
        return upperCheck.isSelected()
                || lowerCheck.isSelected()
                || digitCheck.isSelected()
                || specialCheck.isSelected();
    }
}
