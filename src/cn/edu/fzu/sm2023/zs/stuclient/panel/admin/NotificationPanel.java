package cn.edu.fzu.sm2023.zs.stuclient.panel.admin;

import cn.edu.fzu.sm2023.zs.stuclient.service.NotificationAdminService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NotificationPanel extends JPanel {
    private int adminId;
    private String adminName;
    private DefaultTableModel notificationTableModel;
    private JTable notificationTable;
    private int currentPage = 1;
    private int pageSize = 10;
    private JLabel pageLabel;

    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color buttonBlue = new Color(0, 122, 204);

    public NotificationPanel(int adminId, String adminName) {
        this.adminId = adminId;
        this.adminName = adminName; // 保存管理员昵称
        initUI();
        loadAllNotifications();
    }

    private void initUI() {
        setBackground(lightBlue);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 主面板 - 使用垂直盒子布局
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // 1. 顶部：统计信息
        mainPanel.add(createStatsPanel());
        mainPanel.add(Box.createVerticalStrut(10)); // 添加间距

        // 2. 搜索和新建按钮面板
        mainPanel.add(createTopPanel());
        mainPanel.add(Box.createVerticalStrut(10)); // 添加间距

        // 3. 批量操作面板（可选）
        // mainPanel.add(createActionPanel());
        // mainPanel.add(Box.createVerticalStrut(5));

        // 4. 通知表格
        mainPanel.add(createTablePanel());

        // 5. 分页面板
        mainPanel.add(createBottomPanel());

        // 将主面板放入滚动面板（如果需要）
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    // 创建统计面板
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // 获取统计数据
        Map<String, Object> stats = NotificationAdminService.getNotificationStats();

        // 总通知数卡片
        panel.add(createStatCard("总通知数",
                stats.getOrDefault("total_count", 0).toString(),
                new Color(70, 130, 180)));

        // 已发布卡片
        panel.add(createStatCard("已发布",
                stats.getOrDefault("published_count", 0).toString(),
                new Color(60, 179, 113)));

        // 草稿数卡片
        panel.add(createStatCard("草稿数",
                stats.getOrDefault("draft_count", 0).toString(),
                new Color(255, 165, 0)));

        // ==== 简单修复：直接显示活跃用户数 ====
        int activeUsers = (Integer) stats.getOrDefault("active_users", 0);
        panel.add(createStatCard("活跃用户",
                activeUsers + " 人",
                new Color(138, 43, 226)));

        return panel;
    }

    // 创建统计卡片
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        valueLabel.setForeground(color);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // 在顶部面板添加搜索功能
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // 左侧：标题
        JLabel titleLabel = new JLabel("通知管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(darkBlue);
        panel.add(titleLabel, BorderLayout.WEST);

        // 右侧：搜索和按钮面板
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(Color.WHITE);

        // ID搜索标签
        JLabel idLabel = new JLabel("通知ID:");
        idLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        rightPanel.add(idLabel);

        // ID搜索框
        JTextField idSearchField = new JTextField(8);
        idSearchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        idSearchField.setPreferredSize(new Dimension(80, 28));
        idSearchField.setToolTipText("输入通知ID进行搜索");
        idSearchField.addActionListener(e -> searchById(idSearchField));
        rightPanel.add(idSearchField);

        // 搜索按钮
        JButton searchButton = createStyledButton("搜索", borderBlue);
        searchButton.setForeground(darkBlue);
        searchButton.setPreferredSize(new Dimension(70, 28));
        searchButton.addActionListener(e -> searchById(idSearchField));
        rightPanel.add(searchButton);

        // 重置按钮
        JButton resetButton = createStyledButton("重置", borderBlue);
        resetButton.setForeground(darkBlue);
        resetButton.setPreferredSize(new Dimension(70, 28));
        resetButton.addActionListener(e -> {
            idSearchField.setText("");
            currentPage = 1;
            loadAllNotifications();
        });
        rightPanel.add(resetButton);

        // 新建按钮
        JButton newButton = createStyledButton("新建通知", buttonBlue);
        newButton.setPreferredSize(new Dimension(100, 28));
        newButton.addActionListener(e -> showCreateDialog());
        rightPanel.add(newButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    // 添加批量操作功能
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // 全选复选框
        JCheckBox selectAllCheckBox = new JCheckBox("全选");
        selectAllCheckBox.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        selectAllCheckBox.addActionListener(e -> {
            boolean selected = selectAllCheckBox.isSelected();
            for (int i = 0; i < notificationTable.getRowCount(); i++) {
                notificationTable.setValueAt(selected, i, 0);
            }
        });

        // 批量删除按钮
        JButton batchDeleteButton = createStyledButton("批量删除", new Color(220, 20, 60));
        batchDeleteButton.addActionListener(e -> batchDeleteNotifications());

        // 批量发布按钮
        JButton batchPublishButton = createStyledButton("批量发布", buttonBlue);
        batchPublishButton.addActionListener(e -> batchPublishNotifications());

        panel.add(selectAllCheckBox);
        panel.add(batchDeleteButton);
        panel.add(batchPublishButton);

        return panel;
    }

    // 批量删除通知
    private void batchDeleteNotifications() {
        List<Integer> selectedIds = new ArrayList<>();

        // 获取选中的通知ID
        for (int i = 0; i < notificationTable.getRowCount(); i++) {
            Boolean selected = (Boolean) notificationTable.getValueAt(i, 0);
            if (selected != null && selected) {
                int id = (Integer) notificationTable.getValueAt(i, 1);
                selectedIds.add(id);
            }
        }

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的通知");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确定要删除选中的 %d 条通知吗？", selectedIds.size()),
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = NotificationAdminService.deleteNotifications(selectedIds);
            if (success) {
                JOptionPane.showMessageDialog(this, "批量删除成功");
                loadAllNotifications();
            } else {
                JOptionPane.showMessageDialog(this, "批量删除失败");
            }
        }
    }

    // 批量发布通知
    private void batchPublishNotifications() {
        List<Integer> selectedIds = new ArrayList<>();

        // 获取选中的草稿通知ID
        for (int i = 0; i < notificationTable.getRowCount(); i++) {
            Boolean selected = (Boolean) notificationTable.getValueAt(i, 0);
            if (selected != null && selected) {
                int id = (Integer) notificationTable.getValueAt(i, 1);
                String status = (String) notificationTable.getValueAt(i, 5);
                if ("草稿".equals(status)) {
                    selectedIds.add(id);
                }
            }
        }

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要发布的草稿通知");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确定要发布选中的 %d 条草稿通知吗？", selectedIds.size()),
                "确认发布",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int successCount = 0;
            for (int id : selectedIds) {
                if (NotificationAdminService.publishNotification(id)) {
                    successCount++;
                }
            }

            if (successCount > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("成功发布 %d 条通知，失败 %d 条",
                                successCount, selectedIds.size() - successCount));
                loadAllNotifications();
            } else {
                JOptionPane.showMessageDialog(this, "批量发布失败");
            }
        }
    }


    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 表格列定义
        String[] columns = {"ID", "标题", "内容预览", "发送者", "接收者", "状态", "发布时间", "创建时间", "操作"};

        notificationTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // 只有操作列可点击
            }
        };

        notificationTable = new JTable(notificationTableModel);
        notificationTable.setRowHeight(35);
        notificationTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        notificationTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        notificationTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        notificationTable.getColumnModel().getColumn(1).setPreferredWidth(150);  // 标题
        notificationTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // 内容预览
        notificationTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // 发送者
        notificationTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // 接收者
        notificationTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 状态
        notificationTable.getColumnModel().getColumn(6).setPreferredWidth(120);  // 发布时间
        notificationTable.getColumnModel().getColumn(7).setPreferredWidth(120);  // 创建时间
        notificationTable.getColumnModel().getColumn(8).setPreferredWidth(120);  // 操作

        // 设置操作列的渲染器和编辑器
        notificationTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        notificationTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(notificationTable);
        scrollPane.setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // 按钮渲染器
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("微软雅黑", Font.PLAIN, 11));
            setFocusPainted(false);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText((value == null) ? "" : value.toString());

            String status = (String) table.getValueAt(row, 5);
            if ("已发布".equals(status)) {
                setBackground(new Color(169, 169, 169)); // 灰色
                setForeground(Color.DARK_GRAY);
                setEnabled(false);
            } else {
                setBackground(new Color(0, 122, 204)); // 蓝色
                setForeground(Color.WHITE);
                setEnabled(true);
            }

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)
            ));

            return this;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            button.setFocusPainted(false);

            button.addActionListener(e -> {
                fireEditingStopped();
                handleButtonClick();
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            currentRow = row;

            String status = (String) table.getValueAt(row, 5);
            if ("已发布".equals(status)) {
                button.setBackground(new Color(169, 169, 169));
                button.setForeground(Color.DARK_GRAY);
                button.setEnabled(false);
            } else {
                button.setBackground(new Color(0, 122, 204));
                button.setForeground(Color.WHITE);
                button.setEnabled(true);
            }

            return button;
        }

        private void handleButtonClick() {
            if (currentRow >= 0 && currentRow < notificationTable.getRowCount()) {
                int notificationId = (Integer) notificationTableModel.getValueAt(currentRow, 0);
                String status = (String) notificationTableModel.getValueAt(currentRow, 5);

                if ("草稿".equals(status)) {
                    publishNotification(notificationId);
                }
            }
        }

        public Object getCellEditorValue() {
            return label;
        }
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 分页信息
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pagePanel.setBackground(Color.WHITE);
        pageLabel = new JLabel("第 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        pagePanel.add(pageLabel);

        // 分页按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton prevButton = createStyledButton("上一页", buttonBlue);
        prevButton.setPreferredSize(new Dimension(80, 25));
        prevButton.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadAllNotifications();
            }
        });

        JButton nextButton = createStyledButton("下一页", buttonBlue);
        nextButton.setPreferredSize(new Dimension(80, 25));
        nextButton.addActionListener(e -> {
            currentPage++;
            loadAllNotifications();
        });

        buttonPanel.add(prevButton);
        buttonPanel.add(nextButton);

        panel.add(pagePanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadAllNotifications() {
        notificationTableModel.setRowCount(0);

        try {
            List<Map<String, Object>> notifications = NotificationAdminService.getAllNotifications(currentPage, pageSize);

            for (Map<String, Object> notification : notifications) {
                Object[] row = new Object[9];
                row[0] = notification.get("id");
                row[1] = notification.get("title");

                // 内容预览（截取前30个字符）
                String content = (String) notification.get("content");
                row[2] = content.length() > 30 ? content.substring(0, 30) + "..." : content;

                row[3] = notification.get("admin_name");
                row[4] = "全部用户";

                boolean isPublished = (Boolean) notification.get("is_published");
                row[5] = isPublished ? "已发布" : "草稿";

                row[6] = notification.get("publish_time");
                row[7] = notification.get("create_time");
                row[8] = isPublished ? "已发布" : "发布";

                notificationTableModel.addRow(row);
            }

            updatePageInfo();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载通知数据失败: " + e.getMessage());
        }
    }

    private void updatePageInfo() {
        int total = NotificationAdminService.getNotificationCount();
        int totalPages = (int) Math.ceil((double) total / pageSize);

        pageLabel.setText(String.format("第 %d/%d 页，共 %d 条通知", currentPage, totalPages, total));

        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
            loadAllNotifications();
        }
    }

    private void showCreateDialog() {
        // 创建对话框
        JDialog createDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "新建通知", true);
        createDialog.setLayout(new BorderLayout(10, 10));
        createDialog.setSize(500, 400);
        createDialog.setLocationRelativeTo(this);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // 标题
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel titleLabel = new JLabel("标题:");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(titleLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField titleField = new JTextField();
        titleField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        titleField.setPreferredSize(new Dimension(300, 28));
        formPanel.add(titleField, gbc);

        // 内容
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel contentLabel = new JLabel("内容:");
        contentLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(contentLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea contentArea = new JTextArea(8, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        formPanel.add(contentScroll, gbc);

        // 接收者（固定为全部用户）
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.weighty = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel receiverLabel = new JLabel("接收者:");
        receiverLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(receiverLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel receiverValue = new JLabel("全部用户");
        receiverValue.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        receiverValue.setForeground(new Color(0, 70, 140));
        formPanel.add(receiverValue, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = createStyledButton("取消", new Color(150, 150, 150));
        cancelButton.setPreferredSize(new Dimension(100, 32));
        cancelButton.addActionListener(e -> createDialog.dispose());

        JButton saveButton = createStyledButton("保存草稿", buttonBlue);
        saveButton.setPreferredSize(new Dimension(120, 32));
        saveButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(createDialog, "请输入通知标题");
                return;
            }

            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(createDialog, "请输入通知内容");
                return;
            }

            // 使用传入的adminName
            boolean success = NotificationAdminService.createNotification(
                    title, content, adminId, adminName);

            if (success) {
                JOptionPane.showMessageDialog(createDialog, "通知已保存为草稿");
                createDialog.dispose();
                loadAllNotifications();
            } else {
                JOptionPane.showMessageDialog(createDialog, "保存失败，请重试");
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        createDialog.add(mainPanel);
        createDialog.setVisible(true);
    }

    private void publishNotification(int notificationId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确认要发布此通知吗？\n通知将发送给所有活跃用户。",
                "确认发布",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = NotificationAdminService.publishNotification(notificationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "通知发布成功");
                loadAllNotifications(); // 改为加载所有通知
            } else {
                JOptionPane.showMessageDialog(this, "通知发布失败");
            }
        }
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(backgroundColor.darker(), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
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

    // 搜索方法
    private void searchById(JTextField idField) {
        String idText = idField.getText().trim();

        if (idText.isEmpty()) {
            loadAllNotifications();
            return;
        }

        try {
            int notificationId = Integer.parseInt(idText);
            if (notificationId <= 0) {
                JOptionPane.showMessageDialog(this, "请输入有效的通知ID（正整数）");
                return;
            }

            currentPage = 1;
            loadNotificationsById(notificationId);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "通知ID必须是数字");
            idField.requestFocus();
            idField.selectAll();
        }
    }

    // 按ID加载通知
    private void loadNotificationsById(int notificationId) {
        notificationTableModel.setRowCount(0);

        try {
            List<Map<String, Object>> notifications = NotificationAdminService.searchNotificationsById(
                    notificationId, currentPage, pageSize);

            if (notifications.isEmpty()) {
                JOptionPane.showMessageDialog(this, "未找到ID为 " + notificationId + " 的通知");
                loadAllNotifications(); // 显示所有通知
                return;
            }

            for (Map<String, Object> notification : notifications) {
                Object[] row = new Object[9];
                row[0] = notification.get("id");
                row[1] = notification.get("title");

                // 内容预览（截取前30个字符）
                String content = (String) notification.get("content");
                row[2] = content.length() > 30 ? content.substring(0, 30) + "..." : content;

                row[3] = notification.get("admin_name");
                row[4] = "全部用户";

                boolean isPublished = (Boolean) notification.get("is_published");
                row[5] = isPublished ? "已发布" : "草稿";

                row[6] = notification.get("publish_time");
                row[7] = notification.get("create_time");
                row[8] = isPublished ? "已发布" : "发布";

                notificationTableModel.addRow(row);
            }

            updatePageInfoById(notificationId);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索失败: " + e.getMessage());
        }
    }

    // 更新按ID搜索的分页信息
    private void updatePageInfoById(int notificationId) {
        int total = NotificationAdminService.getNotificationCountById(notificationId);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        pageLabel.setText(String.format("第 %d/%d 页，找到 %d 条通知", currentPage, totalPages, total));

        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
            loadNotificationsById(notificationId);
        }
    }
}