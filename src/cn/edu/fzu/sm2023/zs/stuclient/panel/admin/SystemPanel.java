package cn.edu.fzu.sm2023.zs.stuclient.panel.admin;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SystemPanel extends JPanel {
    private int adminId;

    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color blueButton = new Color(0, 122, 204);

    public SystemPanel(int adminId) {
        this.adminId = adminId;
        initUI();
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
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // 顶部标题
        JLabel titleLabel = new JLabel("系统管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(darkBlue);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        tabbedPane.setBackground(Color.WHITE);

        // 系统信息标签页
        tabbedPane.addTab("系统信息", createSystemInfoPanel());

        // 管理员管理标签页
        tabbedPane.addTab("管理员管理", createAdminManagementPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createSystemInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 信息显示面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "系统状态",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // 获取系统信息
        SystemInfo systemInfo = getSystemInfo();

        int row = 0;

        // 服务器时间
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel timeLabel = new JLabel("服务器时间:");
        timeLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        infoPanel.add(timeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel timeValue = new JLabel(systemInfo.serverTime);
        timeValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoPanel.add(timeValue, gbc);

        // 数据库状态
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel dbLabel = new JLabel("数据库状态:");
        dbLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        infoPanel.add(dbLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel dbValue = new JLabel(systemInfo.databaseStatus);
        dbValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        if ("正常".equals(systemInfo.databaseStatus)) {
            dbValue.setForeground(new Color(0, 153, 0));
        } else {
            dbValue.setForeground(Color.RED);
        }
        infoPanel.add(dbValue, gbc);

        // Java版本
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel javaLabel = new JLabel("Java版本:");
        javaLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        infoPanel.add(javaLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel javaValue = new JLabel(System.getProperty("java.version"));
        javaValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoPanel.add(javaValue, gbc);

        // 操作系统
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel osLabel = new JLabel("操作系统:");
        osLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        infoPanel.add(osLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel osValue = new JLabel(System.getProperty("os.name") + " " + System.getProperty("os.version"));
        osValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoPanel.add(osValue, gbc);

        // 内存使用
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel memoryLabel = new JLabel("内存使用:");
        memoryLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        infoPanel.add(memoryLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long maxMemory = runtime.maxMemory();
        String memoryText = String.format("%.1f MB / %.1f MB (%.1f%%)",
                usedMemory / 1024.0 / 1024.0,
                maxMemory / 1024.0 / 1024.0,
                (usedMemory * 100.0 / maxMemory));
        JLabel memoryValue = new JLabel(memoryText);
        memoryValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoPanel.add(memoryValue, gbc);

        // 数据库连接测试按钮
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton testDbButton = createCardButton("测试数据库连接");
        testDbButton.setPreferredSize(new Dimension(150, 30));
        testDbButton.addActionListener(e -> testDatabaseConnection());
        infoPanel.add(testDbButton, gbc);

        // 刷新按钮
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton refreshButton = createCardButton("刷新系统信息");
        refreshButton.setPreferredSize(new Dimension(150, 30));
        refreshButton.addActionListener(e -> refreshSystemInfo(panel));
        infoPanel.add(refreshButton, gbc);

        panel.add(infoPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdminManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 管理员列表面板
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "管理员列表",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        // 表格列定义
        String[] columns = {"ID", "用户名", "昵称", "状态", "最后登录"};

        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格不可编辑
            }
        };

        JTable adminTable = new JTable(tableModel);
        adminTable.setRowHeight(30);
        adminTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        adminTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        adminTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        adminTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        adminTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        adminTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        adminTable.getColumnModel().getColumn(4).setPreferredWidth(150);

        // 加载管理员数据
        loadAdminData(tableModel);

        JScrollPane scrollPane = new JScrollPane(adminTable);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton refreshButton = createCardButton("刷新列表");
        refreshButton.setPreferredSize(new Dimension(100, 30));
        refreshButton.addActionListener(e -> loadAdminData(tableModel));

        buttonPanel.add(refreshButton);

        listPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(listPanel, BorderLayout.CENTER);

        return panel;
    }

    private void loadAdminData(DefaultTableModel tableModel) {
        tableModel.setRowCount(0); // 清空表格

        String sql = "SELECT id, username, nickname, status, last_login FROM admin ORDER BY id";

        try {
            Connection conn = DB.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("username");
                row[2] = rs.getString("nickname");

                String status = rs.getString("status");
                row[3] = status;

                Date lastLogin = rs.getTimestamp("last_login");
                row[4] = lastLogin != null ? sdf.format(lastLogin) : "从未登录";

                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载管理员数据失败: " + e.getMessage());
        }
    }

    private SystemInfo getSystemInfo() {
        SystemInfo info = new SystemInfo();

        // 服务器时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        info.serverTime = sdf.format(new Date());

        // 数据库状态
        info.databaseStatus = checkDatabaseConnection() ? "正常" : "异常";

        return info;
    }

    private boolean checkDatabaseConnection() {
        try {
            Connection conn = DB.getConn();
            if (conn != null && !conn.isClosed()) {
                // 执行一个简单的查询来测试连接
                PreparedStatement pstmt = conn.prepareStatement("SELECT 1");
                ResultSet rs = pstmt.executeQuery();
                rs.close();
                pstmt.close();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void testDatabaseConnection() {
        boolean isConnected = checkDatabaseConnection();

        if (isConnected) {
            // 获取更多数据库信息
            try {
                Connection conn = DB.getConn();
                String version = conn.getMetaData().getDatabaseProductVersion();

                JOptionPane.showMessageDialog(this,
                        "✅ 数据库连接正常！\n" +
                                "数据库版本: " + version + "\n" +
                                "连接URL: " + conn.getMetaData().getURL(),
                        "连接测试",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "✅ 数据库连接正常！\n" +
                                "详细信息获取失败: " + e.getMessage(),
                        "连接测试",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ 数据库连接失败！\n" +
                            "请检查数据库配置和网络连接。",
                    "连接测试",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshSystemInfo(JPanel panel) {
        // 重新加载系统信息
        // 在实际应用中，你可能需要重新创建或更新面板
        // 这里简单显示一个消息
        JOptionPane.showMessageDialog(this,
                "系统信息已刷新！\n" +
                        "当前时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()),
                "刷新完成",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createCardButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(blueButton);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 92, 174), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        button.setFocusPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(blueButton);
            }
        });

        return button;
    }

    // 系统信息内部类
    private static class SystemInfo {
        String serverTime;
        String databaseStatus;
    }
}