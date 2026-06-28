package cn.edu.fzu.sm2023.zs.stuclient.panel.user;

import cn.edu.fzu.sm2023.zs.stuclient.service.NotificationUserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NotificationCenterPanel extends JPanel {
    private int userId;
    private DefaultTableModel notificationTableModel;
    private JTable notificationTable;
    private JLabel unreadLabel;
    private int currentPage = 1;
    private int pageSize = 10;
    private JLabel pageLabel;


    // 缓存当前页的通知数据（用于获取通知ID）
    private List<Map<String, Object>> currentPageNotifications = new ArrayList<>();

    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color buttonBlue = new Color(0, 122, 204);
    private final Color readColor = new Color(150, 150, 150); // 已读消息颜色
    private final Color unreadColor = new Color(0, 0, 0);     // 未读消息颜色

    public NotificationCenterPanel(int userId) {
        this.userId = userId;
        initUI();
        loadNotifications();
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

        // 1. 顶部：标题和未读统计
        mainPanel.add(createTopPanel(), BorderLayout.NORTH);

        // 2. 中间：通知表格
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);

        // 3. 底部：分页和操作按钮
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // 左侧：标题
        JLabel titleLabel = new JLabel("我的通知");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(darkBlue);
        panel.add(titleLabel, BorderLayout.WEST);

        // 右侧：未读数量和操作按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(Color.WHITE);

        // 未读数量标签
        int unreadCount = NotificationUserService.getUnreadCount(userId);
        unreadLabel = new JLabel("未读: " + unreadCount + " 条");
        unreadLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        unreadLabel.setForeground(new Color(220, 20, 60));
        rightPanel.add(unreadLabel);

        // 标记所有为已读按钮
        JButton markAllButton = createStyledButton("标记所有为已读", buttonBlue);
        markAllButton.setPreferredSize(new Dimension(120, 30));
        markAllButton.addActionListener(e -> markAllAsRead());
        rightPanel.add(markAllButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 表格列定义 - 6列
        String[] columns = {"标题", "内容", "发送者", "时间", "状态", "操作"};

        notificationTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 只有操作列可点击
            }
        };

        notificationTable = new JTable(notificationTableModel);
        notificationTable.setRowHeight(40);
        notificationTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        notificationTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 允许行选择
        notificationTable.setRowSelectionAllowed(true);
        notificationTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // 设置列宽
        notificationTable.getColumnModel().getColumn(0).setPreferredWidth(150);  // 标题
        notificationTable.getColumnModel().getColumn(1).setPreferredWidth(250);  // 内容
        notificationTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // 发送者
        notificationTable.getColumnModel().getColumn(3).setPreferredWidth(120);  // 时间
        notificationTable.getColumnModel().getColumn(4).setPreferredWidth(80);   // 状态
        notificationTable.getColumnModel().getColumn(5).setPreferredWidth(100);  // 操作

        notificationTable.getColumnModel().getColumn(5).setCellRenderer(new OperationCellRenderer());
        notificationTable.getColumnModel().getColumn(5).setCellEditor(new OperationCellEditor(new JCheckBox()));

        // 设置自定义渲染器（根据已读状态改变颜色）
        notificationTable.setDefaultRenderer(Object.class, new NotificationTableCellRenderer());

        JScrollPane scrollPane = new JScrollPane(notificationTable);
        scrollPane.setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // 操作按钮数据类
    class ButtonData {
        private String text;

        public ButtonData(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }

        @Override
        public String toString() {
            return text;
        }
    }

    // 操作列渲染器
    class OperationCellRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public OperationCellRenderer() {
            setOpaque(true);
            setFont(new Font("微软雅黑", Font.PLAIN, 11));
            setFocusPainted(false);
            setContentAreaFilled(true);
            setBorderPainted(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String text = "";
            if (value instanceof ButtonData) {
                text = ((ButtonData) value).getText();
            } else if (value != null) {
                text = value.toString();
            }
            setText(text);

            // 设置按钮颜色
            if ("标记已读".equals(text)) {
                setBackground(new Color(0, 122, 204)); // 蓝色
                setForeground(Color.WHITE);
            } else if ("查看详情".equals(text)) {
                setBackground(new Color(60, 179, 113)); // 绿色
                setForeground(Color.WHITE);
            }

            // 设置边框
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(getBackground().darker(), 1),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)
            ));

            return this;
        }
    }

    // 操作列编辑器
    class OperationCellEditor extends DefaultCellEditor {
        private JButton button;
        private String currentAction;
        private int currentRow;

        public OperationCellEditor(JCheckBox checkBox) {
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
            currentRow = row;

            if (value instanceof ButtonData) {
                currentAction = ((ButtonData) value).getText();
                button.setText(currentAction);
            } else if (value != null) {
                currentAction = value.toString();
                button.setText(currentAction);
            }

            // 设置按钮颜色
            if ("标记已读".equals(currentAction)) {
                button.setBackground(new Color(0, 122, 204));
                button.setForeground(Color.WHITE);
            } else if ("查看详情".equals(currentAction)) {
                button.setBackground(new Color(60, 179, 113));
                button.setForeground(Color.WHITE);
            }

            return button;
        }

        private void handleButtonClick() {
            if (currentRow >= 0 && currentRow < notificationTable.getRowCount()) {
                if ("标记已读".equals(currentAction)) {
                    markAsRead(currentRow);
                } else if ("查看详情".equals(currentAction)) {
                    showNotificationDetail(currentRow);
                }
            }
        }

        public Object getCellEditorValue() {
            return new ButtonData(currentAction);
        }
    }

    // 自定义表格单元格渲染器
    class NotificationTableCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // 获取该行通知的已读状态（从第4列获取状态文本）
            if (column == 4) { // 状态列
                String status = (String) value;
                if ("已读".equals(status)) {
                    c.setForeground(readColor); // 已读消息用灰色
                } else {
                    c.setForeground(unreadColor); // 未读消息用黑色
                    c.setFont(c.getFont().deriveFont(Font.BOLD)); // 未读消息加粗
                }
            } else {
                // 其他列根据是否已读设置颜色
                String status = (String) table.getValueAt(row, 4); // 从状态列获取状态
                if ("已读".equals(status)) {
                    c.setForeground(readColor);
                } else {
                    c.setForeground(unreadColor);
                    if (column == 0) { // 标题列加粗显示未读
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    }
                }
            }

            // 如果是已选中行，设置背景色
            if (isSelected) {
                c.setBackground(new Color(220, 235, 255));
            } else {
                c.setBackground(Color.WHITE);
            }

            return c;
        }
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 左侧：批量操作
        JPanel batchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        batchPanel.setBackground(Color.WHITE);

        JButton deleteSelectedButton = createStyledButton("删除选中", new Color(220, 20, 60));
        deleteSelectedButton.setPreferredSize(new Dimension(100, 30));
        deleteSelectedButton.addActionListener(e -> deleteSelectedNotifications());

        batchPanel.add(deleteSelectedButton);

        // 中间：分页信息
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pageLabel = new JLabel("第 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        pagePanel.add(pageLabel);

        // 右侧：分页按钮
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        navPanel.setBackground(Color.WHITE);

        JButton prevButton = createStyledButton("上一页", buttonBlue);
        prevButton.setPreferredSize(new Dimension(80, 30));
        prevButton.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadNotifications();
            }
        });

        JButton nextButton = createStyledButton("下一页", buttonBlue);
        nextButton.setPreferredSize(new Dimension(80, 30));
        nextButton.addActionListener(e -> {
            currentPage++;
            loadNotifications();
        });

        navPanel.add(prevButton);
        navPanel.add(nextButton);

        panel.add(batchPanel, BorderLayout.WEST);
        panel.add(pagePanel, BorderLayout.CENTER);
        panel.add(navPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadNotifications() {
        notificationTableModel.setRowCount(0);
        currentPageNotifications.clear(); // 清空缓存

        try {
            List<Map<String, Object>> notifications = NotificationUserService.getUserNotifications(
                    userId, currentPage, pageSize);

            currentPageNotifications.addAll(notifications); // 缓存当前页数据

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            for (Map<String, Object> notification : notifications) {
                Object[] row = new Object[6];

                // 第0列：标题
                row[0] = notification.get("title");

                // 第1列：内容预览
                String content = (String) notification.get("content");
                String preview = content.length() > 50 ? content.substring(0, 50) + "..." : content;
                row[1] = preview;

                // 第2列：发送者
                row[2] = notification.get("admin_name");

                // 第3列：发布时间
                java.sql.Timestamp publishTime = (java.sql.Timestamp) notification.get("publish_time");
                row[3] = publishTime != null ? sdf.format(publishTime) : "";

                // 第4列：状态
                boolean isRead = (Boolean) notification.get("is_read");
                row[4] = isRead ? "已读" : "未读";

                // 第5列：操作按钮 - 使用 ButtonData 对象
                row[5] = new ButtonData(isRead ? "查看详情" : "标记已读");

                notificationTableModel.addRow(row);
            }

            updatePageInfo();
            updateUnreadCount();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载通知失败: " + e.getMessage());
        }
    }

    private void markAsRead(int row) {
        try {
            if (row >= 0 && row < currentPageNotifications.size()) {
                Map<String, Object> notification = currentPageNotifications.get(row);
                int notificationId = (Integer) notification.get("id");

                // 调用Service标记为已读
                boolean success = NotificationUserService.markAsRead(userId, notificationId);

                if (success) {
                    // 更新表格显示
                    notificationTableModel.setValueAt("已读", row, 4); // 更新状态列
                    notificationTableModel.setValueAt(new ButtonData("查看详情"), row, 5); // 更新操作列

                    // 刷新表格显示
                    notificationTable.repaint();

                    // 更新未读数量
                    updateUnreadCount();

                    JOptionPane.showMessageDialog(this, "标记为已读成功");
                } else {
                    JOptionPane.showMessageDialog(this, "标记为已读失败");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "操作失败: " + e.getMessage());
        }
    }

    private void showNotificationDetail(int row) {
        try {
            if (row >= 0 && row < currentPageNotifications.size()) {
                Map<String, Object> notification = currentPageNotifications.get(row);

                // 如果是未读消息，先标记为已读
                boolean isRead = (Boolean) notification.get("is_read");
                if (!isRead) {
                    int notificationId = (Integer) notification.get("id");
                    NotificationUserService.markAsRead(userId, notificationId);
                    markAsRead(row); // 更新UI
                }

                // 获取数据
                String title = (String) notification.get("title");
                String content = (String) notification.get("content");
                String sender = (String) notification.get("admin_name");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                java.sql.Timestamp publishTime = (java.sql.Timestamp) notification.get("publish_time");
                String time = publishTime != null ? sdf.format(publishTime) : "";

                // 创建详情对话框
                JDialog detailDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
                        "通知详情 - " + title, true); // 对话框标题包含通知标题
                detailDialog.setLayout(new BorderLayout(10, 10));
                detailDialog.setSize(600, 500);
                detailDialog.setLocationRelativeTo(this);

                // 主面板 - 使用垂直盒子布局
                JPanel mainPanel = new JPanel();
                mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
                mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                mainPanel.setBackground(Color.WHITE);

                // 1. 大标题
                JLabel titleLabel = new JLabel(title);
                titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
                titleLabel.setForeground(darkBlue);
                titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
                mainPanel.add(titleLabel);

                // 2. 信息卡片
                JPanel infoCard = new JPanel(new GridLayout(3, 2, 10, 10));
                infoCard.setBackground(new Color(245, 248, 255));
                infoCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
                infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

                infoCard.add(createDetailLabel("发送者："));
                infoCard.add(createDetailValue(sender));

                infoCard.add(createDetailLabel("发送时间："));
                infoCard.add(createDetailValue(time));

                infoCard.add(createDetailLabel("状　　态："));
                JLabel statusLabel = createDetailValue(isRead ? "已读" : "未读");
                statusLabel.setForeground(isRead ? new Color(0, 153, 0) : Color.RED);
                infoCard.add(statusLabel);

                mainPanel.add(infoCard);
                mainPanel.add(Box.createVerticalStrut(15));

                // 3. 内容区域
                JLabel contentTitle = new JLabel("通知内容：");
                contentTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
                contentTitle.setForeground(new Color(70, 70, 70));
                contentTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                mainPanel.add(contentTitle);
                mainPanel.add(Box.createVerticalStrut(5));

                JTextArea contentArea = new JTextArea(content);
                contentArea.setEditable(false);
                contentArea.setLineWrap(true);
                contentArea.setWrapStyleWord(true);
                contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
                contentArea.setBackground(new Color(250, 250, 250));
                contentArea.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));

                JScrollPane contentScroll = new JScrollPane(contentArea);
                contentScroll.setPreferredSize(new Dimension(550, 250));
                contentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
                mainPanel.add(contentScroll);
                mainPanel.add(Box.createVerticalStrut(15));

                // 4. 关闭按钮
                JButton closeButton = new JButton("关闭");
                closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                closeButton.setPreferredSize(new Dimension(100, 35));
                closeButton.setBackground(buttonBlue);
                closeButton.setForeground(Color.WHITE);
                closeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
                closeButton.addActionListener(e -> detailDialog.dispose());

                mainPanel.add(closeButton);

                // 放入滚动面板
                JScrollPane scrollPane = new JScrollPane(mainPanel);
                scrollPane.setBorder(null);
                detailDialog.add(scrollPane, BorderLayout.CENTER);

                detailDialog.setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "显示详情失败: " + e.getMessage());
        }
    }

    // 辅助方法：创建详情标签
    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 12));
        label.setForeground(new Color(100, 100, 100));
        return label;
    }

    // 辅助方法：创建详情值
    private JLabel createDetailValue(String text) {
        JLabel label = new JLabel(text != null ? text : "");
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        label.setForeground(Color.BLACK);
        return label;
    }



    private void updatePageInfo() {
        int total = NotificationUserService.getUserNotificationCount(userId);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        pageLabel.setText(String.format("第 %d/%d 页，共 %d 条通知", currentPage, totalPages, total));

        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
            loadNotifications();
        }
    }

    private void updateUnreadCount() {
        int unreadCount = NotificationUserService.getUnreadCount(userId);
        unreadLabel.setText("未读: " + unreadCount + " 条");
    }

    private void markAllAsRead() {
        int unreadCount = NotificationUserService.getUnreadCount(userId);
        if (unreadCount == 0) {
            JOptionPane.showMessageDialog(this, "没有未读通知");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要将所有未读通知标记为已读吗？\n共 " + unreadCount + " 条未读通知",
                "确认操作",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = NotificationUserService.markAllAsRead(userId);
            if (success) {
                JOptionPane.showMessageDialog(this, "所有通知已标记为已读");
                loadNotifications();
            } else {
                JOptionPane.showMessageDialog(this, "操作失败，请重试");
            }
        }
    }

    private void deleteSelectedNotifications() {
        // 获取选中的行（使用表格的选择模式）
        int[] selectedRows = notificationTable.getSelectedRows();

        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的通知（单击行选择）");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除选中的 " + selectedRows.length + " 条通知吗？\n删除后不可恢复",
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // 反向删除（从后往前，避免索引变化）
            int deletedCount = 0;
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                int row = selectedRows[i];
                notificationTableModel.removeRow(row);
                deletedCount++;
            }

            JOptionPane.showMessageDialog(this, "已删除 " + deletedCount + " 条通知");

            // 更新未读数量显示
            updateUnreadCount();
        }
    }


    // 添加表格双击监听
    private void addTableListener() {
        notificationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = notificationTable.rowAtPoint(evt.getPoint());
                int col = notificationTable.columnAtPoint(evt.getPoint());

                if (row >= 0 && col >= 0) {
                    // 双击查看详情
                    if (evt.getClickCount() == 2) {
                        showNotificationDetail(row);
                    }
                    // 点击操作列
                    else if (col == 6) {
                        String action = (String) notificationTable.getValueAt(row, 6);
                        if ("标记已读".equals(action)) {
                            markAsRead(row);
                        } else if ("查看详情".equals(action)) {
                            showNotificationDetail(row);
                        }
                    }
                }
            }
        });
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
}