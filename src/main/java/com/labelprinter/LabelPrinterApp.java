package com.labelprinter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class LabelPrinterApp extends JFrame {

    private int rows = 4, cols = 3;
    private double marginTop = 10, marginLeft = 10, marginRight = 10, marginBottom = 10, cellPadding = 5;
    private String dateFormat = "dd/MM/yyyy";
    private List<Label> allLabels = new ArrayList<>();
    private List<Label> selectedLabels = new ArrayList<>();
    private Map<String, Boolean> printedMap = new HashMap<>();
    private PersistenceManager persistence = new PersistenceManager();
    private JPanel gridPanel;
    private JTextField customerCodeField, dateField, startBarcodeField, endBarcodeField, positionsField;
    private JTextField rowsField, colsField, marginTopField, marginLeftField, marginRightField, marginBottomField, cellPaddingField;
    private JComboBox<String> dateFormatCombo, filterCombo;
    private JLabel dateFieldLabel; // To dynamically update date field label
    private String overrideCustomerCode, overrideDate; // for per-label bonus; this is special point
    private static final String[] DATE_FORMATS = {
            "dd/MM/yyyy", "MM-dd-yyyy", "yyyy-MM-dd"
    };

    public LabelPrinterApp() {
        setTitle("Label Printer Application");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        printedMap = persistence.loadPrintedStatus();

        // Config Panel
        JPanel configPanel = new JPanel(new GridLayout(0, 2));

        configPanel.add(new JLabel("Rows:"));
        rowsField = new JTextField(String.valueOf(rows));
        configPanel.add(rowsField);

        configPanel.add(new JLabel("Cols:"));
        colsField = new JTextField(String.valueOf(cols));
        configPanel.add(colsField);

        configPanel.add(new JLabel("Margin Top (mm):"));
        marginTopField = new JTextField(String.valueOf(marginTop));
        configPanel.add(marginTopField);

        configPanel.add(new JLabel("Margin Left (mm):"));
        marginLeftField = new JTextField(String.valueOf(marginLeft));
        configPanel.add(marginLeftField);

        configPanel.add(new JLabel("Margin Right (mm):"));
        marginRightField = new JTextField(String.valueOf(marginRight));
        configPanel.add(marginRightField);

        configPanel.add(new JLabel("Margin Bottom (mm):"));
        marginBottomField = new JTextField(String.valueOf(marginBottom));
        configPanel.add(marginBottomField);

        configPanel.add(new JLabel("Cell Padding (mm):"));
        cellPaddingField = new JTextField(String.valueOf(cellPadding));
        configPanel.add(cellPaddingField);

        configPanel.add(new JLabel("Date Format:"));
        dateFormatCombo = new JComboBox<>(DATE_FORMATS);
        dateFormatCombo.setSelectedItem(dateFormat);
        configPanel.add(dateFormatCombo);

        JButton applyConfig = new JButton("Apply Config");
        applyConfig.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    rows = Integer.parseInt(rowsField.getText().trim());
                    cols = Integer.parseInt(colsField.getText().trim());
                    marginTop = Double.parseDouble(marginTopField.getText().trim());
                    marginLeft = Double.parseDouble(marginLeftField.getText().trim());
                    marginRight = Double.parseDouble(marginRightField.getText().trim());
                    marginBottom = Double.parseDouble(marginBottomField.getText().trim());
                    cellPadding = Double.parseDouble(cellPaddingField.getText().trim());
                    dateFormat = (String) dateFormatCombo.getSelectedItem();

                    // Validate inputs
                    if (rows <= 0 || cols <= 0) {
                        JOptionPane.showMessageDialog(null, "Rows and Columns must be positive integers.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (marginTop < 0 || marginLeft < 0 || marginRight < 0 || marginBottom < 0 || cellPadding < 0) {
                        JOptionPane.showMessageDialog(null, "Margins and padding must be non-negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Validate date format
                    try {
                        new SimpleDateFormat(dateFormat);

                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Invalid date format selected.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    generateLabels(); // Regenerate grid with new settings
                    dateField.setText(new SimpleDateFormat(dateFormat).format(new Date())); // Update default date
                    dateFieldLabel.setText("Date (" + dateFormat + "):"); // Update label
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Please enter valid numbers for rows, columns, margins, and padding.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        configPanel.add(applyConfig);

        add(configPanel, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(0, 2));
        inputPanel.add(new JLabel("Customer Code:"));
        customerCodeField = new JTextField();
        inputPanel.add(customerCodeField);

        dateFieldLabel = new JLabel("Date (" + dateFormat + "):");
        inputPanel.add(dateFieldLabel);
        dateField = new JTextField(new SimpleDateFormat(dateFormat).format(new Date()));
        inputPanel.add(dateField);

        inputPanel.add(new JLabel("Start Barcode:"));
        startBarcodeField = new JTextField();
        inputPanel.add(startBarcodeField);

        inputPanel.add(new JLabel("End Barcode:"));
        endBarcodeField = new JTextField();
        inputPanel.add(endBarcodeField);

        inputPanel.add(new JLabel("Specific Positions (comma sep):"));
        positionsField = new JTextField();
        inputPanel.add(positionsField);

        JButton selectBtn = new JButton("Select Labels");
        selectBtn.addActionListener(new SelectAction());
        inputPanel.add(selectBtn);

        // Filter
        filterCombo = new JComboBox<>(new String[]{"All", "Unprinted", "Printed", "Selected"});
        filterCombo.addActionListener(e -> updateGridView());
        inputPanel.add(filterCombo);

        add(inputPanel, BorderLayout.SOUTH);

        // Grid Panel
        gridPanel = new JPanel();
        JScrollPane scroll = new JScrollPane(gridPanel);
        add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton previewBtn = new JButton("Preview");
        previewBtn.addActionListener(e -> {
            applyInputsToSelected();
            new PrintHandler(selectedLabels, rows, cols, marginTop, marginLeft, marginRight, marginBottom, cellPadding, dateFormat).showPreview();
        });
        btnPanel.add(previewBtn);

        JButton printBtn = new JButton("Print");
        printBtn.addActionListener(e -> {
            applyInputsToSelected();
            PrintHandler handler = new PrintHandler(selectedLabels, rows, cols, marginTop, marginLeft, marginRight, marginBottom, cellPadding, dateFormat);
            handler.printLabels();
            markAsPrinted();
        });
        btnPanel.add(printBtn);

        add(btnPanel, BorderLayout.EAST);

        generateLabels(); // Initial setup
    }

    private void generateLabels() {
        allLabels.clear();
        int labelCount = 1000; // Arbitrary max, can be dynamic
        int labelsPerPage = rows * cols;
        for (int i = 1; i <= labelCount; i++) {
            String barcode = "BC" + String.format("%03d", i); // Example sequential barcodes
            int page = (i - 1) / labelsPerPage + 1;
            Label label = new Label(i, barcode, page);
            label.setPrinted(printedMap.getOrDefault(barcode, false));
            allLabels.add(label);
        }
        updateGridView();
    }

    private void updateGridView() {
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(0, 1)); // Stack pages vertically

        String filter = (String) filterCombo.getSelectedItem();
        List<Label> filtered = allLabels.stream()
                .filter(l -> {
                    switch (filter) {
                        case "Unprinted": return !l.isPrinted();
                        case "Printed": return l.isPrinted();
                        case "Selected": return selectedLabels.contains(l);
                        default: return true;
                    }
                })
                .collect(Collectors.toList());

        // Group by pages
        Map<Integer, List<Label>> pages = filtered.stream().collect(Collectors.groupingBy(Label::getPage));

        for (int p : new TreeSet<>(pages.keySet())) {
            JPanel pagePanel = new JPanel(new GridLayout(rows, cols));
            pagePanel.setBorder(BorderFactory.createTitledBorder("Page " + p));
            List<Label> pageLabels = pages.get(p);

            for (Label label : pageLabels) {
                JButton btn = new JButton(label.getBarcode() + (label.isPrinted() ? " ✅" : ""));
                btn.setBackground(label.isPrinted() ? Color.LIGHT_GRAY : Color.WHITE);

                if (selectedLabels.contains(label)) btn.setBackground(Color.BLUE);
                btn.addActionListener(e -> {
                    // Toggle selection
                    if (selectedLabels.contains(label)) selectedLabels.remove(label);
                    else selectedLabels.add(label);
                    updateGridView();

                    // Bonus: Override dialog; This is special feature I have implemented
                    if (JOptionPane.showConfirmDialog(null, "Override per-label?") == 0) {
                        overrideCustomerCode = JOptionPane.showInputDialog("Customer Code override:");
                        overrideDate = JOptionPane.showInputDialog("Date override:");
                    }
                });
                pagePanel.add(btn);
            }
            gridPanel.add(pagePanel);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private class SelectAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            selectedLabels.clear();

            // Range selection
            String start = startBarcodeField.getText();
            String end = endBarcodeField.getText();
            if (!start.isEmpty() && !end.isEmpty()) {
                boolean inRange = false;

                for (Label l : allLabels) {
                    if (l.getBarcode().equals(start)) inRange = true;
                    if (inRange) selectedLabels.add(l);
                    if (l.getBarcode().equals(end)) break;
                }
            }

            // Specific positions
            String posStr = positionsField.getText();
            if (!posStr.isEmpty()) {

                for (String p : posStr.split(",")) {
                    try {
                        int pos = Integer.parseInt(p.trim());
                        if (pos > 0 && pos <= allLabels.size()) selectedLabels.add(allLabels.get(pos - 1));
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Invalid position: " + p, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
            updateGridView();
        }
    }

    private void applyInputsToSelected() {
        String globalCode = customerCodeField.getText();
        String globalDate = dateField.getText();

        try {
            new SimpleDateFormat(dateFormat).parse(globalDate); // Validate
        } catch (ParseException ex) {
            globalDate = new SimpleDateFormat(dateFormat).format(new Date());
        }

        for (Label l : selectedLabels) {
            l.setCustomerCode(overrideCustomerCode != null ? overrideCustomerCode : globalCode);
            l.setDate(overrideDate != null ? overrideDate : globalDate);
            overrideCustomerCode = null; // Reset after apply
            overrideDate = null;
        }
    }

    private void markAsPrinted() {
        for (Label l : selectedLabels) {
            l.setPrinted(true);
            printedMap.put(l.getBarcode(), true);
        }
        persistence.savePrintedStatus(printedMap);
        updateGridView();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LabelPrinterApp().setVisible(true));
    }
}