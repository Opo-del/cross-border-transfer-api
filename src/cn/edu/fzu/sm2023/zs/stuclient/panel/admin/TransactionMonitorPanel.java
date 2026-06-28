package cn.edu.fzu.sm2023.zs.stuclient.panel.admin;

import cn.edu.fzu.sm2023.zs.stuclient.service.TransactionAdminService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class TransactionMonitorPanel extends JPanel {
    private int adminId;
    private DefaultTableModel transactionTableModel;
    private JTable transactionTable;
    private JComboBox<String> statusFilterCombo;
    private JComboBox<String> typeFilterCombo;
    private JTextField dateFromField;
    private JTextField dateToField;
    private JTextField searchField;
    private int currentPage = 1;
    private int pageSize = 20;
    private JLabel pageLabel;

    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color blueButton = new Color(0, 122, 204);

    public TransactionMonitorPanel(int adminId) {
        this.adminId = adminId;
        initUI();
        loadTransactions();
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

        // 1. 顶部：搜索和筛选面板
        mainPanel.add(createFilterPanel(), BorderLayout.NORTH);

        // 2. 中间：交易表格
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);

        // 3. 底部：分页和按钮
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "交易筛选",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 第一行
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel searchLabel = new JLabel("交易编号/收款人:");
        searchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(searchLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setPreferredSize(new Dimension(200, 28));
        panel.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JLabel typeLabel = new JLabel("交易类型:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(typeLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 0.5;
        typeFilterCombo = new JComboBox<>(new String[]{"全部", "货币兑换", "跨境汇款", "充值", "提现", "境内转账"});
        typeFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        typeFilterCombo.setPreferredSize(new Dimension(150, 28));
        panel.add(typeFilterCombo, gbc);

        // 第二行
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel statusLabel = new JLabel("交易状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(statusLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "待审核", "处理中", "成功", "失败", "已取消"});
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusFilterCombo.setPreferredSize(new Dimension(150, 28));
        panel.add(statusFilterCombo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JLabel dateFromLabel = new JLabel("开始日期:");
        dateFromLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(dateFromLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 0.5;
        dateFromField = new JTextField(10);
        dateFromField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dateFromField.setPreferredSize(new Dimension(150, 28));
        dateFromField.setToolTipText("格式: 2026-01-01");
        panel.add(dateFromField, gbc);

        // 第三行
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel dateToLabel = new JLabel("结束日期:");
        dateToLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(dateToLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        dateToField = new JTextField(10);
        dateToField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dateToField.setPreferredSize(new Dimension(150, 28));
        dateToField.setToolTipText("格式: 2026-01-31");
        panel.add(dateToField, gbc);

        // 第四行：按钮行
        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0;
        gbc.gridwidth = 2; // 跨两列
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        // 创建统一大小的按钮
        Dimension buttonSize = new Dimension(90, 28);

        JButton searchButton = createStyledButton("搜索", borderBlue);
        searchButton.setForeground(darkBlue);
        searchButton.setPreferredSize(buttonSize);
        searchButton.addActionListener(e -> {
            currentPage = 1;
            loadTransactions();
        });
        buttonPanel.add(searchButton);

        JButton clearButton = createStyledButton("清空", borderBlue);
        clearButton.setForeground(darkBlue);
        clearButton.setPreferredSize(buttonSize);
        clearButton.addActionListener(e -> clearFilters());
        buttonPanel.add(clearButton);

        // 添加导出按钮（可选）
        JButton exportButton = createStyledButton("导出表格", borderBlue);
        exportButton.setForeground(darkBlue);
        exportButton.setPreferredSize(buttonSize);
        exportButton.setToolTipText("导出当前交易数据为TXT文件");
        exportButton.addActionListener(e -> exportTransactions());
        buttonPanel.add(exportButton);

        panel.add(buttonPanel, gbc);

        // 创建日期示例标签
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        JLabel dateHintLabel = new JLabel("提示：日期格式为 YYYY-MM-DD，如 2026-01-11");
        dateHintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        dateHintLabel.setForeground(Color.GRAY);
        dateHintLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(dateHintLabel, gbc);

        return panel;
    }

    private void exportTransactions() {
        // 创建文件选择器
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出交易数据");
        fileChooser.setApproveButtonText("导出");

        // 设置默认文件名
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String defaultFileName = "交易记录_" + sdf.format(new Date()) + ".txt";
        fileChooser.setSelectedFile(new File(defaultFileName));

        // 设置文件过滤器为TXT
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "文本文件 (*.txt)";
            }
        });

        // 显示保存对话框
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // 确保文件以.txt结尾
            if (!selectedFile.getName().toLowerCase().endsWith(".txt")) {
                selectedFile = new File(selectedFile.getAbsolutePath() + ".txt");
            }

            // 检查文件是否已存在
            if (selectedFile.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // 导出数据
            try {
                exportTransactionsToTXT(selectedFile);
                JOptionPane.showMessageDialog(this,
                        "导出成功！\n文件已保存到：" + selectedFile.getAbsolutePath(),
                        "导出完成",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTransactionsToTXT(File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
            // 写入标题
            writer.println("=".repeat(100));
            writer.println("交易管理系统 - 交易记录");
            writer.println("导出时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println("=".repeat(100));
            writer.println();

            // 写入筛选条件信息
            writer.println("筛选条件:");
            writer.println("- 交易类型: " + typeFilterCombo.getSelectedItem());
            writer.println("- 交易状态: " + statusFilterCombo.getSelectedItem());
            writer.println("- 开始日期: " + (dateFromField.getText().isEmpty() ? "未设置" : dateFromField.getText()));
            writer.println("- 结束日期: " + (dateToField.getText().isEmpty() ? "未设置" : dateToField.getText()));
            writer.println("- 搜索内容: " + (searchField.getText().isEmpty() ? "未设置" : searchField.getText()));
            writer.println();

            // 写入表头
            String[] columnNames = {
                    "交易编号", "用户信息", "交易类型", "源金额", "目标金额", "手续费",
                    "状态", "风险等级", "创建时间"
            };

            // 格式化表头
            String headerFormat = "%-15s %-20s %-10s %-15s %-15s %-10s %-8s %-8s %-20s";
            writer.println(String.format(headerFormat, (Object[]) columnNames));
            writer.println("-".repeat(100));

            // 写入数据行（跳过操作列和隐藏的ID列）
            for (int row = 0; row < transactionTableModel.getRowCount(); row++) {
                List<String> rowData = new ArrayList<>();

                // 获取每一列的数据（只取前9列，跳过操作列和隐藏的ID列）
                for (int col = 0; col < 9; col++) {
                    Object value = transactionTableModel.getValueAt(row, col);
                    rowData.add(value != null ? value.toString() : "");
                }

                // 格式化为对齐的文本
                String rowFormat = "%-15s %-20s %-10s %-15s %-15s %-10s %-8s %-8s %-20s";
                writer.println(String.format(rowFormat, rowData.toArray()));
            }

            // 写入统计信息
            writer.println();
            writer.println("-".repeat(100));
            writer.println("统计信息:");
            writer.println("总交易数: " + transactionTableModel.getRowCount() + " 条");
            writer.println("当前页码: 第 " + currentPage + " 页");
            writer.println("每页显示: " + pageSize + " 条");

            // 计算金额统计（如果可能）
            try {
                double totalFromAmount = 0;
                double totalToAmount = 0;
                double totalFee = 0;

                for (int row = 0; row < transactionTableModel.getRowCount(); row++) {
                    Object fromAmountObj = transactionTableModel.getValueAt(row, 3);
                    Object toAmountObj = transactionTableModel.getValueAt(row, 4);
                    Object feeObj = transactionTableModel.getValueAt(row, 5);

                    if (fromAmountObj instanceof String) {
                        String fromStr = (String) fromAmountObj;
                        String[] parts = fromStr.split(" ");
                        if (parts.length > 0) {
                            totalFromAmount += Double.parseDouble(parts[0]);
                        }
                    }

                    if (toAmountObj instanceof String) {
                        String toStr = (String) toAmountObj;
                        String[] parts = toStr.split(" ");
                        if (parts.length > 0) {
                            totalToAmount += Double.parseDouble(parts[0]);
                        }
                    }

                    if (feeObj instanceof String) {
                        String feeStr = (String) feeObj;
                        String[] parts = feeStr.split(" ");
                        if (parts.length > 0) {
                            totalFee += Double.parseDouble(parts[0]);
                        }
                    }
                }

                writer.println("源金额总计: " + String.format("%.2f", totalFromAmount));
                writer.println("目标金额总计: " + String.format("%.2f", totalToAmount));
                writer.println("手续费总计: " + String.format("%.2f", totalFee));
            } catch (Exception e) {
                writer.println("金额统计: 统计失败");
            }

            writer.println("=".repeat(100));

        } catch (Exception e) {
            throw new IOException("导出TXT文件失败: " + e.getMessage(), e);
        }
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "交易列表",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        // 表格列定义
        String[] columns = {
                "交易编号", "用户", "交易类型", "源金额", "目标金额", "手续费",
                "状态", "风险等级", "创建时间", "操作", "ID"
        };

        transactionTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9; // 操作列可点击
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 9) {
                    return ButtonData.class; // 操作列显示自定义对象
                }
                if (columnIndex == 10) {
                    return Integer.class; // ID列
                }
                return String.class;
            }
        };

        transactionTable = new JTable(transactionTableModel);
        transactionTable.setRowHeight(35);
        transactionTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        transactionTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(120); // 交易编号
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(120); // 用户
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 类型
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 源金额
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(120); // 目标金额
        transactionTable.getColumnModel().getColumn(5).setPreferredWidth(90);  // 手续费
        transactionTable.getColumnModel().getColumn(6).setPreferredWidth(90);  // 状态
        transactionTable.getColumnModel().getColumn(7).setPreferredWidth(90);  // 风险等级
        transactionTable.getColumnModel().getColumn(8).setPreferredWidth(150); // 创建时间
        transactionTable.getColumnModel().getColumn(9).setPreferredWidth(140); // 操作（增加宽度）
        transactionTable.getColumnModel().getColumn(10).setPreferredWidth(0);  // ID（隐藏）
        transactionTable.getColumnModel().getColumn(10).setMinWidth(0);
        transactionTable.getColumnModel().getColumn(10).setMaxWidth(0);

        // 设置操作列的渲染器和编辑器
        transactionTable.getColumnModel().getColumn(9).setCellRenderer(new OperationCellRenderer());
        transactionTable.getColumnModel().getColumn(9).setCellEditor(new OperationCellEditor());

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // 操作列渲染器
    class OperationCellRenderer extends JPanel implements TableCellRenderer {

        public OperationCellRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
            setOpaque(true);
        }

        private JLabel createButtonLabel(String text, Color bgColor) {
            JLabel label = new JLabel(text, SwingConstants.CENTER);
            label.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            label.setBackground(bgColor);
            label.setForeground(Color.WHITE); // 确保文字是白色
            label.setOpaque(true);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bgColor.darker(), 1),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)
            ));
            label.setPreferredSize(new Dimension(55, 24));

            return label;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            // 清除所有组件
            removeAll();

            // 设置背景色
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }

            // 获取状态文本
            String statusText = (String) table.getValueAt(row, 6);

            // 总是添加详情按钮
            JLabel detailLabel = createButtonLabel("详情", new Color(0, 122, 204));
            add(detailLabel);

            // 如果是处理中状态，添加审核按钮
            if ("处理中".equals(statusText)) {
                JLabel reviewLabel = createButtonLabel("审核", new Color(0, 153, 0));
                add(reviewLabel);
            }

            // 确保面板有合适的大小
            int buttonCount = getComponentCount();
            setPreferredSize(new Dimension(buttonCount * 65 + 10, 35));

            return this;
        }
    }

    // 操作列编辑器
    class OperationCellEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel buttonPanel;
        private String transactionNo;
        private int transactionId;
        private String currentStatus;

        public OperationCellEditor() {
            buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
            buttonPanel.setOpaque(true);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            // 清除面板
            buttonPanel.removeAll();

            // 获取当前行的交易编号、ID和状态
            transactionNo = (String) table.getValueAt(row, 0);
            transactionId = (Integer) table.getValueAt(row, 10); // ID在隐藏列
            String statusText = (String) table.getValueAt(row, 6);

            // 根据状态文本判断当前状态
            if ("处理中".equals(statusText)) {
                currentStatus = "PROCESSING";
            } else {
                currentStatus = "PROCESSED";
            }

            // 创建详情按钮（始终显示）
            JButton detailButton = createStyledButton("详情", new Color(0, 122, 204));
            detailButton.addActionListener(e -> {
                showTransactionDetail(transactionNo);
                stopCellEditing();
            });
            buttonPanel.add(detailButton);

            // 如果状态是处理中，创建审核按钮
            if ("PROCESSING".equals(currentStatus)) {
                JButton reviewButton = createStyledButton("审核", new Color(0, 153, 0));
                reviewButton.addActionListener(e -> {
                    showReviewDialog(transactionNo, transactionId);
                    stopCellEditing();
                });
                buttonPanel.add(reviewButton);
            }

            buttonPanel.setBackground(table.getSelectionBackground());
            int buttonCount = buttonPanel.getComponentCount();
            buttonPanel.setPreferredSize(new Dimension(buttonCount * 65 + 10, 35));
            return buttonPanel;
        }

        private JButton createStyledButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 1),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)
            ));
            button.setPreferredSize(new Dimension(55, 24));

            // 添加鼠标悬停效果
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(color.darker());
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(color);
                }
            });

            return button;
        }

        @Override
        public Object getCellEditorValue() {
            // 返回一个简单的字符串
            return "详情" + ("PROCESSING".equals(currentStatus) ? ",审核" : "");
        }

        @Override
        public boolean stopCellEditing() {
            fireEditingStopped();
            return true;
        }
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 分页信息
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pagePanel.setBackground(Color.WHITE);
        pageLabel = new JLabel("第 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        pagePanel.add(pageLabel);

        // 分页按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton prevButton = createStyledButton("上一页", blueButton);
        prevButton.setPreferredSize(new Dimension(80, 25));
        prevButton.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadTransactions();
            }
        });

        JButton nextButton = createStyledButton("下一页", blueButton);
        nextButton.setPreferredSize(new Dimension(80, 25));
        nextButton.addActionListener(e -> {
            currentPage++;
            loadTransactions();
        });

        buttonPanel.add(prevButton);
        buttonPanel.add(nextButton);

        panel.add(pagePanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadTransactions() {
        if (transactionTableModel == null) return;

        transactionTableModel.setRowCount(0);

        try {
            // 获取筛选条件
            String statusFilter = getSelectedStatus();
            String typeFilter = getSelectedType();
            String searchText = searchField.getText().trim();
            String dateFrom = dateFromField.getText().trim();
            String dateTo = dateToField.getText().trim();

            // 调用服务获取数据
            List<Map<String, Object>> transactions = TransactionAdminService.getAllTransactions(
                    currentPage, pageSize, statusFilter, typeFilter, dateFrom, dateTo);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            for (Map<String, Object> transaction : transactions) {
                Object[] row = new Object[11];

                row[0] = transaction.get("transaction_no");
                row[1] = transaction.get("username") + "(" + transaction.get("real_name") + ")";
                row[2] = transaction.get("type_display");
                row[3] = String.format("%.2f %s",
                        transaction.get("from_amount"),
                        transaction.get("from_currency"));
                row[4] = String.format("%.2f %s",
                        transaction.get("to_amount"),
                        transaction.get("to_currency"));
                row[5] = String.format("%.2f %s",
                        transaction.get("fee"),
                        transaction.get("from_currency"));

                String statusDisplay = (String) transaction.get("status_display");
                String status = (String) transaction.get("status");
                row[6] = statusDisplay;
                row[7] = transaction.get("risk_level_display");

                if (transaction.get("create_time") != null) {
                    row[8] = sdf.format(transaction.get("create_time"));
                } else {
                    row[8] = "";
                }

                // 操作列 - 生成按钮文本
                boolean showReviewButton = "PROCESSING".equals(status);
                row[9] = new ButtonData(showReviewButton); // 使用自定义对象

                row[10] = transaction.get("id");

                transactionTableModel.addRow(row);
            }

            updatePageInfo();

            // 强制刷新表格
            transactionTableModel.fireTableDataChanged();
            transactionTable.revalidate();
            transactionTable.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载交易数据失败: " + e.getMessage());
        }

    }

    // 添加一个内部类来存储按钮数据
    class ButtonData {
        private boolean showReviewButton;

        public ButtonData(boolean showReviewButton) {
            this.showReviewButton = showReviewButton;
        }

        public boolean isShowReviewButton() {
            return showReviewButton;
        }

        @Override
        public String toString() {
            return showReviewButton ? "详情,审核" : "详情";
        }
    }

    private void showReviewDialog(String transactionNo, int transactionId) {
        try {
            // 获取交易详情
            Map<String, Object> transaction = TransactionAdminService.getTransactionByNo(transactionNo);

            if (transaction == null) {
                JOptionPane.showMessageDialog(this, "找不到交易: " + transactionNo);
                return;
            }

            // 创建审核对话框
            JDialog reviewDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
                    "审核交易 - " + transactionNo, true);
            reviewDialog.setLayout(new BorderLayout(10, 10));
            reviewDialog.setSize(450, 400);
            reviewDialog.setLocationRelativeTo(this);

            // 主面板
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            mainPanel.setBackground(Color.WHITE);

            // 1. 交易信息面板 - 保持和货币兑换一样简单
            JPanel infoPanel = createTransactionInfoPanel(transaction);
            mainPanel.add(infoPanel, BorderLayout.NORTH);

            // 2. 审核操作面板 - 完全一样
            JPanel reviewPanel = createReviewActionPanel();
            mainPanel.add(reviewPanel, BorderLayout.CENTER);

            // 3. 按钮面板 - 完全一样
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            buttonPanel.setBackground(Color.WHITE);

            JButton approveButton = createDialogButton("通过审核", new Color(0, 153, 0));
            approveButton.setPreferredSize(new Dimension(120, 32));
            approveButton.addActionListener(e -> {
                processReview(transactionId, "APPROVE", reviewDialog);
            });

            JButton rejectButton = createDialogButton("拒绝审核", new Color(204, 0, 0));
            rejectButton.setPreferredSize(new Dimension(120, 32));
            rejectButton.addActionListener(e -> {
                processReview(transactionId, "REJECT", reviewDialog);
            });

            JButton cancelButton = createDialogButton("取消", new Color(150, 150, 150));
            cancelButton.setPreferredSize(new Dimension(100, 32));
            cancelButton.addActionListener(e -> reviewDialog.dispose());

            buttonPanel.add(approveButton);
            buttonPanel.add(rejectButton);
            buttonPanel.add(Box.createRigidArea(new Dimension(20, 0)));
            buttonPanel.add(cancelButton);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            reviewDialog.add(mainPanel);
            reviewDialog.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "打开审核对话框失败: " + e.getMessage());
        }
    }

    // 创建交易信息面板
    private JPanel createTransactionInfoPanel(Map<String, Object> transaction) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                "交易信息",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                new Color(0, 70, 140)
        ));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // 显示关键信息 - 保持和货币兑换一样
        int row = 0;
        addInfoRow(panel, gbc, row++, "交易编号:", transaction.get("transaction_no"));
        addInfoRow(panel, gbc, row++, "交易类型:", transaction.get("type_display"));
        addInfoRow(panel, gbc, row++, "源金额:",
                String.format("%.2f %s", transaction.get("from_amount"), transaction.get("from_currency")));
        addInfoRow(panel, gbc, row++, "目标金额:",
                String.format("%.2f %s", transaction.get("to_amount"), transaction.get("to_currency")));
        addInfoRow(panel, gbc, row++, "手续费:",
                String.format("%.2f %s", transaction.get("fee"), transaction.get("from_currency")));
        addInfoRow(panel, gbc, row++, "状态:",
                "<html><font color='blue'><b>" + transaction.get("status_display") + "</b></font></html>");

        // 不再显示跨境汇款额外信息，保持和货币兑换一致

        return panel;
    }

    // 创建审核操作面板
    private JPanel createReviewActionPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                "审核操作",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                new Color(0, 70, 140)
        ));
        panel.setBackground(Color.WHITE);

        // 备注区域
        JPanel notesPanel = new JPanel(new BorderLayout(5, 5));
        notesPanel.setBackground(Color.WHITE);

        JLabel notesLabel = new JLabel("审核备注（必填）:");
        notesLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        notesPanel.add(notesLabel, BorderLayout.NORTH);

        JTextArea notesArea = new JTextArea(4, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        notesArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(null);
        notesPanel.add(notesScroll, BorderLayout.CENTER);

        panel.add(notesPanel, BorderLayout.CENTER);

        // 将备注区域存储在面板中以便后续获取
        panel.putClientProperty("notesArea", notesArea);

        return panel;
    }


    // 处理审核操作
    private void processReview(int transactionId, String action, JDialog dialog) {
        try {
            // 获取备注内容
            JPanel reviewPanel = (JPanel) dialog.getContentPane().getComponent(0);
            JPanel actionPanel = (JPanel) ((BorderLayout)reviewPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            JTextArea notesArea = (JTextArea) actionPanel.getClientProperty("notesArea");

            String notes = notesArea.getText().trim();

            if (notes.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写审核备注");
                return;
            }

            // 确认操作
            String confirmMessage = "";
            String actionText = "";

            if ("APPROVE".equals(action)) {
                actionText = "通过审核";
                confirmMessage = "确定要通过此交易审核吗？";
            } else {
                actionText = "拒绝审核";
                confirmMessage = "确定要拒绝此交易审核吗？";
            }

            int confirm = JOptionPane.showConfirmDialog(dialog,
                    confirmMessage + "\n备注: " + notes,
                    "确认" + actionText,
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // 调用服务层方法
            boolean success = TransactionAdminService.reviewTransaction(
                    transactionId, adminId, action, notes, this);

            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        "交易已" + actionText + "！",
                        "操作成功",
                        JOptionPane.INFORMATION_MESSAGE);

                dialog.dispose();
                loadTransactions(); // 刷新表格

                // 播放成功提示音（可选）
                Toolkit.getDefaultToolkit().beep();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        actionText + "失败，请重试",
                        "操作失败",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "操作失败: " + e.getMessage());
        }
    }

    // 辅助方法：添加信息行
    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, Object value) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(labelComp, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel valueComp = new JLabel(value != null ? value.toString() : "");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(valueComp, gbc);
    }

    // 创建对话框按钮
    private JButton createDialogButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));

        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void showTransactionDetail(String transactionNo) {
        try {
            // 获取交易详细信息
            Map<String, Object> transaction = getTransactionByNo(transactionNo);
            if (transaction == null) {
                JOptionPane.showMessageDialog(this, "找不到指定的交易");
                return;
            }

            // 创建详情对话框
            JDialog detailDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "交易详情", true);
            detailDialog.setLayout(new BorderLayout(10, 10));
            detailDialog.setSize(600, 500);
            detailDialog.setLocationRelativeTo(this);

            // 创建详情面板
            JPanel detailPanel = new JPanel(new GridBagLayout());
            detailPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            detailPanel.setBackground(Color.WHITE);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.anchor = GridBagConstraints.WEST;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            int row = 0;

            // 基本交易信息
            addDetailRow(detailPanel, gbc, row++, "交易编号:", transaction.get("transaction_no"));
            addDetailRow(detailPanel, gbc, row++, "用户信息:",
                    transaction.get("username") + " (" + transaction.get("real_name") + ")");
            addDetailRow(detailPanel, gbc, row++, "交易类型:", transaction.get("type_display"));
            addDetailRow(detailPanel, gbc, row++, "源货币/金额:",
                    String.format("%.2f %s", transaction.get("from_amount"), transaction.get("from_currency")));
            addDetailRow(detailPanel, gbc, row++, "目标货币/金额:",
                    String.format("%.2f %s", transaction.get("to_amount"), transaction.get("to_currency")));
            addDetailRow(detailPanel, gbc, row++, "汇率:", transaction.get("exchange_rate"));
            addDetailRow(detailPanel, gbc, row++, "手续费:",
                    String.format("%.2f %s", transaction.get("fee"), transaction.get("from_currency")));
            addDetailRow(detailPanel, gbc, row++, "总金额:",
                    String.format("%.2f %s", transaction.get("total_amount"), transaction.get("from_currency")));
            addDetailRow(detailPanel, gbc, row++, "状态:", transaction.get("status_display"));
            addDetailRow(detailPanel, gbc, row++, "风险等级:", transaction.get("risk_level"));
            addDetailRow(detailPanel, gbc, row++, "创建时间:",
                    transaction.get("create_time") != null ? sdf.format(transaction.get("create_time")) : "");

            // 跨境汇款额外信息
            if ("跨境汇款".equals(transaction.get("type_display"))) {
                addDetailRow(detailPanel, gbc, row++, "收款人:", transaction.get("recipient_name"));
                addDetailRow(detailPanel, gbc, row++, "国家:", transaction.get("recipient_country"));
                addDetailRow(detailPanel, gbc, row++, "银行:", transaction.get("recipient_bank"));
                addDetailRow(detailPanel, gbc, row++, "账号:", transaction.get("recipient_account"));
            }

            // 管理员处理信息
            if (transaction.get("admin_name") != null) {
                addDetailRow(detailPanel, gbc, row++, "处理管理员:", transaction.get("admin_name"));
                addDetailRow(detailPanel, gbc, row++, "处理时间:",
                        transaction.get("processed_time") != null ? sdf.format(transaction.get("processed_time")) : "");
                addDetailRow(detailPanel, gbc, row++, "审核备注:", transaction.get("admin_notes"));
            }

            // 用户备注
            if (transaction.get("remark") != null && !((String)transaction.get("remark")).isEmpty()) {
                JTextArea remarkArea = new JTextArea((String)transaction.get("remark"));
                remarkArea.setEditable(false);
                remarkArea.setLineWrap(true);
                remarkArea.setWrapStyleWord(true);
                remarkArea.setBackground(new Color(245, 245, 245));

                gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.weightx = 1.0;
                gbc.weighty = 1.0;
                detailPanel.add(new JScrollPane(remarkArea), gbc);
            }

            JScrollPane scrollPane = new JScrollPane(detailPanel);
            detailDialog.add(scrollPane, BorderLayout.CENTER);

            // 关闭按钮
            JButton closeButton = new JButton("关闭");
            closeButton.setPreferredSize(new Dimension(100, 30));
            closeButton.addActionListener(e -> detailDialog.dispose());

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(closeButton);
            detailDialog.add(buttonPanel, BorderLayout.SOUTH);

            detailDialog.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "打开详情对话框失败: " + e.getMessage());
        }
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, Object value) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(labelComp, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel valueComp = new JLabel(value != null ? value.toString() : "");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(valueComp, gbc);
    }

    // 根据交易编号获取交易信息
    private Map<String, Object> getTransactionByNo(String transactionNo) {
        try {
            Map<String, Object> transaction = TransactionAdminService.getTransactionByNo(transactionNo);
            if (transaction == null || transaction.isEmpty()) {
                // 尝试从当前表格数据中获取
                for (int i = 0; i < transactionTable.getRowCount(); i++) {
                    String no = (String) transactionTable.getValueAt(i, 0);
                    if (transactionNo.equals(no)) {
                        // 从表格中构建基本信息
                        transaction = new HashMap<>();
                        transaction.put("transaction_no", no);
                        transaction.put("username", transactionTable.getValueAt(i, 1));
                        transaction.put("type_display", transactionTable.getValueAt(i, 2));
                        transaction.put("from_amount",
                                parseAmount((String) transactionTable.getValueAt(i, 3)));
                        transaction.put("from_currency",
                                getCurrencyFromString((String) transactionTable.getValueAt(i, 3)));
                        transaction.put("to_amount",
                                parseAmount((String) transactionTable.getValueAt(i, 4)));
                        transaction.put("to_currency",
                                getCurrencyFromString((String) transactionTable.getValueAt(i, 4)));
                        transaction.put("fee",
                                parseAmount((String) transactionTable.getValueAt(i, 5)));
                        transaction.put("status_display", transactionTable.getValueAt(i, 6));

                        // 从服务类获取完整信息
                        Map<String, Object> fullInfo = TransactionAdminService.getTransactionByNo(no);
                        if (fullInfo != null && !fullInfo.isEmpty()) {
                            transaction.putAll(fullInfo);
                        }
                        break;
                    }
                }
            }
            return transaction;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 辅助方法：从字符串中解析金额
    private BigDecimal parseAmount(String amountStr) {
        try {
            // 格式示例："1000.00 CNY"
            String[] parts = amountStr.split(" ");
            if (parts.length >= 1) {
                return new BigDecimal(parts[0]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    // 辅助方法：从字符串中获取货币代码
    private String getCurrencyFromString(String amountStr) {
        try {
            // 格式示例："1000.00 CNY"
            String[] parts = amountStr.split(" ");
            if (parts.length >= 2) {
                return parts[1];
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "CNY";
    }

    private void updatePageInfo() {
        String statusFilter = getSelectedStatus();
        String typeFilter = getSelectedType();
        String searchText = searchField.getText().trim();
        String dateFrom = dateFromField.getText().trim();
        String dateTo = dateToField.getText().trim();

        int total = TransactionAdminService.getTransactionCount(statusFilter, typeFilter, dateFrom, dateTo);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        pageLabel.setText(String.format("第 %d/%d 页，共 %d 条记录", currentPage, totalPages, total));

        // 如果当前页大于总页数，回到最后一页
        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
            loadTransactions();
        }
    }

    private String getSelectedStatus() {
        String selected = (String) statusFilterCombo.getSelectedItem();
        switch (selected) {
            case "待审核": return "PENDING";
            case "处理中": return "PROCESSING";
            case "成功": return "SUCCESS";
            case "失败": return "FAILED";
            case "已取消": return "CANCELLED";
            default: return null;
        }
    }

    private String getSelectedType() {
        String selected = (String) typeFilterCombo.getSelectedItem();
        switch (selected) {
            case "货币兑换": return "EXCHANGE";
            case "跨境汇款": return "TRANSFER";
            case "充值": return "DEPOSIT";
            case "提现": return "WITHDRAW";
            case "境内转账": return "DOMESTIC";
            default: return null;
        }
    }

    private void clearFilters() {
        searchField.setText("");
        statusFilterCombo.setSelectedIndex(0);
        typeFilterCombo.setSelectedIndex(0);
        dateFromField.setText("");
        dateToField.setText("");
        currentPage = 1;
        loadTransactions();
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 92, 174), 1));
        button.setFocusPainted(false);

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