package cn.edu.fzu.sm2023.zs.stuclient.panel.user;

import cn.edu.fzu.sm2023.zs.stuclient.entity.Currency;
import cn.edu.fzu.sm2023.zs.stuclient.service.CurrencyService;
import cn.edu.fzu.sm2023.zs.stuclient.service.TransactionService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

public class ForeignRemittancePanel extends JPanel {
    private int userId;
    private JFrame parentFrame;

    // 汇率相关组件
    private JComboBox<Currency> fromCurrencyCombo;
    private JComboBox<Currency> toCurrencyCombo;
    private JLabel exchangeRateLabel;

    // 汇款表单组件
    private JTextField amountField;
    private JLabel convertedAmountLabel;
    private JLabel fromCurrencyLabel;
    private JLabel toCurrencyLabel;

    // 收款信息组件
    private JTextField recipientNameField;
    private JComboBox<String> countryCombo;
    private JTextField bankNameField;
    private JTextField accountField;
    private JTextField swiftField;
    private JComboBox<String> purposeCombo;
    private JTextArea remarksArea;

    // 费用组件
    private JLabel feeLabel;
    private JLabel feeCurrencyLabel;
    private JLabel totalLabel;
    private JLabel totalCurrencyLabel;

    public ForeignRemittancePanel(int userId, JFrame parentFrame) {
        this.userId = userId;
        this.parentFrame = parentFrame;
        initUI();
        loadCurrencies();
    }

    private void initUI() {
        // 蓝色系颜色
        Color lightBlue = new Color(230, 240, 255);
        Color darkBlue = new Color(0, 70, 140);
        Color blueButton = new Color(0, 122, 204);
        Color borderBlue = new Color(180, 200, 240);

        setBackground(lightBlue);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // 1. 汇率计算面板
        mainPanel.add(createRatePanel(borderBlue, darkBlue));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 2. 汇款表单面板
        mainPanel.add(createFormPanel(borderBlue, darkBlue));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 3. 按钮面板
        mainPanel.add(createButtonPanel(blueButton));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 4. 注意事项面板
        mainPanel.add(createNoticePanel(borderBlue, darkBlue));

        add(new JScrollPane(mainPanel), BorderLayout.CENTER);
    }

    private JPanel createRatePanel(Color borderBlue, Color darkBlue) {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "汇率计算",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(Color.WHITE);

        // 源货币
        panel.add(new JLabel("源货币:", SwingConstants.RIGHT));
        fromCurrencyCombo = new JComboBox<>();
        fromCurrencyCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(fromCurrencyCombo);

        // 目标货币
        panel.add(new JLabel("目标货币:", SwingConstants.RIGHT));
        toCurrencyCombo = new JComboBox<>();
        toCurrencyCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(toCurrencyCombo);

        // 汇率显示
        panel.add(new JLabel("汇率:", SwingConstants.RIGHT));
        exchangeRateLabel = new JLabel("1 CNY = 0.138000 USD");
        exchangeRateLabel.setForeground(new Color(0, 102, 204));
        exchangeRateLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(exchangeRateLabel);

        // 更新汇率按钮
        JButton calculateRateButton = new JButton("更新汇率");
        calculateRateButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        calculateRateButton.setBackground(new Color(0, 122, 204));
        calculateRateButton.setForeground(Color.WHITE);
        panel.add(calculateRateButton);

        return panel;
    }

    private JPanel createFormPanel(Color borderBlue, Color darkBlue) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "汇款信息",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; // 水平填充

        int row = 0;

        // 汇款金额
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0; // 标签不需要扩展
        panel.add(new JLabel("汇款金额:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0; // 输入框需要扩展
        amountField = new JTextField();
        amountField.setText("100");
        amountField.setPreferredSize(new Dimension(200, 28));
        panel.add(amountField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0; // 货币标签不需要扩展
        fromCurrencyLabel = new JLabel("CNY");
        fromCurrencyLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(fromCurrencyLabel, gbc);

        row++;

        // 兑换金额
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("兑换金额:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        convertedAmountLabel = new JLabel("13.80");
        convertedAmountLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        convertedAmountLabel.setForeground(Color.BLUE);
        panel.add(convertedAmountLabel, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        toCurrencyLabel = new JLabel("USD");
        toCurrencyLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(toCurrencyLabel, gbc);

        row++;

        // 收款人姓名
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("收款人姓名:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        recipientNameField = new JTextField();
        recipientNameField.setPreferredSize(new Dimension(300, 28)); // 设置首选尺寸
        recipientNameField.setMinimumSize(new Dimension(200, 28));   // 设置最小尺寸
        panel.add(recipientNameField, gbc);
        gbc.gridwidth = 1;

        row++;

        // 收款国家
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("收款国家:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        countryCombo = new JComboBox<>(new String[]{
                "美国", "英国", "加拿大", "澳大利亚", "日本", "韩国",
                "德国", "法国", "新加坡", "香港", "台湾", "其他"
        });
        countryCombo.setSelectedItem("美国");
        countryCombo.setPreferredSize(new Dimension(300, 28));
        panel.add(countryCombo, gbc);
        gbc.gridwidth = 1;

        row++;

        // 收款银行
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("收款银行:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        bankNameField = new JTextField();
        bankNameField.setPreferredSize(new Dimension(300, 28));
        bankNameField.setMinimumSize(new Dimension(200, 28));
        panel.add(bankNameField, gbc);
        gbc.gridwidth = 1;

        row++;

        // 收款账号
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("收款账号:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        accountField = new JTextField();
        accountField.setPreferredSize(new Dimension(300, 28));
        accountField.setMinimumSize(new Dimension(200, 28));
        panel.add(accountField, gbc);
        gbc.gridwidth = 1;

        row++;

        // SWIFT代码
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel("SWIFT代码:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        swiftField = new JTextField();
        swiftField.setPreferredSize(new Dimension(300, 28));
        swiftField.setMinimumSize(new Dimension(200, 28));
        panel.add(swiftField, gbc);
        gbc.gridwidth = 1;

        row++;

        // 汇款用途
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("汇款用途:"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 2;
        purposeCombo = new JComboBox<>(new String[]{
                "学费", "生活费", "医疗费", "旅游", "商务", "购物", "其他"
        });
        purposeCombo.setSelectedItem("生活费");
        panel.add(purposeCombo, gbc);
        gbc.gridwidth = 1;

        row++;

        // 备注
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("备注:"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        remarksArea = new JTextArea(3, 20);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        JScrollPane remarksScroll = new JScrollPane(remarksArea);
        panel.add(remarksScroll, gbc);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        row++;

        // 手续费
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("手续费:"), gbc);

        gbc.gridx = 1;
        feeLabel = new JLabel("50.00");
        feeLabel.setForeground(Color.RED);
        feeLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(feeLabel, gbc);

        gbc.gridx = 2;
        feeCurrencyLabel = new JLabel("CNY");
        panel.add(feeCurrencyLabel, gbc);

        row++;

        // 总金额
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("总金额:"), gbc);

        gbc.gridx = 1;
        totalLabel = new JLabel("150.00");
        totalLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        totalLabel.setForeground(Color.BLUE);
        panel.add(totalLabel, gbc);

        gbc.gridx = 2;
        totalCurrencyLabel = new JLabel("CNY");
        totalCurrencyLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        panel.add(totalCurrencyLabel, gbc);

        // 监听器
        fromCurrencyCombo.addActionListener(e -> updateCurrencyLabels());
        toCurrencyCombo.addActionListener(e -> updateCurrencyLabels());
        amountField.addActionListener(e -> calculateRemittance());

        // 输入框设置蓝色边框
        amountField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        recipientNameField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        bankNameField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        accountField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        swiftField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));

        return panel;
    }

    private JPanel createButtonPanel(Color blueButton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panel.setBackground(Color.WHITE);

        JButton calculateButton = createStyledButton("计算费用", blueButton);
        calculateButton.addActionListener(e -> calculateRemittance());

        JButton submitButton = createStyledButton("提交汇款", blueButton);
        submitButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        submitButton.setBackground(new Color(0, 153, 0)); // 绿色提交按钮
        submitButton.addActionListener(e -> submitRemittance());

        JButton clearButton = createStyledButton("清空表单", new Color(180, 200, 240));
        clearButton.setForeground(new Color(0, 70, 140));
        clearButton.addActionListener(e -> clearForm());

        panel.add(clearButton);
        panel.add(calculateButton);
        panel.add(submitButton);

        return panel;
    }

    private JPanel createNoticePanel(Color borderBlue, Color darkBlue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "汇款注意事项",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(new Color(245, 250, 255));

        JTextArea noticeArea = new JTextArea();
        noticeArea.setEditable(false);
        noticeArea.setLineWrap(true);
        noticeArea.setWrapStyleWord(true);
        noticeArea.setBackground(new Color(245, 250, 255));
        noticeArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        noticeArea.setForeground(new Color(60, 60, 60));
        noticeArea.setText("注意事项：\n" +
                "1. 请确保收款人信息准确无误\n" +
                "2. 跨境汇款通常需要1-3个工作日\n" +
                "3. 汇款手续费为固定50元或汇款金额的1%（取较高者）\n" +
                "4. 单笔汇款最高限额为50,000元\n" +
                "5. 请保留汇款凭证以备查询\n" +
                "6. 如有问题请联系客服：400-123-4567");

        JScrollPane noticeScroll = new JScrollPane(noticeArea);
        noticeScroll.setBorder(null);
        panel.add(noticeScroll, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(100, 30));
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

    private void loadCurrencies() {
        java.util.List<Currency> currencies = CurrencyService.getAllCurrencies();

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
        updateCurrencyLabels();
        calculateRemittance();
    }

    private void updateExchangeRate() {
        Currency from = (Currency) fromCurrencyCombo.getSelectedItem();
        Currency to = (Currency) toCurrencyCombo.getSelectedItem();

        if (from != null && to != null) {
            BigDecimal rate = CurrencyService.getExchangeRate(from.getCode(), to.getCode());
            exchangeRateLabel.setText(String.format("1 %s = %.6f %s", from.getCode(), rate, to.getCode()));
        }
    }

    private void updateCurrencyLabels() {
        Currency from = (Currency) fromCurrencyCombo.getSelectedItem();
        Currency to = (Currency) toCurrencyCombo.getSelectedItem();

        if (from != null) {
            fromCurrencyLabel.setText(from.getCode());
            feeCurrencyLabel.setText(from.getCode());
            totalCurrencyLabel.setText(from.getCode());
        }
        if (to != null) {
            toCurrencyLabel.setText(to.getCode());
        }

        updateExchangeRate();
    }

    private void calculateRemittance() {
        try {
            Currency fromCurrency = (Currency) fromCurrencyCombo.getSelectedItem();
            Currency toCurrency = (Currency) toCurrencyCombo.getSelectedItem();

            if (fromCurrency == null || toCurrency == null) {
                return;
            }

            String amountStr = amountField.getText().trim();
            if (amountStr.isEmpty()) {
                return;
            }

            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }

            // 1. 获取汇率和手续费信息
            Map<String, BigDecimal> rateInfo = CurrencyService.getExchangeRateWithFee(
                    fromCurrency.getCode(), toCurrency.getCode());

            BigDecimal exchangeRate = rateInfo.get("rate");
            BigDecimal feePercentage = rateInfo.get("fee_percentage");
            BigDecimal minFee = rateInfo.get("min_fee");
            BigDecimal maxFee = rateInfo.get("max_fee");

            // 2. 计算兑换金额
            BigDecimal convertedAmount = amount.multiply(exchangeRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            convertedAmountLabel.setText(String.format("%.2f", convertedAmount));

            // 3. 计算手续费
            BigDecimal percentageFee = amount.multiply(feePercentage).setScale(2, BigDecimal.ROUND_HALF_UP);

            // 将最低手续费从CNY转换为源货币
            BigDecimal minFeeInSourceCurrency = minFee;
            if (!fromCurrency.getCode().equals("CNY")) {
                BigDecimal cnyToSourceRate = CurrencyService.getExchangeRate("CNY", fromCurrency.getCode());
                if (cnyToSourceRate != null && cnyToSourceRate.compareTo(BigDecimal.ZERO) > 0) {
                    minFeeInSourceCurrency = minFee.multiply(cnyToSourceRate).setScale(2, BigDecimal.ROUND_HALF_UP);
                }
            }

            // 手续费 = max(百分比手续费, 最低手续费)
            BigDecimal fee = percentageFee.max(minFeeInSourceCurrency);

            // 检查最高手续费限制
            if (maxFee.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal maxFeeInSourceCurrency = maxFee;
                if (!fromCurrency.getCode().equals("CNY")) {
                    BigDecimal cnyToSourceRate = CurrencyService.getExchangeRate("CNY", fromCurrency.getCode());
                    if (cnyToSourceRate != null && cnyToSourceRate.compareTo(BigDecimal.ZERO) > 0) {
                        maxFeeInSourceCurrency = maxFee.multiply(cnyToSourceRate).setScale(2, BigDecimal.ROUND_HALF_UP);
                    }
                }

                if (fee.compareTo(maxFeeInSourceCurrency) > 0) {
                    fee = maxFeeInSourceCurrency;
                }
            }

            // 4. 计算总金额
            BigDecimal total = amount.add(fee).setScale(2, BigDecimal.ROUND_HALF_UP);

            // 5. 更新显示
            feeLabel.setText(String.format("%.2f", fee));
            totalLabel.setText(String.format("%.2f", total));

        } catch (NumberFormatException e) {
            // 输入无效时不处理
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void submitRemittance() {
        try {
            Currency fromCurrency = (Currency) fromCurrencyCombo.getSelectedItem();
            Currency toCurrency = (Currency) toCurrencyCombo.getSelectedItem();

            // 验证输入
            if (amountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入汇款金额");
                return;
            }

            if (recipientNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入收款人姓名");
                return;
            }

            if (bankNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入收款银行");
                return;
            }

            if (accountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入收款账号");
                return;
            }

            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "汇款金额必须大于0");
                return;
            }

            // 获取汇率和兑换金额
            BigDecimal exchangeRate = CurrencyService.getExchangeRate(fromCurrency.getCode(), toCurrency.getCode());
            BigDecimal convertedAmount = amount.multiply(exchangeRate).setScale(2, BigDecimal.ROUND_HALF_UP);

            // 获取费用
            BigDecimal fee = new BigDecimal(feeLabel.getText());
            BigDecimal total = new BigDecimal(totalLabel.getText());

            // 确认信息
            int confirm = JOptionPane.showConfirmDialog(this,
                    createConfirmMessage(fromCurrency, toCurrency, amount, convertedAmount,
                            exchangeRate, fee, total),
                    "确认汇款",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // 执行汇款
            boolean success = TransactionService.executeForeignRemittance(
                    userId, fromCurrency, toCurrency, amount, convertedAmount,
                    exchangeRate, fee, recipientNameField.getText().trim(),
                    (String) countryCombo.getSelectedItem(), bankNameField.getText().trim(),
                    accountField.getText().trim(), (String) purposeCombo.getSelectedItem(),
                    swiftField.getText().trim(), remarksArea.getText().trim(),
                    parentFrame);

            if (success) {
                clearForm();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的金额");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "提交失败: " + e.getMessage());
        }
    }

    private String createConfirmMessage(Currency fromCurrency, Currency toCurrency,
                                        BigDecimal amount, BigDecimal convertedAmount,
                                        BigDecimal exchangeRate, BigDecimal fee, BigDecimal total) {
        return String.format(
                "请确认汇款信息：\n\n" +
                        "源货币：%s\n" +
                        "汇款金额：%s %s\n" +
                        "目标货币：%s\n" +
                        "兑换金额：%s %s\n" +
                        "汇率：1 %s = %.6f %s\n" +
                        "手续费：%s %s\n" +
                        "总金额：%s %s\n" +
                        "收款人：%s\n" +
                        "国家：%s\n" +
                        "银行：%s\n" +
                        "账号：%s\n\n" +
                        "确认提交汇款申请？",
                fromCurrency.getCode(),
                amount, fromCurrency.getCode(),
                toCurrency.getCode(),
                convertedAmount, toCurrency.getCode(),
                fromCurrency.getCode(), exchangeRate, toCurrency.getCode(),
                fee, fromCurrency.getCode(),
                total, fromCurrency.getCode(),
                recipientNameField.getText().trim(),
                countryCombo.getSelectedItem(),
                bankNameField.getText().trim(),
                accountField.getText().trim()
        );
    }

    private void clearForm() {
        amountField.setText("100");
        recipientNameField.setText("");
        bankNameField.setText("");
        accountField.setText("");
        swiftField.setText("");
        remarksArea.setText("");
        feeLabel.setText("50.00");
        totalLabel.setText("0.00");
        convertedAmountLabel.setText("0.00");
    }
}