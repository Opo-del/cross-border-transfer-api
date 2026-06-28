package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;
import cn.edu.fzu.sm2023.zs.stuclient.entity.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;


public class LoginFrame extends JFrame {
    private JTextField usernameText;
    private JPasswordField passwordText;
    private JComboBox<String> loginTypeComboBox;
    private JButton userRegisterButton; // 用户注册按钮

    public LoginFrame() {
        this.setTitle("跨境汇款系统登录");
        this.setSize(400,450);
        this.setLocationRelativeTo(null);

        initUI(); //调用初始化UI函数
    }


    private void initUI() {
        // 定义蓝色系颜色
        Color mainBlue = new Color(0, 102, 204);      // 主蓝色 #0066CC
        Color lightBlue = new Color(230, 240, 255);   // 浅蓝色背景 #E6F0FF
        Color darkBlue = new Color(0, 70, 140);       // 深蓝色标题 #00468C
        Color blueButton = new Color(0, 122, 204);    // 按钮蓝色 #007ACC
        Color borderBlue = new Color(180, 200, 240);  // 边框蓝色 #B4C8F0

        // 设置窗口背景色
        this.getContentPane().setBackground(lightBlue);

        // 使用GridBagLayout布局
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // 创建主内容面板
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));

        GridBagConstraints innerGbc = new GridBagConstraints();
        innerGbc.insets = new Insets(15, 10, 15, 10);
        innerGbc.anchor = GridBagConstraints.WEST;

        // 标题
        innerGbc.gridx = 0;
        innerGbc.gridy = 0;
        innerGbc.gridwidth = 2;
        innerGbc.anchor = GridBagConstraints.CENTER;
        JLabel titleLabel = new JLabel("跨境汇款系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        titleLabel.setForeground(darkBlue);
        contentPanel.add(titleLabel, innerGbc);

        innerGbc.gridwidth = 1;
        innerGbc.anchor = GridBagConstraints.WEST;



        // 用户名
        innerGbc.gridx = 0;
        innerGbc.gridy = 1;
        innerGbc.weightx = 0;
        JLabel usernameLabel = new JLabel(" 用户名:");
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(60, 60, 60));
        contentPanel.add(usernameLabel, innerGbc);

        innerGbc.gridx = 1;
        innerGbc.weightx = 1;
        usernameText = new JTextField();
        usernameText.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        usernameText.setPreferredSize(new Dimension(220, 32));
        usernameText.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        contentPanel.add(usernameText, innerGbc);

        // 密码
        innerGbc.gridx = 0;
        innerGbc.gridy = 2;
        innerGbc.weightx = 0;
        JLabel passwordLabel = new JLabel(" 密   码:");
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordLabel.setForeground(new Color(60, 60, 60));
        contentPanel.add(passwordLabel, innerGbc);

        innerGbc.gridx = 1;
        innerGbc.weightx = 1;
        passwordText = new JPasswordField();
        passwordText.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        passwordText.setPreferredSize(new Dimension(220, 32));
        passwordText.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        contentPanel.add(passwordText, innerGbc);

        // 登录类型
        innerGbc.gridx = 0;
        innerGbc.gridy = 3;
        innerGbc.weightx = 0;
        JLabel typeLabel = new JLabel("登录类型:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        typeLabel.setForeground(new Color(60, 60, 60));
        contentPanel.add(typeLabel, innerGbc);

        innerGbc.gridx = 1;
        innerGbc.weightx = 0; // 改为0，不让它水平扩展
        innerGbc.fill = GridBagConstraints.NONE; // 改为NONE，不填充
        loginTypeComboBox = new JComboBox<>(new String[]{"用户登录", "管理员登录"});
        loginTypeComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        loginTypeComboBox.setMaximumRowCount(2);
        loginTypeComboBox.setPreferredSize(new Dimension(150, 32)); // 设置固定宽度
        loginTypeComboBox.setBackground(Color.WHITE);
        loginTypeComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        contentPanel.add(loginTypeComboBox, innerGbc);

        // 注册按钮行
        innerGbc.gridx = 0;
        innerGbc.gridy = 4;
        innerGbc.gridwidth = 2;
        innerGbc.fill = GridBagConstraints.NONE;
        innerGbc.anchor = GridBagConstraints.CENTER;
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        registerPanel.setBackground(Color.WHITE);

        userRegisterButton = new JButton("新用户注册");
        userRegisterButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userRegisterButton.setPreferredSize(new Dimension(100, 28));
        userRegisterButton.setBackground(new Color(240, 248, 255));
        userRegisterButton.setForeground(blueButton);
        userRegisterButton.setBorder(BorderFactory.createLineBorder(blueButton, 1));
        userRegisterButton.addActionListener(new RegisterHandle());

        // 添加悬停效果
        userRegisterButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                userRegisterButton.setBackground(new Color(220, 240, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                userRegisterButton.setBackground(new Color(240, 248, 255));
            }
        });

        registerPanel.add(userRegisterButton);
        contentPanel.add(registerPanel, innerGbc);

        // 按钮行
        innerGbc.gridx = 0;
        innerGbc.gridy = 5;
        innerGbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // 关闭按钮
        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeButton.setPreferredSize(new Dimension(100, 36));
        closeButton.setBackground(new Color(245, 245, 245));
        closeButton.setForeground(new Color(100, 100, 100));
        closeButton.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        closeButton.addActionListener(e -> {
            this.dispose();
            System.exit(0);
        });

        // 登录按钮
        JButton loginButton = new JButton("登录");
        loginButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(100, 36));
        loginButton.setBackground(blueButton);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createLineBorder(darkBlue, 1));
        loginButton.addActionListener(new LoginHandle());

        // 添加悬停效果
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 92, 174));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(blueButton);
            }
        });

        buttonPanel.add(closeButton);
        buttonPanel.add(loginButton);
        contentPanel.add(buttonPanel, innerGbc);

        // 将内容面板添加到窗口
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        this.add(contentPanel, gbc);

        // 设置默认值
        usernameText.setText("user001");
        passwordText.setText("123456");

        // 设置窗口大小
        this.setSize(500, 550);
    }

    private class LoginHandle implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String loginType = (String) loginTypeComboBox.getSelectedItem();
            String username = usernameText.getText().trim();
            String password = new String(passwordText.getPassword());

            // 验证输入
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this, "请输入用户名");
                return;
            }

            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this, "请输入密码");
                return;
            }

            try {
                if ("用户登录".equals(loginType)) {
                    // 用户登录逻辑
                    loginAsUser(username, password);
                } else {
                    // 管理员登录逻辑
                    loginAsAdmin(username, password);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(LoginFrame.this, "登录失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void loginAsUser(String username, String password) {
            String sql = "SELECT id, username, real_name, status FROM user WHERE username = ? AND password = ? AND status = 'ACTIVE'";

            try {
                java.sql.PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                // 用户登录成功后
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String realName = rs.getString("real_name");

                    // 更新最后登录时间
                    String updateSql = "UPDATE user SET last_login = NOW() WHERE id = ?";
                    java.sql.PreparedStatement updateStmt = DB.getConn().prepareStatement(updateSql);
                    updateStmt.setInt(1, userId);
                    updateStmt.executeUpdate();

                    JOptionPane.showMessageDialog(LoginFrame.this, "用户登录成功！\n欢迎您：" + realName);

                    // 跳转到用户主界面
                    SwingUtilities.invokeLater(() -> {
                        new UserMainFrame(userId, username, realName).setVisible(true);
                    });

                    LoginFrame.this.dispose();
                }
                else {
                    // 检查是否存在但状态不对
                    String checkSql = "SELECT username, status FROM user WHERE username = ? AND password = ?";
                    java.sql.PreparedStatement checkStmt = DB.getConn().prepareStatement(checkSql);
                    checkStmt.setString(1, username);
                    checkStmt.setString(2, password);
                    ResultSet checkRs = checkStmt.executeQuery();

                    if (checkRs.next()) {
                        String status = checkRs.getString("status");
                        if ("FROZEN".equals(status)) {
                            JOptionPane.showMessageDialog(LoginFrame.this, "账户已被冻结，请联系管理员");
                        } else if ("DELETED".equals(status)) {
                            JOptionPane.showMessageDialog(LoginFrame.this, "账户已被删除");
                        }
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this, "用户名或密码错误");
                    }
                }
            } catch (Exception ex) {
                throw new RuntimeException("用户登录失败", ex);
            }
        }

        private void loginAsAdmin(String username, String password) {
            String sql = "SELECT id, username, nickname, status FROM admin WHERE username = ? AND password = ? AND status = '启用'";

            try {
                java.sql.PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                // 在管理员登录成功后
                if (rs.next()) {
                    int adminId = rs.getInt("id");
                    String nickname = rs.getString("nickname");

                    // 更新最后登录时间
                    String updateSql = "UPDATE admin SET last_login = NOW() WHERE id = ?";
                    java.sql.PreparedStatement updateStmt = DB.getConn().prepareStatement(updateSql);
                    updateStmt.setInt(1, adminId);
                    updateStmt.executeUpdate();

                    JOptionPane.showMessageDialog(LoginFrame.this, "管理员登录成功！\n欢迎您：" + nickname);

                    // 跳转到管理员主界面
                    SwingUtilities.invokeLater(() -> {
                        new AdminMainFrame(adminId, username, nickname).setVisible(true);
                    });

                    LoginFrame.this.dispose();
                }
                else {
                    // 检查是否存在但状态不对
                    String checkSql = "SELECT username, status FROM admin WHERE username = ? AND password = ?";
                    java.sql.PreparedStatement checkStmt = DB.getConn().prepareStatement(checkSql);
                    checkStmt.setString(1, username);
                    checkStmt.setString(2, password);
                    ResultSet checkRs = checkStmt.executeQuery();

                    if (checkRs.next()) {
                        String status = checkRs.getString("status");
                        if (!"启用".equals(status)) {
                            JOptionPane.showMessageDialog(LoginFrame.this, "管理员账户未启用");
                        }
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this, "用户名或密码错误");
                    }
                }
            } catch (Exception ex) {
                throw new RuntimeException("管理员登录失败", ex);
            }
        }
    }

    private class RegisterHandle implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // 打开用户注册对话框
            SwingUtilities.invokeLater(() -> {
                UserRegisterDialog registerDialog = new UserRegisterDialog(LoginFrame.this);
                registerDialog.setVisible(true);
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}