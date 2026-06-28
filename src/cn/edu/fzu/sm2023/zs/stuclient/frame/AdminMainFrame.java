package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.panel.admin.*;

import javax.swing.*;
import java.awt.*;

public class AdminMainFrame extends JFrame {
    private int adminId;
    private String username;
    private String nickname;

    public AdminMainFrame(int adminId, String username, String nickname) {
        this.adminId = adminId;
        this.username = username;
        this.nickname = nickname;

        this.setTitle("跨境汇款系统 - 管理员端");
        this.setSize(1200, 800);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        // 创建顶部信息栏
        JPanel topPanel = createTopPanel();
        this.add(topPanel, BorderLayout.NORTH);

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 13));

        // 设置选项卡背景色
        tabbedPane.setBackground(new Color(230, 240, 255));
        tabbedPane.setForeground(new Color(0, 70, 140));

        // 1. 汇率管理（使用独立面板）
        tabbedPane.addTab("汇率管理",  new ExchangeRatePanel(adminId));

        // 2. 交易监控（使用独立面板）
        tabbedPane.addTab("交易监控", new TransactionMonitorPanel(adminId));

        // 3. 用户管理（使用独立面板）
        tabbedPane.addTab("用户管理", new UserManagementPanel(adminId));

        // 4. 通知管理（新增）
        tabbedPane.addTab("通知管理", new NotificationPanel(adminId, nickname));

        // 5. 系统管理
        tabbedPane.addTab("系统管理", new SystemPanel(adminId));

        this.add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 240, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 70, 140)),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // 左侧系统标题
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(new Color(230, 240, 255));

        JLabel titleLabel = new JLabel("跨境汇款系统管理平台");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 70, 140));
        leftPanel.add(titleLabel);

        panel.add(leftPanel, BorderLayout.WEST);

        // 右侧用户信息和退出按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(new Color(230, 240, 255));

        JLabel userLabel = new JLabel(nickname + " (" + username + ")");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        userLabel.setForeground(new Color(0, 70, 140));
        rightPanel.add(userLabel);

        JButton logoutButton = createStyledButton("退出登录", new Color(0, 122, 204));
        logoutButton.setPreferredSize(new Dimension(100, 32));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要退出登录吗？",
                    "确认退出",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                // 这里需要返回到登录界面
                // new LoginFrame().setVisible(true);
                System.out.println("管理员 " + username + " 已退出登录");
            }
        });
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 92, 174), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    private JLabel createTabIcon(String icon) {
        JLabel label = new JLabel(icon);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        return label;
    }
}