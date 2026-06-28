package cn.edu.fzu.sm2023.zs.stuclient.panel.user;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class TransactionHistoryPanel extends JPanel {
    private int userId;
    private DefaultTableModel transactionTableModel;
    private JComboBox<String> typeFilterCombo;
    private JComboBox<String> statusFilterCombo;
    private JTextField searchField;

    public TransactionHistoryPanel(int userId) {
        this.userId = userId;
        initUI();
        loadTransactionHistory();
    }

    private void initUI() {
        // 蓝色系颜色
        Color lightBlue = new Color(230, 240, 255);
        Color darkBlue = new Color(0, 70, 140);
        Color blueButton = new Color(0, 122, 204);
        Color borderBlue = new Color(180, 200, 240);

        setBackground(lightBlue);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // 顶部：筛选面板
        mainPanel.add(createFilterPanel(borderBlue, darkBlue, blueButton), BorderLayout.NORTH);

        // 中部：表格
        mainPanel.add(createTablePanel(borderBlue), BorderLayout.CENTER);

        // 底部：按钮
        mainPanel.add(createButtonPanel(blueButton), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createFilterPanel(Color borderBlue, Color darkBlue, Color blueButton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "筛选条件",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(Color.WHITE);

        // 交易类型筛选
        JLabel typeLabel = new JLabel("交易类型:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(typeLabel);

        typeFilterCombo = new JComboBox<>();
        typeFilterCombo.addItem("全部类型");
        typeFilterCombo.addItem("货币兑换");
        typeFilterCombo.addItem("境外汇款");
        typeFilterCombo.addItem("充值");
        typeFilterCombo.addItem("提现");
        typeFilterCombo.addItem("境内转账");
        typeFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        typeFilterCombo.setPreferredSize(new Dimension(120, 26));
        typeFilterCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(typeFilterCombo);

        // 交易状态筛选
        JLabel statusLabel = new JLabel("交易状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(statusLabel);

        statusFilterCombo = new JComboBox<>();
        statusFilterCombo.addItem("全部状态");
        statusFilterCombo.addItem("待审核");
        statusFilterCombo.addItem("处理中");
        statusFilterCombo.addItem("成功");
        statusFilterCombo.addItem("失败");
        statusFilterCombo.addItem("已取消");
        statusFilterCombo.addItem("可疑");
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusFilterCombo.setPreferredSize(new Dimension(100, 26));
        statusFilterCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(statusFilterCombo);

        // 交易编号搜索
        JLabel searchLabel = new JLabel("交易编号:");
        searchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(searchLabel);

        searchField = new JTextField(12);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(searchField);

        // 筛选按钮
        JButton filterButton = createStyledButton("筛选", blueButton);
        filterButton.addActionListener(e -> loadTransactionHistory());
        panel.add(filterButton);

        // 清空按钮
        JButton clearButton = createStyledButton("清空", new Color(180, 200, 240));
        clearButton.setForeground(darkBlue);
        clearButton.addActionListener(e -> {
            typeFilterCombo.setSelectedIndex(0);
            statusFilterCombo.setSelectedIndex(0);
            searchField.setText("");
            loadTransactionHistory();
        });
        panel.add(clearButton);

        return panel;
    }


    private JPanel createTablePanel(Color borderBlue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 表格列名
        String[] columns = {
                "交易编号", "类型", "从货币", "从金额", "到货币", "到金额",
                "汇率", "手续费", "状态", "创建时间"
        };

        transactionTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(transactionTableModel);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(240, 248, 255));
        table.getTableHeader().setForeground(new Color(0, 70, 140));
        table.setGridColor(borderBlue);
        table.setShowGrid(true);

        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);
        table.getColumnModel().getColumn(9).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel(Color blueButton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton refreshButton = createStyledButton("刷新", blueButton);
        refreshButton.addActionListener(e -> loadTransactionHistory());

        JButton exportButton = createStyledButton("导出", new Color(0, 153, 0));
        exportButton.addActionListener(e -> exportToCSV());

        panel.add(refreshButton);
        panel.add(exportButton);

        return panel;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(80, 28));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 92, 174), 1));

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

    private void loadTransactionHistory() {
        if (transactionTableModel == null) return;

        transactionTableModel.setRowCount(0); // 清空表格

        try {
            // 构建动态SQL
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT transaction_no, type, from_currency, from_amount, ")
                    .append("to_currency, to_amount, exchange_rate, fee, status, create_time ")
                    .append("FROM transaction WHERE user_id = ? ");

            // 获取筛选条件
            String typeFilter = getSelectedType();
            String statusFilter = getSelectedStatus();
            String searchText = searchField.getText().trim();

            // 添加筛选条件
            if (typeFilter != null && !typeFilter.isEmpty()) {
                sqlBuilder.append("AND type = ? ");
            }

            if (statusFilter != null && !statusFilter.isEmpty()) {
                sqlBuilder.append("AND status = ? ");
            }

            if (!searchText.isEmpty()) {
                sqlBuilder.append("AND transaction_no LIKE ? ");
            }

            sqlBuilder.append("ORDER BY create_time DESC LIMIT 100");

            // 准备查询
            PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sqlBuilder.toString());

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);

            if (typeFilter != null && !typeFilter.isEmpty()) {
                pstmt.setString(paramIndex++, typeFilter);
            }

            if (statusFilter != null && !statusFilter.isEmpty()) {
                pstmt.setString(paramIndex++, statusFilter);
            }

            if (!searchText.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchText + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("transaction_no"));
                row.add(getTypeText(rs.getString("type")));
                row.add(rs.getString("from_currency"));
                row.add(rs.getBigDecimal("from_amount"));
                row.add(rs.getString("to_currency"));
                row.add(rs.getBigDecimal("to_amount"));
                row.add(rs.getBigDecimal("exchange_rate"));
                row.add(rs.getBigDecimal("fee"));
                row.add(getStatusText(rs.getString("status")));

                // 时间格式化
                Date createTime = rs.getTimestamp("create_time");
                row.add(sdf.format(createTime));

                transactionTableModel.addRow(row);
            }

            rs.close();
            pstmt.close();

            // 显示结果数量
            showResultCount();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载交易历史失败: " + e.getMessage());
        }
    }

    private String getSelectedType() {
        String selected = (String) typeFilterCombo.getSelectedItem();
        if ("全部类型".equals(selected)) {
            return null;
        }
        return getTypeValue(selected);
    }

    private String getSelectedStatus() {
        String selected = (String) statusFilterCombo.getSelectedItem();
        if ("全部状态".equals(selected)) {
            return null;
        }
        return getStatusValue(selected);
    }

    private String getTypeValue(String typeText) {
        switch (typeText) {
            case "货币兑换": return "EXCHANGE";
            case "境外汇款": return "TRANSFER";
            case "充值": return "DEPOSIT";
            case "提现": return "WITHDRAW";
            case "境内转账": return "DOMESTIC";
            default: return null;
        }
    }

    private String getStatusValue(String statusText) {
        switch (statusText) {
            case "待审核": return "PENDING";
            case "处理中": return "PROCESSING";
            case "成功": return "SUCCESS";
            case "失败": return "FAILED";
            case "已取消": return "CANCELLED";
            case "可疑": return "SUSPICIOUS";
            default: return null;
        }
    }

    private String getTypeText(String type) {
        switch (type) {
            case "EXCHANGE": return "货币兑换";
            case "TRANSFER": return "境外汇款";
            case "DEPOSIT": return "充值";
            case "WITHDRAW": return "提现";
            case "DOMESTIC": return "境内转账";
            default: return type;
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING": return "待审核";
            case "PROCESSING": return "处理中";
            case "SUCCESS": return "成功";
            case "FAILED": return "失败";
            case "CANCELLED": return "已取消";
            case "SUSPICIOUS": return "可疑";
            default: return status;
        }
    }

    private void showResultCount() {
        int rowCount = transactionTableModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "没有找到符合条件的交易记录", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportToCSV() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出交易记录");
            fileChooser.setSelectedFile(new java.io.File("交易记录_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".csv"));

            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                    fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".csv");
                }

                try (java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8")) {
                    // 写入表头
                    for (int i = 0; i < transactionTableModel.getColumnCount(); i++) {
                        writer.print(transactionTableModel.getColumnName(i));
                        if (i < transactionTableModel.getColumnCount() - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();

                    // 写入数据
                    for (int row = 0; row < transactionTableModel.getRowCount(); row++) {
                        for (int col = 0; col < transactionTableModel.getColumnCount(); col++) {
                            Object value = transactionTableModel.getValueAt(row, col);
                            writer.print(value != null ? value.toString() : "");
                            if (col < transactionTableModel.getColumnCount() - 1) {
                                writer.print(",");
                            }
                        }
                        writer.println();
                    }

                    JOptionPane.showMessageDialog(this,
                            "导出成功！\n文件已保存到: " + fileToSave.getAbsolutePath(),
                            "导出完成",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败: " + e.getMessage());
        }
    }
}