package cn.edu.fzu.sm2023.zs.stuclient.panel.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class ExchangeRatePanel extends JPanel {
    private int adminId;
    private DefaultTableModel rateTableModel;
    private JTable rateTable;

    // 表单组件
    private JComboBox<String> fromCurrencyCombo;
    private JComboBox<String> toCurrencyCombo;
    private JTextField rateField;
    private JTextField feePercentField;
    private JTextField minFeeField;
    private JTextField maxFeeField;
    private JCheckBox activeCheckBox;

    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color blueButton = new Color(0, 122, 204);

    public ExchangeRatePanel(int adminId) {
        this.adminId = adminId;
        initUI();
        loadCurrencies();
        loadExchangeRates();
    }

    private void initUI() {
        setBackground(lightBlue);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // 1. 顶部：汇率设置表单
        mainPanel.add(createFormPanel(), BorderLayout.NORTH);

        // 2. 中间：按钮面板
        mainPanel.add(createButtonPanel(), BorderLayout.CENTER);

        // 3. 底部：汇率表格
        mainPanel.add(createTablePanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "汇率设置",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("微软雅黑", Font.PLAIN, 12);
        Font fieldFont = new Font("微软雅黑", Font.PLAIN, 12);

        // 源货币
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel fromLabel = new JLabel("源货币:");
        fromLabel.setFont(labelFont);
        panel.add(fromLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        fromCurrencyCombo = new JComboBox<>();
        fromCurrencyCombo.setFont(fieldFont);
        fromCurrencyCombo.setPreferredSize(new Dimension(150, 28));
        panel.add(fromCurrencyCombo, gbc);

        // 目标货币
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        JLabel toLabel = new JLabel("目标货币:");
        toLabel.setFont(labelFont);
        panel.add(toLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        toCurrencyCombo = new JComboBox<>();
        toCurrencyCombo.setFont(fieldFont);
        toCurrencyCombo.setPreferredSize(new Dimension(150, 28));
        panel.add(toCurrencyCombo, gbc);

        // 汇率
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel rateLabel = new JLabel("汇率:");
        rateLabel.setFont(labelFont);
        panel.add(rateLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        rateField = new JTextField();
        rateField.setText("0.138000");
        rateField.setFont(fieldFont);
        rateField.setPreferredSize(new Dimension(150, 28));
        panel.add(rateField, gbc);

        // 手续费%
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0;
        JLabel feePercentLabel = new JLabel("手续费%:");
        feePercentLabel.setFont(labelFont);
        panel.add(feePercentLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        feePercentField = new JTextField();
        feePercentField.setText("1.00");
        feePercentField.setFont(fieldFont);
        feePercentField.setPreferredSize(new Dimension(150, 28));
        panel.add(feePercentField, gbc);

        // 最低手续费
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel minFeeLabel = new JLabel("最低手续费:");
        minFeeLabel.setFont(labelFont);
        panel.add(minFeeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        minFeeField = new JTextField();
        minFeeField.setText("50.00");
        minFeeField.setFont(fieldFont);
        minFeeField.setPreferredSize(new Dimension(150, 28));
        panel.add(minFeeField, gbc);

        // 最高手续费
        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0;
        JLabel maxFeeLabel = new JLabel("最高手续费:");
        maxFeeLabel.setFont(labelFont);
        panel.add(maxFeeLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        maxFeeField = new JTextField();
        maxFeeField.setText("500.00");
        maxFeeField.setFont(fieldFont);
        maxFeeField.setPreferredSize(new Dimension(150, 28));
        panel.add(maxFeeField, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel statusLabel = new JLabel("状态:");
        statusLabel.setFont(labelFont);
        panel.add(statusLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        activeCheckBox = new JCheckBox("启用", true);
        activeCheckBox.setFont(fieldFont);
        panel.add(activeCheckBox, gbc);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton addButton = createStyledButton("添加汇率", blueButton);
        addButton.addActionListener(e -> addExchangeRate());

        JButton updateButton = createStyledButton("修改汇率", blueButton);
        updateButton.addActionListener(e -> updateExchangeRate());

        JButton deleteButton = createStyledButton("删除汇率", blueButton);
        deleteButton.addActionListener(e -> deleteExchangeRate());

        JButton refreshButton = createStyledButton("刷新列表", borderBlue);
        refreshButton.setForeground(darkBlue);
        refreshButton.addActionListener(e -> loadExchangeRates());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(refreshButton);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "汇率列表",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        // 表格列定义
        String[] columns = {
                "ID", "源货币", "目标货币", "汇率", "反向汇率",
                "手续费%", "最低手续费", "最高手续费", "状态", "最后更新"
        };

        rateTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rateTable = new JTable(rateTableModel);
        rateTable.setRowHeight(30);
        rateTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        rateTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        rateTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        rateTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // 源货币
        rateTable.getColumnModel().getColumn(2).setPreferredWidth(120);  // 目标货币
        rateTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // 汇率
        rateTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // 反向汇率
        rateTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 手续费%
        rateTable.getColumnModel().getColumn(6).setPreferredWidth(100);  // 最低手续费
        rateTable.getColumnModel().getColumn(7).setPreferredWidth(100);  // 最高手续费
        rateTable.getColumnModel().getColumn(8).setPreferredWidth(60);   // 状态
        rateTable.getColumnModel().getColumn(9).setPreferredWidth(150);  // 最后更新

        // 添加行选择监听器
        rateTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && rateTable.getSelectedRow() != -1) {
                loadSelectedRateToForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(rateTable);
        scrollPane.setPreferredSize(new Dimension(900, 300));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadCurrencies() {
        try {
            String sql = "SELECT code, name FROM currency WHERE is_active = 1 ORDER BY code";
            ResultSet rs = cn.edu.fzu.sm2023.zs.stuclient.db.DB.runQuery(sql);

            fromCurrencyCombo.removeAllItems();
            toCurrencyCombo.removeAllItems();

            fromCurrencyCombo.addItem("");
            toCurrencyCombo.addItem("");

            while (rs.next()) {
                String code = rs.getString("code");
                String name = rs.getString("name");
                String display = code + " - " + name;

                fromCurrencyCombo.addItem(display);
                toCurrencyCombo.addItem(display);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadExchangeRates() {
        if (rateTableModel == null) return;

        rateTableModel.setRowCount(0);

        try {
            String sql = "SELECT er.*, c1.name as from_name, c2.name as to_name " +
                    "FROM exchange_rate er " +
                    "LEFT JOIN currency c1 ON er.from_currency = c1.code " +
                    "LEFT JOIN currency c2 ON er.to_currency = c2.code " +
                    "ORDER BY er.from_currency, er.to_currency";

            ResultSet rs = cn.edu.fzu.sm2023.zs.stuclient.db.DB.runQuery(sql);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("from_currency") + " (" + rs.getString("from_name") + ")");
                row.add(rs.getString("to_currency") + " (" + rs.getString("to_name") + ")");
                row.add(rs.getBigDecimal("rate"));
                row.add(rs.getBigDecimal("inverse_rate"));
                row.add(rs.getBigDecimal("fee_percentage"));
                row.add(rs.getBigDecimal("min_fee"));
                row.add(rs.getBigDecimal("max_fee"));
                row.add(rs.getBoolean("is_active") ? "启用" : "禁用");

                Timestamp lastUpdated = rs.getTimestamp("last_updated");
                row.add(lastUpdated != null ? sdf.format(lastUpdated) : "");

                rateTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载汇率数据失败: " + e.getMessage());
        }
    }

    private void loadSelectedRateToForm() {
        int selectedRow = rateTable.getSelectedRow();
        if (selectedRow == -1) return;

        try {
            String fromCurrencyFull = (String) rateTableModel.getValueAt(selectedRow, 1);
            String toCurrencyFull = (String) rateTableModel.getValueAt(selectedRow, 2);

            // 提取货币代码
            String fromCurrency = fromCurrencyFull.split(" ")[0];
            String toCurrency = toCurrencyFull.split(" ")[0];

            // 查找对应的显示项
            for (int i = 0; i < fromCurrencyCombo.getItemCount(); i++) {
                String item = fromCurrencyCombo.getItemAt(i);
                if (item.contains(fromCurrency)) {
                    fromCurrencyCombo.setSelectedIndex(i);
                    break;
                }
            }

            for (int i = 0; i < toCurrencyCombo.getItemCount(); i++) {
                String item = toCurrencyCombo.getItemAt(i);
                if (item.contains(toCurrency)) {
                    toCurrencyCombo.setSelectedIndex(i);
                    break;
                }
            }

            rateField.setText(rateTableModel.getValueAt(selectedRow, 3).toString());
            feePercentField.setText(rateTableModel.getValueAt(selectedRow, 5).toString());
            minFeeField.setText(rateTableModel.getValueAt(selectedRow, 6).toString());
            maxFeeField.setText(rateTableModel.getValueAt(selectedRow, 7).toString());

            String status = (String) rateTableModel.getValueAt(selectedRow, 8);
            activeCheckBox.setSelected("启用".equals(status));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addExchangeRate() {
        try {
            String fromDisplay = (String) fromCurrencyCombo.getSelectedItem();
            String toDisplay = (String) toCurrencyCombo.getSelectedItem();

            if (fromDisplay == null || fromDisplay.isEmpty() ||
                    toDisplay == null || toDisplay.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择源货币和目标货币");
                return;
            }

            // 提取货币代码
            String fromCurrency = fromDisplay.split(" ")[0];
            String toCurrency = toDisplay.split(" ")[0];

            if (fromCurrency.equals(toCurrency)) {
                JOptionPane.showMessageDialog(this, "源货币和目标货币不能相同");
                return;
            }

            BigDecimal rate = new BigDecimal(rateField.getText().trim());
            BigDecimal feePercent = new BigDecimal(feePercentField.getText().trim());
            BigDecimal minFee = new BigDecimal(minFeeField.getText().trim());
            BigDecimal maxFee = new BigDecimal(maxFeeField.getText().trim());
            BigDecimal inverseRate = BigDecimal.ONE.divide(rate, 6, BigDecimal.ROUND_HALF_UP);
            boolean isActive = activeCheckBox.isSelected();

            // 检查是否已存在
            String checkSql = "SELECT id FROM exchange_rate WHERE from_currency = ? AND to_currency = ?";
            try (PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(checkSql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "该货币对汇率已存在，请使用修改功能");
                    return;
                }
                rs.close();
            }

            // 插入新汇率
            String sql = "INSERT INTO exchange_rate (from_currency, to_currency, rate, inverse_rate, " +
                    "fee_percentage, min_fee, max_fee, is_active, last_updated, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

            try (PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                pstmt.setBigDecimal(3, rate);
                pstmt.setBigDecimal(4, inverseRate);
                pstmt.setBigDecimal(5, feePercent);
                pstmt.setBigDecimal(6, minFee);
                pstmt.setBigDecimal(7, maxFee);
                pstmt.setBoolean(8, isActive);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "汇率添加成功");
                    loadExchangeRates();

                    // 自动添加反向汇率
                    addReverseExchangeRate(toCurrency, fromCurrency, inverseRate,
                            feePercent, minFee, maxFee, isActive);
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加失败: " + e.getMessage());
        }
    }

    private void addReverseExchangeRate(String fromCurrency, String toCurrency,
                                        BigDecimal rate, BigDecimal feePercent,
                                        BigDecimal minFee, BigDecimal maxFee,
                                        boolean isActive) {
        try {
            BigDecimal inverseRate = BigDecimal.ONE.divide(rate, 6, BigDecimal.ROUND_HALF_UP);

            String sql = "INSERT INTO exchange_rate (from_currency, to_currency, rate, inverse_rate, " +
                    "fee_percentage, min_fee, max_fee, is_active, last_updated, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW()) " +
                    "ON DUPLICATE KEY UPDATE rate = ?, inverse_rate = ?, last_updated = NOW()";

            try (PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                pstmt.setBigDecimal(3, rate);
                pstmt.setBigDecimal(4, inverseRate);
                pstmt.setBigDecimal(5, feePercent);
                pstmt.setBigDecimal(6, minFee);
                pstmt.setBigDecimal(7, maxFee);
                pstmt.setBoolean(8, isActive);
                pstmt.setBigDecimal(9, rate);
                pstmt.setBigDecimal(10, inverseRate);

                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateExchangeRate() {
        int selectedRow = rateTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的汇率");
            return;
        }

        try {
            int rateId = (Integer) rateTableModel.getValueAt(selectedRow, 0);

            String fromDisplay = (String) fromCurrencyCombo.getSelectedItem();
            String toDisplay = (String) toCurrencyCombo.getSelectedItem();

            if (fromDisplay == null || fromDisplay.isEmpty() ||
                    toDisplay == null || toDisplay.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择源货币和目标货币");
                return;
            }

            BigDecimal rate = new BigDecimal(rateField.getText().trim());
            BigDecimal feePercent = new BigDecimal(feePercentField.getText().trim());
            BigDecimal minFee = new BigDecimal(minFeeField.getText().trim());
            BigDecimal maxFee = new BigDecimal(maxFeeField.getText().trim());
            BigDecimal inverseRate = BigDecimal.ONE.divide(rate, 6, BigDecimal.ROUND_HALF_UP);
            boolean isActive = activeCheckBox.isSelected();

            String sql = "UPDATE exchange_rate SET rate = ?, inverse_rate = ?, " +
                    "fee_percentage = ?, min_fee = ?, max_fee = ?, " +
                    "is_active = ?, last_updated = NOW() " +
                    "WHERE id = ?";

            try (PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sql)) {
                pstmt.setBigDecimal(1, rate);
                pstmt.setBigDecimal(2, inverseRate);
                pstmt.setBigDecimal(3, feePercent);
                pstmt.setBigDecimal(4, minFee);
                pstmt.setBigDecimal(5, maxFee);
                pstmt.setBoolean(6, isActive);
                pstmt.setInt(7, rateId);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "汇率修改成功");
                    loadExchangeRates();
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage());
        }
    }

    private void deleteExchangeRate() {
        int selectedRow = rateTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的汇率");
            return;
        }

        int rateId = (Integer) rateTableModel.getValueAt(selectedRow, 0);
        String fromCurrency = (String) rateTableModel.getValueAt(selectedRow, 1);
        String toCurrency = (String) rateTableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确认删除汇率 %s -> %s？", fromCurrency, toCurrency),
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            String sql = "DELETE FROM exchange_rate WHERE id = ?";
            try (PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sql)) {
                pstmt.setInt(1, rateId);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "汇率删除成功");
                    loadExchangeRates();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage());
        }
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 92, 174), 1));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 30));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }
}