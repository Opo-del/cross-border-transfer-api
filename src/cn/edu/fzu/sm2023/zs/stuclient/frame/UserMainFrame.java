package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.panel.user.*;

import javax.swing.*;
import java.awt.*;

public class UserMainFrame extends JFrame {
    private int userId;
    private String username;
    private String realName;

    public UserMainFrame(int userId, String username, String realName) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;

        // 设置蓝色系颜色
        Color mainBlue = new Color(0, 102, 204);
        Color lightBlue = new Color(230, 240, 255);
        Color darkBlue = new Color(0, 70, 140);
        Color blueButton = new Color(0, 122, 204);

        this.setTitle("跨境汇款系统 - 用户端");
        this.setSize(1000, 850);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 设置窗口背景色
        this.getContentPane().setBackground(lightBlue);

        initUI(lightBlue, darkBlue, blueButton);
    }

    private void initUI(Color lightBlue, Color darkBlue, Color blueButton) {
        // 顶部信息栏 - 蓝色系
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 248, 255)); // 浅蓝色
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(180, 200, 240)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel welcomeLabel = new JLabel("欢迎您：" + realName + " (" + username + ")");
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        welcomeLabel.setForeground(darkBlue);
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 248, 255));
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        logoutButton.setPreferredSize(new Dimension(90, 28));
        logoutButton.setBackground(blueButton);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createLineBorder(new Color(0, 92, 174), 1));

        // 添加悬停效果
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(0, 92, 174));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(blueButton);
            }
        });

        logoutButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        buttonPanel.add(logoutButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        this.add(topPanel, BorderLayout.NORTH);

        // 标签页 - 蓝色系
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(lightBlue);
        tabbedPane.setForeground(darkBlue);
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 13));

        // 修改标签页UI
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                if (isSelected) {
                    g.setColor(new Color(220, 235, 255)); // 选中标签背景色
                } else {
                    g.setColor(new Color(240, 248, 255)); // 未选中标签背景色
                }
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                if (isSelected) {
                    g.setColor(blueButton);
                    g.fillRect(x, y + h - 2, w, 2); // 选中标签底部线条
                }
            }
        });

        // 添加各个面板
        tabbedPane.addTab("货币兑换", new CurrencyExchangePanel(userId, this));
        tabbedPane.addTab("境外汇款", new ForeignRemittancePanel(userId, this));
        tabbedPane.addTab("交易历史", new TransactionHistoryPanel(userId));
        tabbedPane.addTab("通知中心", new NotificationCenterPanel(userId));
        tabbedPane.addTab("个人信息", new UserInfoPanel(userId));


        this.add(tabbedPane, BorderLayout.CENTER);
    }
}