import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;

public class NFSU2SaveEditorV2 extends JFrame {
    private static final int OFFSET_MONEY = 0xA16A;

    private byte[] saveData;
    private String filePath;

    private JTextField txtFilePath;
    private JTextField txtMoney;
    private JTextArea txtHexView;
    private JTextArea txtFullAnalysis;
    private JLabel lblStatus;
    private JButton btnOpen;
    private JButton btnSave;
    private JButton btnApply;
    private JButton btnReadAll;
    private JButton btnAnalyze;
    private JTabbedPane tabbedPane;
    private DefaultTableModel tableModel;
    private JTextField txtSearchValue;
    private JTextArea txtSearchResults;
    private JComboBox<String> cmbSearchType;

    public NFSU2SaveEditorV2() {
        setTitle("Need for Speed Underground 2 - Save Editor Pro");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel pnlFile = new JPanel(new BorderLayout(5, 5));
        pnlFile.setBorder(new TitledBorder("Save File"));

        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);

        JPanel pnlFileButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnOpen = new JButton("Open Save");
        btnOpen.addActionListener(e -> openFile());

        btnReadAll = new JButton("Read All Values");
        btnReadAll.setEnabled(false);
        btnReadAll.addActionListener(e -> readAllValues());

        pnlFileButtons.add(btnOpen);
        pnlFileButtons.add(btnReadAll);

        pnlFile.add(txtFilePath, BorderLayout.CENTER);
        pnlFile.add(pnlFileButtons, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Edit", createEditPanel());
        tabbedPane.addTab("Full Analysis", createAnalysisPanel());
        tabbedPane.addTab("Hexadecimal", createHexPanel());
        tabbedPane.addTab("All Values", createTablePanel());
        tabbedPane.addTab("Search Offsets", createSearchPanel());

        JPanel pnlBottom = new JPanel(new BorderLayout(5, 5));

        lblStatus = new JLabel("No file loaded");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        btnSave = new JButton("Save File");
        btnSave.setEnabled(false);
        btnSave.addActionListener(e -> saveFile());

        pnlBottom.add(lblStatus, BorderLayout.CENTER);
        pnlBottom.add(btnSave, BorderLayout.EAST);

        add(pnlFile, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);

        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JPanel createEditPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlFields = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlFields.add(new JLabel("Money:"), gbc);
        gbc.gridx = 1;
        txtMoney = new JTextField(15);
        pnlFields.add(txtMoney, gbc);
        gbc.gridx = 2;
        JButton btnMaxMoney = new JButton("MAX");
        btnMaxMoney.addActionListener(e -> txtMoney.setText("999999"));
        pnlFields.add(btnMaxMoney, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        btnApply = new JButton("Apply Changes");
        btnApply.setEnabled(false);
        btnApply.setFont(new Font(btnApply.getFont().getName(), Font.BOLD, 14));
        btnApply.addActionListener(e -> applyChanges());
        pnlFields.add(btnApply, gbc);

        panel.add(pnlFields, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createAnalysisPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAnalyze = new JButton("Analyze Full Save");
        btnAnalyze.setEnabled(false);
        btnAnalyze.addActionListener(e -> analyzeFullSave());
        pnlButtons.add(btnAnalyze);

        txtFullAnalysis = new JTextArea();
        txtFullAnalysis.setEditable(false);
        txtFullAnalysis.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panel.add(pnlButtons, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtFullAnalysis), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHexPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtHexView = new JTextArea();
        txtHexView.setEditable(false);
        txtHexView.setFont(new Font("Monospaced", Font.PLAIN, 11));

        panel.add(new JScrollPane(txtHexView), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = { "Field", "Current Value", "Offset", "Hex" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tableValues = new JTable(tableModel);
        tableValues.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tableValues.getColumnModel().getColumn(0).setPreferredWidth(200);
        tableValues.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableValues.getColumnModel().getColumn(2).setPreferredWidth(100);
        tableValues.getColumnModel().getColumn(3).setPreferredWidth(150);

        panel.add(new JScrollPane(tableValues), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlControls = new JPanel(new GridBagLayout());
        pnlControls.setBorder(new TitledBorder("Search Value in Save"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlControls.add(new JLabel("Value to search:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtSearchValue = new JTextField(15);
        txtSearchValue.setToolTipText("Enter the exact value you see in game (e.g. 115 for $115)");
        pnlControls.add(txtSearchValue, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        String[] types = { "Int32 (4 bytes)", "Int16 (2 bytes)", "Byte (1 byte)" };
        cmbSearchType = new JComboBox<>(types);
        pnlControls.add(cmbSearchType, gbc);

        gbc.gridx = 3;
        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> searchValueInSave());
        pnlControls.add(btnSearch, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        JLabel lblInstructions = new JLabel("<html><b>How to use:</b> Check the value in game (e.g. $115), " +
                "type it here and click Search. The tool will show all offsets where that value appears.</html>");
        lblInstructions.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        pnlControls.add(lblInstructions, gbc);

        txtSearchResults = new JTextArea();
        txtSearchResults.setEditable(false);
        txtSearchResults.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panel.add(pnlControls, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtSearchResults), BorderLayout.CENTER);
        return panel;
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                if (f.isDirectory())
                    return true;
                String name = f.getName();
                return !name.contains(".") || name.toLowerCase().endsWith(".usr");
            }

            public String getDescription() {
                return "NFSU2 Save Files (no extension or *.usr)";
            }
        });

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                loadSave(fileChooser.getSelectedFile().getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error loading file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadSave(String path) throws IOException {
        filePath = path;
        saveData = Files.readAllBytes(Paths.get(path));
        txtFilePath.setText(path);
        lblStatus.setText("File loaded: " + new File(path).getName() + " (" + saveData.length + " bytes)");
        readAllValues();
        btnApply.setEnabled(true);
        btnSave.setEnabled(true);
        btnReadAll.setEnabled(true);
        btnAnalyze.setEnabled(true);
    }

    private void readAllValues() {
        if (saveData == null)
            return;

        txtMoney.setText(String.valueOf(readInt32(OFFSET_MONEY)));

        updateTable();
        updateHexView();
        lblStatus.setText("Values read successfully!");
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int money = readInt32(OFFSET_MONEY);

        tableModel.addRow(new Object[] {
                "Money",
                String.format("$%,d", money),
                String.format("0x%04X", OFFSET_MONEY),
                bytesToHex(saveData, OFFSET_MONEY, 4)
        });
    }

    private void analyzeFullSave() {
        if (saveData == null)
            return;

        int money = readInt32(OFFSET_MONEY);

        StringBuilder sb = new StringBuilder();
        sb.append("================================================================\n");
        sb.append("   FULL SAVE ANALYSIS - NFS UNDERGROUND 2\n");
        sb.append("================================================================\n\n");

        sb.append("FILE INFORMATION\n");
        sb.append("----------------------------------------------------------------\n");
        sb.append(String.format("Name: %s\n", new File(filePath).getName()));
        sb.append(String.format("Size: %,d bytes\n", saveData.length));
        sb.append(String.format("Path: %s\n\n", filePath));

        sb.append("FINANCIAL STATISTICS\n");
        sb.append("----------------------------------------------------------------\n");
        sb.append(String.format("Money: $%,d\n\n", money));

        sb.append("TECHNICAL INFORMATION\n");
        sb.append("----------------------------------------------------------------\n");
        sb.append(String.format("Money Offset: 0x%04X (%d decimal)\n\n", OFFSET_MONEY, OFFSET_MONEY));

        sb.append("INTEGRITY ANALYSIS\n");
        sb.append("----------------------------------------------------------------\n");
        sb.append("NFSU2 does NOT use checksum for save validation.\n");
        sb.append("The file can be edited directly without recalculating any hash.\n\n");

        sb.append("================================================================\n");
        sb.append("Analysis completed at: ").append(java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss")));
        sb.append("\n================================================================\n");

        txtFullAnalysis.setText(sb.toString());
        txtFullAnalysis.setCaretPosition(0);
        tabbedPane.setSelectedIndex(1);
    }

    private void searchValueInSave() {
        if (saveData == null) {
            JOptionPane.showMessageDialog(this,
                    "Please load a save file first!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int searchFor = Integer.parseInt(txtSearchValue.getText());
            String type = (String) cmbSearchType.getSelectedItem();

            StringBuilder result = new StringBuilder();
            result.append("================================================================\n");
            result.append("   OFFSET SEARCH - Value: ").append(searchFor).append("\n");
            result.append("================================================================\n\n");

            int found = 0;

            if (type != null && type.startsWith("Int32")) {
                result.append("Searching as Int32 (4 bytes, little-endian)...\n\n");
                for (int i = 0; i <= saveData.length - 4; i++) {
                    if (readInt32(i) == searchFor) {
                        found++;
                        result.append(String.format("FOUND at offset: 0x%04X (%d)\n", i, i));
                        result.append(String.format("   Bytes: %s\n", bytesToHex(saveData, i, 4)));
                        result.append("   Context:\n   ");
                        int ctxStart = Math.max(0, i - 16);
                        int ctxEnd = Math.min(saveData.length, i + 20);
                        for (int j = ctxStart; j < ctxEnd; j++) {
                            if (j == i)
                                result.append("[");
                            result.append(String.format("%02X ", saveData[j] & 0xFF));
                            if (j == i + 3)
                                result.append("]");
                        }
                        result.append("\n\n");
                    }
                }

            } else if (type != null && type.startsWith("Int16")) {
                result.append("Searching as Int16 (2 bytes, little-endian)...\n\n");
                for (int i = 0; i <= saveData.length - 2; i++) {
                    int value = (saveData[i] & 0xFF) | ((saveData[i + 1] & 0xFF) << 8);
                    if (value == searchFor) {
                        found++;
                        result.append(String.format("FOUND at offset: 0x%04X (%d)\n", i, i));
                        result.append(String.format("   Bytes: %s\n", bytesToHex(saveData, i, 2)));
                        result.append("   Context:\n   ");
                        int ctxStart = Math.max(0, i - 16);
                        int ctxEnd = Math.min(saveData.length, i + 18);
                        for (int j = ctxStart; j < ctxEnd; j++) {
                            if (j == i)
                                result.append("[");
                            result.append(String.format("%02X ", saveData[j] & 0xFF));
                            if (j == i + 1)
                                result.append("]");
                        }
                        result.append("\n\n");
                    }
                }

            } else {
                result.append("Searching as Byte (1 byte)...\n\n");
                if (searchFor >= 0 && searchFor <= 255) {
                    for (int i = 0; i < saveData.length; i++) {
                        if ((saveData[i] & 0xFF) == searchFor) {
                            found++;
                            result.append(String.format("FOUND at offset: 0x%04X (%d)\n", i, i));
                            result.append(String.format("   Byte: %02X\n", saveData[i] & 0xFF));
                            result.append("   Context:\n   ");
                            int ctxStart = Math.max(0, i - 16);
                            int ctxEnd = Math.min(saveData.length, i + 17);
                            for (int j = ctxStart; j < ctxEnd; j++) {
                                if (j == i)
                                    result.append("[");
                                result.append(String.format("%02X ", saveData[j] & 0xFF));
                                if (j == i)
                                    result.append("]");
                            }
                            result.append("\n\n");
                        }
                    }
                } else {
                    result.append("Value out of byte range (0-255)\n\n");
                }
            }

            result.append("----------------------------------------------------------------\n");
            result.append(String.format("Total occurrences found: %d\n", found));
            result.append("----------------------------------------------------------------\n\n");

            if (found > 0) {
                result.append("TIP: Note the offsets found above.\n");
                result.append("Change the value in game and search again.\n");
                result.append("The correct offset is the one that changed!\n");
            } else {
                result.append("No occurrences found.\n");
                result.append("Check if the value is correct.\n");
                result.append("The value may be encrypted or stored in a different format.\n");
            }

            txtSearchResults.setText(result.toString());
            txtSearchResults.setCaretPosition(0);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyChanges() {
        if (saveData == null)
            return;

        try {
            int money = Integer.parseInt(txtMoney.getText());

            writeInt32(OFFSET_MONEY, money);

            updateHexView();
            updateTable();
            lblStatus.setText("Changes applied! Use 'Save File' to write to disk.");

            JOptionPane.showMessageDialog(this,
                    "Changes applied successfully!\nDon't forget to save the file.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFile() {
        if (saveData == null)
            return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "WARNING: Do you want to save the changes?\n\nA backup will be created automatically.\nFile: "
                        + new File(filePath).getName(),
                "Confirm Save",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String timestamp = java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
                String backupPath = filePath + "." + timestamp + ".backup";

                Files.copy(Paths.get(filePath), Paths.get(backupPath), StandardCopyOption.REPLACE_EXISTING);
                Files.write(Paths.get(filePath), saveData);

                lblStatus.setText("Save file written successfully! Backup: " + new File(backupPath).getName());

                JOptionPane.showMessageDialog(this,
                        "Save file edited and written successfully!\n\nBackup created: "
                                + new File(backupPath).getName()
                                + "\n\nLoad the save in game to verify!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateHexView() {
        StringBuilder sb = new StringBuilder();
        sb.append("Offset    00 01 02 03 04 05 06 07 08 09 0A 0B 0C 0D 0E 0F    ASCII\n");
        sb.append("--------  -----------------------------------------------  ----------------\n");

        int startOffset = Math.max(0, OFFSET_MONEY - 128);
        int endOffset = Math.min(saveData.length, OFFSET_MONEY + 256);

        for (int i = startOffset; i < endOffset; i += 16) {
            boolean highlighted = i <= OFFSET_MONEY && OFFSET_MONEY < i + 16;
            sb.append(highlighted
                    ? String.format("%08X> ", i)
                    : String.format("%08X  ", i));

            StringBuilder ascii = new StringBuilder();
            for (int j = 0; j < 16 && i + j < endOffset; j++) {
                byte b = saveData[i + j];
                if (i + j == OFFSET_MONEY)
                    sb.append("[");
                sb.append(String.format("%02X ", b & 0xFF));
                if (i + j == OFFSET_MONEY + 3)
                    sb.append("] ");
                ascii.append((b >= 32 && b <= 126) ? (char) b : '.');
            }

            int remaining = endOffset - i;
            if (remaining < 16) {
                for (int j = remaining; j < 16; j++)
                    sb.append("   ");
            }

            sb.append("  ").append(ascii).append("\n");
        }

        sb.append("\nLegend: [XX XX XX XX] = Money (offset 0x").append(String.format("%04X", OFFSET_MONEY))
                .append(")\n");
        sb.append("        > = Row containing important offset\n");

        txtHexView.setText(sb.toString());
        txtHexView.setCaretPosition(0);
    }

    private String bytesToHex(byte[] data, int offset, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length && offset + i < data.length; i++) {
            sb.append(String.format("%02X ", data[offset + i] & 0xFF));
        }
        return sb.toString().trim();
    }

    private int readInt32(int offset) {
        if (offset + 3 >= saveData.length)
            return 0;
        return (saveData[offset] & 0xFF)
                | ((saveData[offset + 1] & 0xFF) << 8)
                | ((saveData[offset + 2] & 0xFF) << 16)
                | ((saveData[offset + 3] & 0xFF) << 24);
    }

    private void writeInt32(int offset, int value) {
        if (offset + 3 >= saveData.length)
            return;
        saveData[offset] = (byte) (value & 0xFF);
        saveData[offset + 1] = (byte) ((value >> 8) & 0xFF);
        saveData[offset + 2] = (byte) ((value >> 16) & 0xFF);
        saveData[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new NFSU2SaveEditorV2().setVisible(true);
        });
    }
}