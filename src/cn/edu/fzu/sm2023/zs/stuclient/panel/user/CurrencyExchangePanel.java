package cn.edu.fzu.sm2023.zs.stuclient.panel.user;

import cn.edu.fzu.sm2023.zs.stuclient.entity.Currency;
import cn.edu.fzu.sm2023.zs.stuclient.service.CurrencyService;
import cn.edu.fzu.sm2023.zs.stuclient.service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;
import java.util.Vector;

public class CurrencyExchangePanel extends JPanel {
    private int userId;
    private JFrame parentFrame;

    private JComboBox<Currency> fromCurrencyCombo;
    private JComboBox<Currency> toCurrencyCombo;
    private JTextField amountField;
    private JLabel resultLabel;
    private JLabel rateLabel;
    private DefaultTableModel rateTableModel;

    public CurrencyExchangePanel(int userId, JFrame parentFrame) {
        this.userId = userId;
        this.parentFrame = parentFrame;
        initUI();
        loadCurrencies();
    }

    private void initUI() {
        // 蓝色系颜色
        Color mainBlue = new Color(0, 102, 204);
        Color lightBlue = new Color(230, 240, 255);
        Color darkBlue = new Color(0, 70, 140);
        Color blueButton = new Color(0, 122, 204);
        Color borderBlue = new Color(180, 200, 240);

        setBackground(lightBlue);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 创建主面板（带蓝色边框）
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // 表单面板
        JPanel formPanel = createFormPanel(borderBlue);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(formPanel, gbc);

        // 按钮面板
        JPanel buttonPanel = createButtonPanel(blueButton);
        gbc.gridy = 1; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        // 汇率表格
        JPanel ratePanel = createRateTablePanel(borderBlue, darkBlue);
        gbc.gridy = 2; gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        mainPanel.add(ratePanel, gbc);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(mainPanel, gbc);

        loadCurrencies();
    }

    private JPanel createButtonPanel(Color blueButton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(Color.WHITE);

        JButton calculateButton = createBlueButton("计算", blueButton);
        calculateButton.addActionListener(e -> calculateExchange());

        JButton exchangeButton = createBlueButton("立即兑换", blueButton);
        exchangeButton.addActionListener(e -> performExchange());

        panel.add(calculateButton);
        panel.add(exchangeButton);

        return panel;
    }

    private JPanel createRateTablePanel(Color borderBlue, Color darkBlue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "实时汇率表 (相对于CNY)",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(Color.WHITE);

        // 创建表格
        String[] columns = {"货币代码", "货币名称", "符号", "汇率", "国家"};
        DefaultTableModel rateTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable rateTable = new JTable(rateTableModel);
        rateTable.setRowHeight(25);
        rateTable.getTableHeader().setBackground(new Color(240, 248, 255));
        rateTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        rateTable.setGridColor(borderBlue);

        // 加载数据
        loadRateTable(rateTableModel);

        JScrollPane scrollPane = new JScrollPane(rateTable);
        scrollPane.setPreferredSize(new Dimension(800, 150));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JButton createBlueButton(String text, Color blueButton) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        button.setPreferredSize(new Dimension(100, 32));
        button.setBackground(blueButton);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 92, 174), 1));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 92, 174));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(blueButton);
            }
        });

        return button;
    }

    private void loadRateTable(DefaultTableModel rateTableModel) {
        try {
            String sql = "SELECT code, name, symbol, exchange_rate, country FROM currency WHERE is_active = 1 ORDER BY sort_order";
            ResultSet rs = cn.edu.fzu.sm2023.zs.stuclient.db.DB.runQuery(sql);
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("code"));
                row.add(rs.getString("name"));
                row.add(rs.getString("symbol"));
                row.add(rs.getBigDecimal("exchange_rate"));
                row.add(rs.getString("country"));
                rateTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel createFormPanel(Color borderBlue) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("微软雅黑", Font.PLAIN, 13);
        Font valueFont = new Font("微软雅黑", Font.PLAIN, 13);

        int row = 0;

        // 从货币
        gbc.gridx = 0; gbc.gridy = row;
        JLabel fromLabel = new JLabel("从货币:");
        fromLabel.setFont(labelFont);
        panel.add(fromLabel, gbc);

        gbc.gridx = 1;
        fromCurrencyCombo = new JComboBox<>();
        fromCurrencyCombo.setFont(valueFont);
        fromCurrencyCombo.setPreferredSize(new Dimension(150, 28));
        fromCurrencyCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(fromCurrencyCombo, gbc);

        row++;

        // 到货币
        gbc.gridx = 0; gbc.gridy = row;
        JLabel toLabel = new JLabel("到货币:");
        toLabel.setFont(labelFont);
        panel.add(toLabel, gbc);

        gbc.gridx = 1;
        toCurrencyCombo = new JComboBox<>();
        toCurrencyCombo.setFont(valueFont);
        toCurrencyCombo.setPreferredSize(new Dimension(150, 28));
        toCurrencyCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(toCurrencyCombo, gbc);

        row++;

        // 金额
        gbc.gridx = 0; gbc.gridy = row;
        JLabel amountLabel = new JLabel("金额:");
        amountLabel.setFont(labelFont);
        panel.add(amountLabel, gbc);

        gbc.gridx = 1;
        amountField = new JTextField();
        amountField.setFont(valueFont);
        amountField.setPreferredSize(new Dimension(150, 28));
        amountField.setText("100");
        amountField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        panel.add(amountField, gbc);

        row++;

        // 汇率显示 - 这里创建 rateLabel
        gbc.gridx = 0; gbc.gridy = row;
        JLabel rateTextLabel = new JLabel("汇率:");
        rateTextLabel.setFont(labelFont);
        panel.add(rateTextLabel, gbc);

        gbc.gridx = 1;
        rateLabel = new JLabel("请选择货币"); // 初始化 rateLabel
        rateLabel.setFont(valueFont);
        rateLabel.setForeground(new Color(0, 102, 204)); // 蓝色
        panel.add(rateLabel, gbc);

        row++;

        // 兑换结果
        gbc.gridx = 0; gbc.gridy = row;
        JLabel resultTextLabel = new JLabel("兑换结果:");
        resultTextLabel.setFont(labelFont);
        panel.add(resultTextLabel, gbc);

        gbc.gridx = 1;
        resultLabel = new JLabel("0.00");
        resultLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        resultLabel.setForeground(new Color(0, 150, 0)); // 绿色
        panel.add(resultLabel, gbc);

        return panel;
    }

    private void loadCurrencies() {
        List<Currency> currencies = CurrencyService.getAllCurrencies();

        for (Currency currency : currencies) {
            fromCurrencyCombo.addItem(currency);
            toCurrencyCombo.addItem(currency);
        }

        // 设置默认值
        for (int i = 0; i < fromCurrencyCombo.getItemCount(); i++) {
            if (fromCurrencyCombo.getItemAt(i).getCode().equals("CNY")) {
                fromCurrencyCombo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < toCurrencyCombo.getItemCount(); i++) {
            if (toCurrencyCombo.getItemAt(i).getCode().equals("USD")) {
                toCurrencyCombo.setSelectedIndex(i);
                break;
            }
        }

        updateExchangeRate();
    }

    private void loadRateTable() {
        try {
            String sql = "SELECT code, name, symbol, exchange_rate, country FROM currency WHERE is_active = 1 ORDER BY sort_order";
            ResultSet rs = cn.edu.fzu.sm2023.zs.stuclient.db.DB.runQuery(sql);
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("code"));
                row.add(rs.getString("name"));
                row.add(rs.getString("symbol"));
                row.add(rs.getBigDecimal("exchange_rate"));
                row.add(rs.getString("country"));
                rateTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateExchangeRate() {
        Currency from = (Currency) fromCurrencyCombo.getSelectedItem();
        Currency to = (Currency) toCurrencyCombo.getSelectedItem();

        if (from != null && to != null) {
            BigDecimal rate = CurrencyService.getExchangeRate(from.getCode(), to.getCode());
            rateLabel.setText(String.format("1 %s = %.6f %s", from.getCode(), rate, to.getCode()));
        }
    }

    private void calculateExchange() {
        try {
            Currency from = (Currency) fromCurrencyCombo.getSelectedItem();
            Currency to = (Currency) toCurrencyCombo.getSelectedItem();

            if (from == null || to == null) {
                JOptionPane.showMessageDialog(this, "请选择货币");
                return;
            }

            String amountStr = amountField.getText().trim();
            if (amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入金额");
                return;
            }

            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "金额必须大于0");
                return;
            }

            // 计算汇率和结果
            BigDecimal rate = CurrencyService.getExchangeRate(from.getCode(), to.getCode());
            BigDecimal result = CurrencyService.convertAmount(amount, from.getCode(), to.getCode());

            resultLabel.setText(String.format("%s %s = %s %s",
                    from.getSymbol() != null ? from.getSymbol() : from.getCode(),
                    amount,
                    to.getSymbol() != null ? to.getSymbol() : to.getCode(),
                    result));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的金额");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "计算失败: " + e.getMessage());
        }
    }

    private void performExchange() {
        try {
            Currency from = (Currency) fromCurrencyCombo.getSelectedItem();
            Currency to = (Currency) toCurrencyCombo.getSelectedItem();

            if (from == null || to == null) {
                JOptionPane.showMessageDialog(this, "请选择货币");
                return;
            }

            String amountStr = amountField.getText().trim();
            if (amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入金额");
                return;
            }

            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "金额必须大于0");
                return;
            }

            // 确认兑换
            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("确认兑换 %s %s 为 %s？", amount, from.getCode(), to.getCode()),
                    "确认兑换",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // 计算汇率和结果
            BigDecimal rate = CurrencyService.getExchangeRate(from.getCode(), to.getCode());
            BigDecimal result = CurrencyService.convertAmount(amount, from.getCode(), to.getCode());

            // 执行兑换
            boolean success = TransactionService.executeCurrencyExchange(
                    userId, from, to, amount, result, rate, parentFrame);

            if (success) {
                // 清空输入
                amountField.setText("");
                resultLabel.setText("0.00");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的金额");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "兑换失败: " + e.getMessage());
        }
    }
}