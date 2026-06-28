package cn.edu.fzu.sm2023.zs.stuclient.panel.user;

import cn.edu.fzu.sm2023.zs.stuclient.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class UserInfoPanel extends JPanel {
    private int userId;
    private boolean editMode = false;

    // 显示标签
    private JLabel usernameLabel;
    private JLabel realNameLabel;
    private JLabel emailLabel;
    private JLabel phoneLabel;
    private JLabel countryLabel;
    private JLabel currencyLabel;
    private JLabel balanceLabel;
    private JLabel lastLoginLabel;

    // 可编辑字段
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> countryCombo;
    private JComboBox<String> currencyCombo;

    // 按钮
    private JButton editButton;
    private JButton saveButton;
    private JButton cancelButton;

    public UserInfoPanel(int userId) {
        this.userId = userId;
        initUI();
        loadUserInfo();
        setEditMode(false); // 初始为查看模式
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
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // 顶部：标题和按钮
        mainPanel.add(createTopPanel(blueButton, darkBlue), BorderLayout.NORTH);

        // 中部：左右分栏
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(createBasicInfoCard(borderBlue, darkBlue));
        centerPanel.add(createAccountInfoCard(borderBlue, darkBlue));
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 底部：说明
        mainPanel.add(createBottomPanel(borderBlue, darkBlue), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        loadUserInfo();
        setEditMode(false);
    }


    private JPanel createTopPanel(Color blueButton, Color darkBlue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("个人信息中心");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(darkBlue);
        panel.add(titleLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        editButton = createStyledButton("编辑信息", blueButton);
        editButton.addActionListener(e -> setEditMode(true));

        saveButton = createStyledButton("保存", new Color(0, 153, 0));
        saveButton.addActionListener(e -> saveUserInfo());

        cancelButton = createStyledButton("取消", new Color(180, 200, 240));
        cancelButton.setForeground(darkBlue);
        cancelButton.addActionListener(e -> {
            setEditMode(false);
            loadUserInfo();
        });

        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }


    private JPanel createBasicInfoCard(Color borderBlue, Color darkBlue) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);

        JLabel cardTitle = new JLabel("基本信息");
        cardTitle.setFont(new Font("微软雅黑", Font.BOLD, 15));
        cardTitle.setForeground(darkBlue);
        cardTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(cardTitle, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("微软雅黑", Font.PLAIN, 13);
        Font valueFont = new Font("微软雅黑", Font.PLAIN, 13);

        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.weighty = 0; // 不要垂直权重
        JLabel usernameLabelText = new JLabel("用户名:");
        usernameLabelText.setFont(labelFont);
        formPanel.add(usernameLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        usernameLabel = new JLabel();
        usernameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        usernameLabel.setForeground(new Color(0, 100, 200));
        formPanel.add(usernameLabel, gbc);

        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel realNameLabelText = new JLabel("真实姓名:");
        realNameLabelText.setFont(labelFont);
        formPanel.add(realNameLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        realNameLabel = new JLabel();
        realNameLabel.setFont(valueFont);
        formPanel.add(realNameLabel, gbc);

        // 邮箱
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel emailLabelText = new JLabel("邮箱:");
        emailLabelText.setFont(labelFont);
        formPanel.add(emailLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        emailLabel = new JLabel();
        emailLabel.setFont(valueFont);
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;  // 跨两列
        gbc.weightx = 1.0;  // 增加权重
        gbc.fill = GridBagConstraints.HORIZONTAL;  // 水平填充
        emailField = new JTextField();
        emailField.setFont(valueFont);
        emailField.setVisible(false);
        formPanel.add(emailField, gbc);

        // 手机号
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel phoneLabelText = new JLabel("手机号:");
        phoneLabelText.setFont(labelFont);
        formPanel.add(phoneLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        phoneLabel = new JLabel();
        phoneLabel.setFont(valueFont);
        formPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        phoneField = new JTextField();
        phoneField.setFont(valueFont);
        phoneField.setVisible(false);
        formPanel.add(phoneField, gbc);

        // 国家
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0;
        JLabel countryLabelText = new JLabel("国家:");
        countryLabelText.setFont(labelFont);
        formPanel.add(countryLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        countryLabel = new JLabel();
        countryLabel.setFont(valueFont);
        formPanel.add(countryLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        countryCombo = new JComboBox<>(new String[]{
                "中国", "美国", "英国", "加拿大", "澳大利亚", "日本", "韩国",
                "德国", "法国", "新加坡", "香港", "台湾", "其他"
        });
        countryCombo.setFont(valueFont);
        countryCombo.setPreferredSize(new Dimension(200, 28));
        countryCombo.setVisible(false);
        formPanel.add(countryCombo, gbc);

        // 默认货币
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0;
        JLabel currencyLabelText = new JLabel("默认货币:");
        currencyLabelText.setFont(labelFont);
        formPanel.add(currencyLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        currencyLabel = new JLabel();
        currencyLabel.setFont(valueFont);
        formPanel.add(currencyLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        currencyCombo = new JComboBox<>(new String[]{
                "CNY", "USD", "EUR", "JPY", "GBP", "HKD", "KRW", "AUD", "CAD", "SGD"
        });
        currencyCombo.setFont(valueFont);
        currencyCombo.setPreferredSize(new Dimension(150, 28));
        currencyCombo.setVisible(false);
        formPanel.add(currencyCombo, gbc);

        // 关键修改：添加一个填充组件到最底部，把内容往上推
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        gbc.weighty = 1.0; // 给这个组件所有剩余的垂直空间
        gbc.fill = GridBagConstraints.VERTICAL;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        formPanel.add(filler, gbc);

        // 为可编辑字段设置蓝色边框
        emailField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        phoneField.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        countryCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        currencyCombo.setBorder(BorderFactory.createLineBorder(borderBlue, 1));

        card.add(formPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createAccountInfoCard(Color borderBlue, Color darkBlue) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);

        JLabel cardTitle = new JLabel("账户信息");
        cardTitle.setFont(new Font("微软雅黑", Font.BOLD, 15));
        cardTitle.setForeground(darkBlue);
        cardTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(cardTitle, BorderLayout.NORTH);

        // 信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("微软雅黑", Font.PLAIN, 13);
        Font valueFont = new Font("微软雅黑", Font.PLAIN, 13);

        // 账户余额
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel balanceLabelText = new JLabel("账户余额:");
        balanceLabelText.setFont(new Font("微软雅黑", Font.BOLD, 14));
        infoPanel.add(balanceLabelText, gbc);

        gbc.gridx = 1;
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        balanceLabel.setForeground(new Color(0, 150, 0));
        infoPanel.add(balanceLabel, gbc);

        // 最后登录时间
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lastLoginLabelText = new JLabel("最后登录:");
        lastLoginLabelText.setFont(labelFont);
        infoPanel.add(lastLoginLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        lastLoginLabel = new JLabel();
        lastLoginLabel.setFont(valueFont);
        infoPanel.add(lastLoginLabel, gbc);

        // 用户ID
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel userIdLabelText = new JLabel("用户ID:");
        userIdLabelText.setFont(labelFont);
        infoPanel.add(userIdLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel userIdValue = new JLabel(String.valueOf(userId));
        userIdValue.setFont(valueFont);
        infoPanel.add(userIdValue, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel statusLabelText = new JLabel("账户状态:");
        statusLabelText.setFont(labelFont);
        infoPanel.add(statusLabelText, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel statusValue = new JLabel("正常");
        statusValue.setFont(valueFont);
        statusValue.setForeground(new Color(0, 150, 0));
        infoPanel.add(statusValue, gbc);

        // 添加一些空白区域
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        infoPanel.add(Box.createVerticalGlue(), gbc);

        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBottomPanel(Color borderBlue, Color darkBlue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "使用说明",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));
        panel.setBackground(new Color(245, 250, 255));

        JTextArea notesArea = new JTextArea();
        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBackground(new Color(245, 250, 255));
        notesArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        notesArea.setForeground(new Color(60, 60, 60));
        notesArea.setText("使用说明：\n" +
                "• 用户名和真实姓名注册后不可修改\n" +
                "• 修改邮箱或手机号后需要重新验证\n" +
                "• 账户余额如有问题请联系客服\n" +
                "• 客服电话：400-123-4567（工作日 9:00-18:00）");

        panel.add(notesArea, BorderLayout.CENTER);
        return panel;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(90, 30));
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

    private void loadUserInfo() {
        Map<String, String> userInfo = UserService.getUserInfo(userId);

        if (userInfo != null) {
            usernameLabel.setText(userInfo.getOrDefault("username", ""));
            realNameLabel.setText(userInfo.getOrDefault("real_name", ""));

            // 显示标签的值
            emailLabel.setText(userInfo.getOrDefault("email", ""));
            phoneLabel.setText(userInfo.getOrDefault("phone", ""));
            countryLabel.setText(userInfo.getOrDefault("country", ""));
            currencyLabel.setText(userInfo.getOrDefault("default_currency", ""));
            balanceLabel.setText(userInfo.getOrDefault("account_balance", "0.00") + " " +
                    userInfo.getOrDefault("default_currency", ""));
            lastLoginLabel.setText(userInfo.getOrDefault("last_login", "从未登录"));

            // 设置编辑字段的值
            emailField.setText(userInfo.getOrDefault("email", ""));
            phoneField.setText(userInfo.getOrDefault("phone", ""));

            String country = userInfo.getOrDefault("country", "");
            if (country != null && !country.isEmpty()) {
                countryCombo.setSelectedItem(country);
            }

            String currency = userInfo.getOrDefault("default_currency", "");
            if (currency != null && !currency.isEmpty()) {
                currencyCombo.setSelectedItem(currency);
            }
        }
    }

    private void setEditMode(boolean edit) {
        this.editMode = edit;

        // 切换显示/隐藏
        emailLabel.setVisible(!edit);
        phoneLabel.setVisible(!edit);
        countryLabel.setVisible(!edit);
        currencyLabel.setVisible(!edit);

        emailField.setVisible(edit);
        phoneField.setVisible(edit);
        countryCombo.setVisible(edit);
        currencyCombo.setVisible(edit);

        // 切换按钮状态
        editButton.setVisible(!edit);
        saveButton.setVisible(edit);
        cancelButton.setVisible(edit);

        // 重新布局
        revalidate();
        repaint();
    }

    private void saveUserInfo() {
        try {
            // 验证输入
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "邮箱不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "手机号不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 更新数据库
            boolean success = updateUserInfo(email, phone,
                    (String) countryCombo.getSelectedItem(),
                    (String) currencyCombo.getSelectedItem());

            if (success) {
                JOptionPane.showMessageDialog(this, "个人信息更新成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                setEditMode(false);
                loadUserInfo(); // 重新加载显示最新数据
            } else {
                JOptionPane.showMessageDialog(this, "更新失败，请重试", "错误", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean updateUserInfo(String email, String phone, String country, String currency) {
        try {
            String sql = "UPDATE user SET email = ?, phone = ?, country = ?, default_currency = ?, update_time = NOW() WHERE id = ?";

            java.sql.PreparedStatement pstmt = cn.edu.fzu.sm2023.zs.stuclient.db.DB.getConn().prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, phone);
            pstmt.setString(3, country);
            pstmt.setString(4, currency);
            pstmt.setInt(5, userId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}