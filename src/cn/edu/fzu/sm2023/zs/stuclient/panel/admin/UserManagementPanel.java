package cn.edu.fzu.sm2023.zs.stuclient.panel.admin;

import cn.edu.fzu.sm2023.zs.stuclient.service.UserAdminService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class UserManagementPanel extends JPanel {
    private int adminId;
    private DefaultTableModel userTableModel;
    private JTable userTable;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo; // 新增：搜索类型下拉框
    private JComboBox<String> statusFilterCombo;
    private int currentPage = 1;
    private int pageSize = 15;
    private JLabel pageLabel;
    private List<Map<String, Object>> currentUserList = new ArrayList<>(); // 缓存当前页的用户数据


    // 颜色定义
    private final Color lightBlue = new Color(230, 240, 255);
    private final Color darkBlue = new Color(0, 70, 140);
    private final Color borderBlue = new Color(180, 200, 240);
    private final Color buttonBlue = new Color(70, 130, 180);     // 深蓝色 - 查看详情
//    private final Color buttonGreen = new Color(88, 221, 206);    // 绿色 - 重置密码
//    private final Color buttonLightGreen = new Color(50, 205, 50); // 亮绿色 - 启用
//    private final Color buttonRed = new Color(220, 20, 60);       // 红色 - 停用
//    private final Color buttonGray = new Color(169, 169, 169);    // 灰色 - 禁用状态

    public UserManagementPanel(int adminId) {
        this.adminId = adminId;
        initUI();
        loadUsers();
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

        // 1. 顶部：搜索和筛选
        mainPanel.add(createFilterPanel(), BorderLayout.NORTH);

        // 2. 中间：用户表格
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);

        // 3. 底部：分页和统计
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "用户筛选",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 搜索类型
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel searchTypeLabel = new JLabel("搜索类型:");
        searchTypeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(searchTypeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        searchTypeCombo = new JComboBox<>(new String[]{"全部", "用户ID", "用户名", "真实姓名", "邮箱", "手机号"});
        searchTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchTypeCombo.setToolTipText("选择要搜索的字段类型");
        panel.add(searchTypeCombo, gbc);

        // 搜索框
        gbc.gridx = 2; gbc.weightx = 0;
        JLabel searchLabel = new JLabel("搜索内容:");
        searchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(searchLabel, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setToolTipText("根据选择的搜索类型输入相应内容");
        // 添加回车键搜索功能
        searchField.addActionListener(e -> {
            currentPage = 1;
            loadUsers();
        });
        panel.add(searchField, gbc);

        // 状态筛选
        gbc.gridx = 4; gbc.weightx = 0;
        JLabel statusLabel = new JLabel("用户状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(statusLabel, gbc);

        gbc.gridx = 5; gbc.weightx = 0.3;
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "正常", "停用", "锁定", "待激活"});
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        panel.add(statusFilterCombo, gbc);

        // 按钮
        gbc.gridx = 6; gbc.weightx = 0;
        JButton searchButton = createStyledButton("搜索", borderBlue);
        searchButton.setForeground(darkBlue);
        searchButton.addActionListener(e -> {
            currentPage = 1;
            loadUsers();
        });
        panel.add(searchButton, gbc);

        gbc.gridx = 7; gbc.weightx = 0;
        JButton clearButton = createStyledButton("清空", borderBlue);
        clearButton.setForeground(darkBlue);
        clearButton.addActionListener(e -> clearFilters());
        panel.add(clearButton, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(borderBlue, 1),
                "用户列表",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("微软雅黑", Font.BOLD, 12),
                darkBlue
        ));

        // 表格列定义
        String[] columns = {
                "用户ID", "用户名", "真实姓名", "邮箱", "手机号", "国家",
                "账户状态", "交易次数", "注册时间", "查看详情", "重置密码", "状态操作"
        };

        userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9 || column == 10 || column == 11; // 只有操作列可点击
            }
        };

        userTable = new JTable(userTableModel);
        userTable.setRowHeight(38);
        userTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        userTable.getColumnModel().getColumn(0).setPreferredWidth(60);   // ID
        userTable.getColumnModel().getColumn(1).setPreferredWidth(100);  // 用户名
        userTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // 真实姓名
        userTable.getColumnModel().getColumn(3).setPreferredWidth(150);  // 邮箱
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // 手机号
        userTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 国家
        userTable.getColumnModel().getColumn(6).setPreferredWidth(80);   // 状态
        userTable.getColumnModel().getColumn(7).setPreferredWidth(80);   // 交易次数
        userTable.getColumnModel().getColumn(8).setPreferredWidth(120);  // 注册时间
        userTable.getColumnModel().getColumn(9).setPreferredWidth(80);   // 查看详情
        userTable.getColumnModel().getColumn(10).setPreferredWidth(80);  // 重置密码
        userTable.getColumnModel().getColumn(11).setPreferredWidth(80);  // 状态操作

        // 添加操作按钮
        addActionButtonsToTable();

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void addActionButtonsToTable() {
        // 不要共享编辑器，为每列创建独立的编辑器
        for (int i = 9; i <= 11; i++) {
            userTable.getColumnModel().getColumn(i).setCellRenderer(new ButtonRenderer());
            userTable.getColumnModel().getColumn(i).setCellEditor(new ButtonEditor(new JCheckBox()));
        }

        // 设置表格的编辑行为
        userTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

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
                loadUsers();
            }
        });

        JButton nextButton = createStyledButton("下一页", buttonBlue);
        nextButton.setPreferredSize(new Dimension(80, 25));
        nextButton.addActionListener(e -> {
            currentPage++;
            loadUsers();
        });

        // 修改为导出表格按钮
        JButton exportButton = createStyledButton("导出表格", borderBlue);
        exportButton.setPreferredSize(new Dimension(100, 25));
        exportButton.setForeground(darkBlue);
        exportButton.setToolTipText("导出当前表格数据为TXT文件");
        exportButton.addActionListener(e -> exportTable());

        buttonPanel.add(prevButton);
        buttonPanel.add(nextButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        buttonPanel.add(exportButton);

        panel.add(pagePanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadUsers() {
        if (userTableModel == null) return;

        userTableModel.setRowCount(0);
        currentUserList.clear(); // 清空缓存

        try {
            String searchText = searchField.getText().trim();
            String searchType = getSelectedSearchType();
            String statusFilter = getSelectedStatus();

            List<Map<String, Object>> users = UserAdminService.getAllUsers(
                    currentPage, pageSize, searchText, searchType, statusFilter);

            // 缓存用户数据
            currentUserList.addAll(users);

            // ... 其余代码保持不变 ...

            for (Map<String, Object> user : users) {
                Object[] row = new Object[12]; // 改为12列

                row[0] = user.get("id");
                row[1] = user.get("username");
                row[2] = user.get("real_name");
                row[3] = user.get("email");
                row[4] = user.get("phone");
                row[5] = user.get("country");
                row[6] = user.get("status_display");
                row[7] = user.get("transaction_count");

                if (user.get("create_time") != null) {
                    row[8] = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                            .format(user.get("create_time"));
                } else {
                    row[8] = "";
                }

                // 操作按钮 - 分开三列
                String status = (String) user.get("status");

                // 第9列：查看详情
                row[9] = "查看详情";

                // 第10列：重置密码
                row[10] = "重置密码";

                // 第11列：状态操作
                if ("INACTIVE".equals(status) || "LOCKED".equals(status)) {
                    row[11] = "启用";
                } else if ("ACTIVE".equals(status)) {
                    row[11] = "停用";
                } else {
                    row[11] = "停用"; // 其他状态显示停用按钮
                }

                userTableModel.addRow(row);
            }

            updatePageInfo();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载用户数据失败: " + e.getMessage());
        }
    }

    private void updatePageInfo() {
        String searchText = searchField.getText().trim();
        String searchType = getSelectedSearchType();
        String statusFilter = getSelectedStatus();

        int total = UserAdminService.getUserCount(searchText, searchType, statusFilter);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        pageLabel.setText(String.format("第 %d/%d 页，共 %d 个用户", currentPage, totalPages, total));

        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
            loadUsers();
        }
    }

    private String getSelectedSearchType() {
        String selected = (String) searchTypeCombo.getSelectedItem();
        switch (selected) {
            case "用户ID": return "id";
            case "用户名": return "username";
            case "真实姓名": return "real_name";
            case "邮箱": return "email";
            case "手机号": return "phone";
            default: return null; // "全部" 或其他
        }
    }

    private String getSelectedStatus() {
        String selected = (String) statusFilterCombo.getSelectedItem();
        switch (selected) {
            case "正常": return "ACTIVE";
            case "停用": return "INACTIVE";
            case "锁定": return "LOCKED";
            case "待激活": return "PENDING";
            default: return null;
        }
    }

    private void clearFilters() {
        searchField.setText("");
        searchTypeCombo.setSelectedIndex(0);
        statusFilterCombo.setSelectedIndex(0);
        currentPage = 1;
        loadUsers();
    }

    private void addUser() {
        // 添加用户对话框
        JOptionPane.showMessageDialog(this, "添加用户功能开发中...");
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        // 使用圆角边框
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        button.setFocusPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                Color original = button.getBackground();
                button.setBackground(new Color(
                        Math.max(original.getRed() - 30, 0),
                        Math.max(original.getGreen() - 30, 0),
                        Math.max(original.getBlue() - 30, 0)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    // 按钮渲染器和编辑器（类似TransactionMonitorPanel）
    // 修改 ButtonRenderer 和 ButtonEditor 为以下代码：

    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("微软雅黑", Font.PLAIN, 11));
            setFocusPainted(false);
            setContentAreaFilled(true);
            setBorderPainted(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText((value == null) ? "" : value.toString());

            // 默认设置
            setBackground(new Color(240, 240, 240));
            setForeground(Color.BLACK);
            setEnabled(true);

            // 根据列设置颜色
            if (column == 9) { // 查看详情
                setBackground(new Color(70, 130, 180)); // 蓝色
                setForeground(Color.WHITE);
            } else if (column == 10) { // 重置密码
                setBackground(new Color(70, 130, 180)); // 绿色
                setForeground(Color.WHITE);
            } else if (column == 11) { // 状态操作
                String buttonText = (String) value;
                if ("启用".equals(buttonText)) {
                    setBackground(new Color(102, 214, 210)); // 亮绿色
                    setForeground(Color.WHITE);
                } else if ("停用".equals(buttonText)) {
                    // 检查用户状态
                    String userStatus = null;
                    if (row < currentUserList.size()) {
                        userStatus = (String) currentUserList.get(row).get("status");
                    }

                    if ("INACTIVE".equals(userStatus) || "LOCKED".equals(userStatus)) {
                        setBackground(new Color(169, 169, 169)); // 灰色
                        setForeground(Color.DARK_GRAY);
                        setEnabled(false);
                    } else {
                        setBackground(new Color(122, 200, 211)); // 红色
                        setForeground(Color.WHITE);
                    }
                }
            }

            // 设置边框 - 更简单
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)
            ));

            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private int currentRow;
        private int currentColumn;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);

            // 设置点击事件
            button.addActionListener(e -> {
                fireEditingStopped();
                // 直接在这里处理点击
                handleButtonClick();
            });

            setClickCountToStart(1);
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            currentRow = row;
            currentColumn = column;

            // 设置按钮样式（与渲染器保持一致）
            button.setBackground(new Color(240, 240, 240));
            button.setForeground(Color.BLACK);
            button.setEnabled(true);

            if (column == 9) { // 查看详情
                button.setBackground(new Color(70, 130, 180));
                button.setForeground(Color.WHITE);
            } else if (column == 10) { // 重置密码
                button.setBackground(new Color(60, 179, 113));
                button.setForeground(Color.WHITE);
            } else if (column == 11) { // 状态操作
                if ("启用".equals(label)) {
                    button.setBackground(new Color(50, 205, 50));
                    button.setForeground(Color.WHITE);
                } else if ("停用".equals(label)) {
                    // 检查用户状态
                    String userStatus = getOriginalUserStatus(row);
                    if ("INACTIVE".equals(userStatus) || "LOCKED".equals(userStatus)) {
                        button.setBackground(new Color(169, 169, 169));
                        button.setForeground(Color.DARK_GRAY);
                        button.setEnabled(false);
                    } else {
                        button.setBackground(new Color(220, 20, 60));
                        button.setForeground(Color.WHITE);
                    }
                }
            }

            // 设置边框
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)
            ));

            return button;
        }

        private void handleButtonClick() {
            if (currentRow >= 0 && currentRow < userTable.getRowCount() && button.isEnabled()) {
                int userId = (Integer) userTableModel.getValueAt(currentRow, 0);
                String username = (String) userTableModel.getValueAt(currentRow, 1);

                if (currentColumn == 9) { // 查看详情
                    showUserDetail(userId);
                } else if (currentColumn == 10) { // 重置密码
                    resetPassword(userId, username);
                } else if (currentColumn == 11) { // 状态操作
                    String userStatus = getOriginalUserStatus(currentRow);
                    if ("启用".equals(label)) {
                        enableUser(userId, username);
                    } else if ("停用".equals(label) && !"INACTIVE".equals(userStatus) && !"LOCKED".equals(userStatus)) {
                        disableUser(userId, username);
                    }
                }
            }
        }

        public Object getCellEditorValue() {
            return label;
        }

        private String getOriginalUserStatus(int row) {
            try {
                if (row >= 0 && row < currentUserList.size()) {
                    Object status = currentUserList.get(row).get("status");
                    return status != null ? status.toString() : "UNKNOWN";
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "UNKNOWN";
        }
    }

    private void showUserDetail(int userId) {
        // 获取用户详细信息
        Map<String, Object> userDetail = UserAdminService.getUserDetail(userId);

        if (userDetail == null || userDetail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "获取用户信息失败", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建详情对话框
        JDialog detailDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "用户详情", true);
        detailDialog.setLayout(new BorderLayout());
        detailDialog.setSize(600, 500);
        detailDialog.setLocationRelativeTo(this);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);

        // 1. 基本信息面板
        JPanel basicInfoPanel = createBasicInfoPanel(userDetail);
        mainPanel.add(basicInfoPanel, BorderLayout.NORTH);

        // 2. 余额信息面板
        JPanel balancePanel = createBalancePanel(userDetail);
        mainPanel.add(new JScrollPane(balancePanel), BorderLayout.CENTER);

        // 3. 最近交易面板
        JPanel transactionPanel = createTransactionPanel(userDetail);
        mainPanel.add(transactionPanel, BorderLayout.SOUTH);

        // 4. 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        closeButton.addActionListener(e -> detailDialog.dispose());
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        detailDialog.add(mainPanel);
        detailDialog.setVisible(true);
    }

    private JPanel createBasicInfoPanel(Map<String, Object> userDetail) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                "基本信息",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 12),
                new Color(0, 70, 140)
        ));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // 基本信息字段
        String[][] basicFields = {
                {"用户ID", userDetail.get("id").toString()},
                {"用户名", (String) userDetail.get("username")},
                {"真实姓名", (String) userDetail.get("real_name")},
                {"邮箱", (String) userDetail.get("email")},
                {"手机号", (String) userDetail.get("phone")},
                {"国家", (String) userDetail.get("country")},
                {"默认货币", (String) userDetail.get("default_currency")},
                {"账户状态", (String) userDetail.get("status_display")},
                {"注册时间", formatDate(userDetail.get("create_time"))},
                {"最后登录", formatDate(userDetail.get("last_login"))},
                {"最后更新", formatDate(userDetail.get("update_time"))},
                {"总交易次数", userDetail.get("transaction_count").toString() + " 次"},
                {"成功交易", userDetail.get("success_count").toString() + " 次"}
        };

        for (int i = 0; i < basicFields.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            JLabel label = new JLabel(basicFields[i][0] + ":");
            label.setFont(new Font("微软雅黑", Font.BOLD, 12));
            label.setForeground(new Color(70, 70, 70));
            panel.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JLabel value = new JLabel(basicFields[i][1] != null ? basicFields[i][1] : "未设置");
            value.setFont(new Font("微软雅黑", Font.PLAIN, 12));

            // 特殊字段特殊样式
            if ("账户状态".equals(basicFields[i][0])) {
                String status = (String) userDetail.get("status");
                if ("ACTIVE".equals(status)) {
                    value.setForeground(new Color(0, 153, 0));
                } else if ("INACTIVE".equals(status) || "LOCKED".equals(status)) {
                    value.setForeground(Color.RED);
                } else {
                    value.setForeground(Color.ORANGE);
                }
            }

            panel.add(value, gbc);
        }

        return panel;
    }

    private JPanel createBalancePanel(Map<String, Object> userDetail) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                "账户余额",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 12),
                new Color(0, 70, 140)
        ));
        panel.setBackground(Color.WHITE);

        // 获取余额信息
        @SuppressWarnings("unchecked")
        Map<String, Object> balanceInfo = (Map<String, Object>) userDetail.get("balance_info");

        if (balanceInfo != null) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> balances = (List<Map<String, Object>>) balanceInfo.get("balances");

            String[] columns = {"货币", "货币名称", "余额", "最后更新"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);

            for (Map<String, Object> balance : balances) {
                Object[] row = {
                        balance.get("currency"),
                        balance.get("currency_name"),
                        String.format("%.2f", balance.get("balance")),
                        balance.get("update_time")
                };
                model.addRow(row);
            }

            JTable balanceTable = new JTable(model);
            balanceTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            balanceTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
            balanceTable.setRowHeight(30);
            balanceTable.setShowGrid(true);
            balanceTable.setGridColor(new Color(240, 240, 240));

            // 设置列宽
            balanceTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            balanceTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            balanceTable.getColumnModel().getColumn(2).setPreferredWidth(100);
            balanceTable.getColumnModel().getColumn(3).setPreferredWidth(150);

            JScrollPane scrollPane = new JScrollPane(balanceTable);
            scrollPane.setPreferredSize(new Dimension(550, 150));
            panel.add(scrollPane, BorderLayout.CENTER);

            // 总计
            JLabel totalLabel = new JLabel("总计: " + balances.size() + " 种货币");
            totalLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
            totalLabel.setForeground(new Color(0, 70, 140));
            panel.add(totalLabel, BorderLayout.SOUTH);
        } else {
            JLabel noDataLabel = new JLabel("暂无余额信息", JLabel.CENTER);
            noDataLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            noDataLabel.setForeground(Color.GRAY);
            panel.add(noDataLabel, BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createTransactionPanel(Map<String, Object> userDetail) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                "最近交易记录",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 12),
                new Color(0, 70, 140)
        ));
        panel.setBackground(Color.WHITE);

        // 获取交易记录
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> transactions = (List<Map<String, Object>>) userDetail.get("recent_transactions");

        if (transactions != null && !transactions.isEmpty()) {
            String[] columns = {"交易号", "类型", "金额", "状态", "时间"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);

            for (Map<String, Object> trans : transactions) {
                Object[] row = {
                        trans.get("transaction_no"),
                        trans.get("type_display"),
                        trans.get("from_amount") + " " + trans.get("from_currency"),
                        trans.get("status_display"),
                        trans.get("create_time")
                };
                model.addRow(row);
            }

            JTable transTable = new JTable(model);
            transTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            transTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
            transTable.setRowHeight(30);

            // 设置列宽
            transTable.getColumnModel().getColumn(0).setPreferredWidth(120);
            transTable.getColumnModel().getColumn(1).setPreferredWidth(80);
            transTable.getColumnModel().getColumn(2).setPreferredWidth(120);
            transTable.getColumnModel().getColumn(3).setPreferredWidth(80);
            transTable.getColumnModel().getColumn(4).setPreferredWidth(120);

            JScrollPane scrollPane = new JScrollPane(transTable);
            scrollPane.setPreferredSize(new Dimension(550, 150));
            panel.add(scrollPane, BorderLayout.CENTER);
        } else {
            JLabel noDataLabel = new JLabel("暂无交易记录", JLabel.CENTER);
            noDataLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            noDataLabel.setForeground(Color.GRAY);
            panel.add(noDataLabel, BorderLayout.CENTER);
        }

        return panel;
    }

    private String formatDate(Object dateObj) {
        if (dateObj == null) return "未记录";
        try {
            if (dateObj instanceof Timestamp) {
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Timestamp) dateObj);
            } else if (dateObj instanceof java.util.Date) {
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((java.util.Date) dateObj);
            } else if (dateObj instanceof String) {
                return (String) dateObj;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "格式错误";
    }


    private void enableUser(int userId, String username) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要启用用户 " + username + " 吗？",
                "确认启用",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = UserAdminService.updateUserStatus(userId, "ACTIVE", "管理员手动启用");
            if (success) {
                JOptionPane.showMessageDialog(this, "用户启用成功");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "用户启用失败");
            }
        }
    }

    private void disableUser(int userId, String username) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要停用用户 " + username + " 吗？",
                "确认停用",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = UserAdminService.updateUserStatus(userId, "INACTIVE", "管理员手动停用");
            if (success) {
                JOptionPane.showMessageDialog(this, "用户停用成功");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "用户停用失败");
            }
        }
    }

    private void resetPassword(int userId, String username) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要重置用户 " + username + " 的密码吗？\n重置后密码为：123456",
                "确认重置密码",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = UserAdminService.resetUserPassword(userId);
            if (success) {
                JOptionPane.showMessageDialog(this, "密码重置成功，新密码：123456");
            } else {
                JOptionPane.showMessageDialog(this, "密码重置失败");
            }
        }
    }

    private void exportTable() {
        // 创建文件选择器
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出用户表格");
        fileChooser.setApproveButtonText("导出");

        // 设置默认文件名
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String defaultFileName = "用户列表_" + sdf.format(new Date()) + ".txt";
        fileChooser.setSelectedFile(new File(defaultFileName));

        // 设置文件过滤器为TXT
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "文本文件 (*.txt)";
            }
        });

        // 显示保存对话框
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // 确保文件以.txt结尾
            if (!selectedFile.getName().toLowerCase().endsWith(".txt")) {
                selectedFile = new File(selectedFile.getAbsolutePath() + ".txt");
            }

            // 检查文件是否已存在
            if (selectedFile.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // 导出数据
            try {
                exportToTXT(selectedFile);
                JOptionPane.showMessageDialog(this,
                        "导出成功！\n文件已保存到：" + selectedFile.getAbsolutePath(),
                        "导出完成",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportToTXT(File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
            // 写入标题
            writer.println("=".repeat(80));
            writer.println("用户管理系统 - 用户列表");
            writer.println("导出时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println("=".repeat(80));
            writer.println();

            // 写入表头
            String[] columnNames = {
                    "用户ID", "用户名", "真实姓名", "邮箱", "手机号", "国家",
                    "账户状态", "交易次数", "注册时间"
            };

            // 格式化表头
            String headerFormat = "%-8s %-15s %-10s %-25s %-12s %-8s %-10s %-10s %-20s";
            writer.println(String.format(headerFormat, (Object[]) columnNames));
            writer.println("-".repeat(80));

            // 写入数据行
            for (int row = 0; row < userTableModel.getRowCount(); row++) {
                List<String> rowData = new ArrayList<>();

                // 获取每一列的数据
                for (int col = 0; col < 9; col++) {
                    Object value = userTableModel.getValueAt(row, col);
                    rowData.add(value != null ? value.toString() : "");
                }

                // 格式化为对齐的文本
                String rowFormat = "%-8s %-15s %-10s %-25s %-12s %-8s %-10s %-10s %-20s";
                writer.println(String.format(rowFormat, rowData.toArray()));
            }

            // 写入统计信息
            writer.println();
            writer.println("-".repeat(80));
            writer.println("统计信息:");
            writer.println("总用户数: " + userTableModel.getRowCount() + " 个");
            writer.println("导出范围: 第 " + currentPage + " 页");
            writer.println("导出列数: " + 9 + " 列");
            writer.println("=".repeat(80));

        } catch (Exception e) {
            throw new IOException("导出TXT文件失败: " + e.getMessage(), e);
        }
    }
}