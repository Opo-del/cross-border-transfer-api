package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRegisterDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField realNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField countryField;
    private JComboBox<String> currencyCombo;

    public UserRegisterDialog(JFrame parent) {
        super(parent, "用户注册", true);
        initUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        // 定义颜色
        Color lightBlue = new Color(230, 240, 255);
        Color darkBlue = new Color(0, 70, 140);
        Color borderBlue = new Color(180, 200, 240);
        Color buttonBlue = new Color(0, 122, 204);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("新用户注册", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(darkBlue);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // 用户名
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel usernameLabel = new JLabel("用户名*:");
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        usernameField.setToolTipText("请输入3-20位的用户名（字母、数字、下划线）");
        formPanel.add(usernameField, gbc);

        // 密码
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("密码*:");
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        passwordField.setToolTipText("请输入6-20位的密码");
        formPanel.add(passwordField, gbc);

        // 确认密码
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel confirmPasswordLabel = new JLabel("确认密码*:");
        confirmPasswordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(confirmPasswordLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        confirmPasswordField.setToolTipText("请再次输入密码");
        formPanel.add(confirmPasswordField, gbc);

        // 真实姓名
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel realNameLabel = new JLabel("真实姓名:");
        realNameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(realNameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        realNameField = new JTextField(20);
        realNameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        realNameField.setToolTipText("请输入真实姓名（可选）");
        formPanel.add(realNameField, gbc);

        // 邮箱
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel emailLabel = new JLabel("邮箱*:");
        emailLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        emailField = new JTextField(20);
        emailField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        emailField.setToolTipText("请输入有效的邮箱地址");
        formPanel.add(emailField, gbc);

        // 手机号
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel phoneLabel = new JLabel("手机号:");
        phoneLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(phoneLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        phoneField = new JTextField(20);
        phoneField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        phoneField.setToolTipText("请输入手机号（可选）");
        formPanel.add(phoneField, gbc);

        // 国家
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel countryLabel = new JLabel("国家:");
        countryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(countryLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        countryField = new JTextField(20);
        countryField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        countryField.setToolTipText("请输入国家（可选）");
        formPanel.add(countryField, gbc);

        // 默认货币
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel currencyLabel = new JLabel("默认货币:");
        currencyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(currencyLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        currencyCombo = new JComboBox<>(new String[]{"CNY", "USD", "EUR", "GBP", "JPY"});
        currencyCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        currencyCombo.setToolTipText("选择您的默认货币");
        formPanel.add(currencyCombo, gbc);

        // 提示信息
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel("* 为必填项");
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        hintLabel.setForeground(Color.GRAY);
        formPanel.add(hintLabel, gbc);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderBlue, 1));
        scrollPane.setPreferredSize(new Dimension(500, 350));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        cancelButton.setPreferredSize(new Dimension(100, 32));
        cancelButton.addActionListener(e -> dispose());

        JButton registerButton = new JButton("注册");
        registerButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        registerButton.setPreferredSize(new Dimension(100, 32));
        registerButton.setBackground(buttonBlue);
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(new RegisterAction());

        buttonPanel.add(cancelButton);
        buttonPanel.add(registerButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        setSize(550, 500);
    }

    private class RegisterAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // 获取输入值
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
                String realName = realNameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String country = countryField.getText().trim();
                String defaultCurrency = (String) currencyCombo.getSelectedItem();

                // 验证输入
                if (!validateInput(username, password, confirmPassword, email, realName)) {
                    return;
                }

                // 检查用户名是否已存在
                if (isUsernameExists(username)) {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "用户名已存在，请选择其他用户名", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 检查邮箱是否已存在
                if (isEmailExists(email)) {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "邮箱已被注册，请使用其他邮箱", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 插入数据库
                if (insertUser(username, password, realName, email, phone, country, defaultCurrency)) {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "注册成功！\n请使用注册的用户名和密码登录。", "注册成功", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "注册失败，请重试", "错误", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(UserRegisterDialog.this,
                        "注册过程中发生错误：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }

        private boolean validateInput(String username, String password, String confirmPassword,
                                      String email, String realName) {
            // 验证用户名
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this, "请输入用户名");
                usernameField.requestFocus();
                return false;
            }
            if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this,
                        "用户名格式不正确！\n要求：3-20位，只能包含字母、数字、下划线");
                usernameField.requestFocus();
                return false;
            }

            // 验证密码
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this, "请输入密码");
                passwordField.requestFocus();
                return false;
            }
            if (password.length() < 6 || password.length() > 20) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this,
                        "密码长度应为6-20位");
                passwordField.requestFocus();
                return false;
            }

            // 验证确认密码
            if (confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this, "请确认密码");
                confirmPasswordField.requestFocus();
                return false;
            }
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this,
                        "两次输入的密码不一致");
                confirmPasswordField.requestFocus();
                confirmPasswordField.setText("");
                return false;
            }

            // 验证邮箱
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this, "请输入邮箱");
                emailField.requestFocus();
                return false;
            }
            if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                JOptionPane.showMessageDialog(UserRegisterDialog.this,
                        "邮箱格式不正确");
                emailField.requestFocus();
                return false;
            }

            // 验证真实姓名（可选，但如果填写则需要验证）
            if (!realName.isEmpty()) {
                if (realName.length() < 2 || realName.length() > 20) {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "真实姓名长度应为2-20位");
                    realNameField.requestFocus();
                    return false;
                }
                // 验证真实姓名是否只包含中文、字母、空格和点号
                if (!realName.matches("^[\\u4e00-\\u9fa5a-zA-Z·.\\s]+$")) {
                    JOptionPane.showMessageDialog(UserRegisterDialog.this,
                            "真实姓名只能包含中文、字母、空格和点号");
                    realNameField.requestFocus();
                    return false;
                }
            }

            return true;
        }

        private boolean isUsernameExists(String username) {
            String sql = "SELECT COUNT(*) as count FROM user WHERE username = ?";
            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        }

        private boolean isEmailExists(String email) {
            String sql = "SELECT COUNT(*) as count FROM user WHERE email = ?";
            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        }

        private boolean insertUser(String username, String password, String realName,
                                   String email, String phone, String country, String defaultCurrency) {
            String sql = "INSERT INTO user (username, password, real_name, email, phone, country, " +
                    "default_currency, status, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', NOW())";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.setString(3, realName.isEmpty() ? null : realName);
                pstmt.setString(4, email);
                pstmt.setString(5, phone.isEmpty() ? null : phone);
                pstmt.setString(6, country.isEmpty() ? null : country);
                pstmt.setString(7, defaultCurrency);

                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    // 为新用户初始化账户余额
                    initUserAccount(username);
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        }

        private void initUserAccount(String username) {
            // 获取用户ID
            String getUserIdSql = "SELECT id FROM user WHERE username = ?";
            try (PreparedStatement pstmt = DB.getConn().prepareStatement(getUserIdSql)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int userId = rs.getInt("id");

                    // 为默认货币创建初始余额（0元）
                    String getCurrencySql = "SELECT code FROM currency WHERE status = 'ENABLED'";
                    try (PreparedStatement currencyStmt = DB.getConn().prepareStatement(getCurrencySql)) {
                        ResultSet currencyRs = currencyStmt.executeQuery();

                        String insertBalanceSql = "INSERT INTO user_balance (user_id, currency, balance, create_time, update_time) " +
                                "VALUES (?, ?, 0.00, NOW(), NOW())";
                        try (PreparedStatement balanceStmt = DB.getConn().prepareStatement(insertBalanceSql)) {
                            while (currencyRs.next()) {
                                String currencyCode = currencyRs.getString("code");
                                balanceStmt.setInt(1, userId);
                                balanceStmt.setString(2, currencyCode);
                                balanceStmt.addBatch();
                            }
                            balanceStmt.executeBatch();
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.err.println("初始化用户账户余额失败，但不影响注册： " + e.getMessage());
            }
        }
    }
}
