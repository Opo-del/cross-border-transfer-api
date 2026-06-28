package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

public class UserAdminService {

    // 获取所有用户列表 - 新增重载方法支持搜索类型
    public static List<Map<String, Object>> getAllUsers(int page, int pageSize,
                                                        String search, String searchType, String status) {
        List<Map<String, Object>> users = new ArrayList<>();

        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT u.*, COUNT(t.id) as transaction_count " +
                            "FROM user u " +
                            "LEFT JOIN transaction t ON u.id = t.user_id " +
                            "WHERE 1=1 "
            );

            List<Object> params = new ArrayList<>();

            // 根据搜索类型构建查询条件
            if (search != null && !search.isEmpty()) {
                if (searchType != null) {
                    switch (searchType) {
                        case "id":
                            // 精确匹配用户ID
                            sql.append("AND u.id = ? ");
                            try {
                                params.add(Integer.parseInt(search));
                            } catch (NumberFormatException e) {
                                // 如果搜索内容不是数字，返回空列表
                                return users;
                            }
                            break;
                        case "username":
                            // 用户名精确匹配或模糊匹配
                            sql.append("AND u.username LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "real_name":
                            // 真实姓名模糊匹配
                            sql.append("AND u.real_name LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "email":
                            // 邮箱模糊匹配
                            sql.append("AND u.email LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "phone":
                            // 手机号模糊匹配
                            sql.append("AND u.phone LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        default:
                            // 默认情况：在所有字段中模糊搜索
                            sql.append("AND (u.username LIKE ? OR u.real_name LIKE ? OR u.email LIKE ? OR u.phone LIKE ?) ");
                            String searchParam = "%" + search + "%";
                            params.add(searchParam);
                            params.add(searchParam);
                            params.add(searchParam);
                            params.add(searchParam);
                            break;
                    }
                } else {
                    // 如果没有指定搜索类型，默认在所有字段中模糊搜索
                    sql.append("AND (u.username LIKE ? OR u.real_name LIKE ? OR u.email LIKE ? OR u.phone LIKE ?) ");
                    String searchParam = "%" + search + "%";
                    params.add(searchParam);
                    params.add(searchParam);
                    params.add(searchParam);
                    params.add(searchParam);
                }
            }

            if (status != null && !status.isEmpty()) {
                sql.append("AND u.status = ? ");
                params.add(status);
            }

            sql.append("GROUP BY u.id ");
            sql.append("ORDER BY u.create_time DESC ");
            sql.append("LIMIT ? OFFSET ?");

            params.add(pageSize);
            params.add((page - 1) * pageSize);

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("id", rs.getInt("id"));
                user.put("username", rs.getString("username"));
                user.put("real_name", rs.getString("real_name"));
                user.put("email", rs.getString("email"));
                user.put("phone", rs.getString("phone"));
                user.put("country", rs.getString("country"));
                user.put("default_currency", rs.getString("default_currency"));
                user.put("status", rs.getString("status"));
                user.put("status_display", getStatusDisplay(rs.getString("status")));
                user.put("last_login", rs.getTimestamp("last_login"));
                user.put("create_time", rs.getTimestamp("create_time"));
                user.put("transaction_count", rs.getInt("transaction_count"));

                // 获取用户余额
                user.put("balance", getUserBalance(rs.getInt("id")));

                users.add(user);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    // 保持旧方法向后兼容
    public static List<Map<String, Object>> getAllUsers(int page, int pageSize,
                                                        String search, String status) {
        return getAllUsers(page, pageSize, search, null, status);
    }

    // 获取用户总数 - 新增重载方法支持搜索类型
    public static int getUserCount(String search, String searchType, String status) {
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) as total FROM user WHERE 1=1 ");
            List<Object> params = new ArrayList<>();

            // 根据搜索类型构建查询条件
            if (search != null && !search.isEmpty()) {
                if (searchType != null) {
                    switch (searchType) {
                        case "id":
                            // 精确匹配用户ID
                            sql.append("AND id = ? ");
                            try {
                                params.add(Integer.parseInt(search));
                            } catch (NumberFormatException e) {
                                // 如果搜索内容不是数字，返回0
                                return 0;
                            }
                            break;
                        case "username":
                            // 用户名模糊匹配
                            sql.append("AND username LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "real_name":
                            // 真实姓名模糊匹配
                            sql.append("AND real_name LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "email":
                            // 邮箱模糊匹配
                            sql.append("AND email LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        case "phone":
                            // 手机号模糊匹配
                            sql.append("AND phone LIKE ? ");
                            params.add("%" + search + "%");
                            break;
                        default:
                            // 默认情况：在所有字段中模糊搜索
                            sql.append("AND (username LIKE ? OR real_name LIKE ? OR email LIKE ? OR phone LIKE ?) ");
                            String searchParam = "%" + search + "%";
                            params.add(searchParam);
                            params.add(searchParam);
                            params.add(searchParam);
                            params.add(searchParam);
                            break;
                    }
                } else {
                    // 如果没有指定搜索类型，默认在所有字段中模糊搜索
                    sql.append("AND (username LIKE ? OR real_name LIKE ? OR email LIKE ? OR phone LIKE ?) ");
                    String searchParam = "%" + search + "%";
                    params.add(searchParam);
                    params.add(searchParam);
                    params.add(searchParam);
                    params.add(searchParam);
                }
            }

            if (status != null && !status.isEmpty()) {
                sql.append("AND status = ? ");
                params.add(status);
            }

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            int total = 0;
            if (rs.next()) {
                total = rs.getInt("total");
            }

            rs.close();
            pstmt.close();
            return total;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 保持旧方法向后兼容
    public static int getUserCount(String search, String status) {
        return getUserCount(search, null, status);
    }

    // 获取用户详细信息
    public static Map<String, Object> getUserDetail(int userId) {
        Map<String, Object> userDetail = new HashMap<>();

        try {
            String sql = "SELECT u.*, " +
                    "(SELECT COUNT(*) FROM transaction WHERE user_id = u.id) as transaction_count, " +
                    "(SELECT COUNT(*) FROM transaction WHERE user_id = u.id AND status = 'SUCCESS') as success_count " +
                    "FROM user u WHERE u.id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                userDetail.put("id", rs.getInt("id"));
                userDetail.put("username", rs.getString("username"));
                userDetail.put("real_name", rs.getString("real_name"));
                userDetail.put("email", rs.getString("email"));
                userDetail.put("phone", rs.getString("phone"));
                userDetail.put("country", rs.getString("country"));
                userDetail.put("default_currency", rs.getString("default_currency"));
                userDetail.put("status", rs.getString("status"));
                userDetail.put("status_display", getStatusDisplay(rs.getString("status")));
                userDetail.put("last_login", rs.getTimestamp("last_login"));
                userDetail.put("create_time", rs.getTimestamp("create_time"));
                userDetail.put("update_time", rs.getTimestamp("update_time"));
                userDetail.put("transaction_count", rs.getInt("transaction_count"));
                userDetail.put("success_count", rs.getInt("success_count"));

                // 获取用户余额详情
                Map<String, Object> balanceInfo = getUserBalanceDetail(userId);
                userDetail.put("balance_info", balanceInfo);

                // 获取最近交易
                List<Map<String, Object>> recentTransactions = getUserRecentTransactions(userId, 5);
                userDetail.put("recent_transactions", recentTransactions);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return userDetail;
    }

    // 获取用户余额详情
    private static Map<String, Object> getUserBalanceDetail(int userId) {
        Map<String, Object> balanceDetail = new HashMap<>();

        try {
            String sql = "SELECT ub.*, c.name as currency_name " +
                    "FROM user_balance ub " +
                    "LEFT JOIN currency c ON ub.currency = c.code " +
                    "WHERE ub.user_id = ? " +
                    "ORDER BY ub.balance DESC";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            List<Map<String, Object>> balances = new ArrayList<>();
            BigDecimal totalValue = BigDecimal.ZERO;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                Map<String, Object> balance = new HashMap<>();
                String currency = rs.getString("currency");
                BigDecimal balanceAmount = rs.getBigDecimal("balance");
                String currencyName = rs.getString("currency_name");
                Timestamp updateTime = rs.getTimestamp("update_time");

                balance.put("currency", currency);
                balance.put("currency_name", currencyName);
                balance.put("balance", balanceAmount);
                balance.put("update_time", sdf.format(updateTime));

                balances.add(balance);
            }

            balanceDetail.put("balances", balances);
            balanceDetail.put("total", balances.size());

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return balanceDetail;
    }

    // 获取用户最近交易
    private static List<Map<String, Object>> getUserRecentTransactions(int userId, int limit) {
        List<Map<String, Object>> transactions = new ArrayList<>();

        try {
            String sql = "SELECT t.*, " +
                    "(SELECT name FROM currency WHERE code = t.from_currency) as from_currency_name, " +
                    "(SELECT name FROM currency WHERE code = t.to_currency) as to_currency_name " +
                    "FROM transaction t " +
                    "WHERE t.user_id = ? " +
                    "ORDER BY t.create_time DESC " +
                    "LIMIT ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);
            ResultSet rs = pstmt.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            while (rs.next()) {
                Map<String, Object> transaction = new HashMap<>();
                transaction.put("id", rs.getInt("id"));
                transaction.put("transaction_no", rs.getString("transaction_no"));
                transaction.put("type", rs.getString("type"));
                transaction.put("type_display", getTransactionTypeDisplay(rs.getString("type")));
                transaction.put("from_amount", rs.getBigDecimal("from_amount"));
                transaction.put("from_currency", rs.getString("from_currency"));
                transaction.put("from_currency_name", rs.getString("from_currency_name"));
                transaction.put("to_amount", rs.getBigDecimal("to_amount"));
                transaction.put("to_currency", rs.getString("to_currency"));
                transaction.put("to_currency_name", rs.getString("to_currency_name"));
                transaction.put("status", rs.getString("status"));
                transaction.put("status_display", getTransactionStatusDisplay(rs.getString("status")));
                transaction.put("create_time", sdf.format(rs.getTimestamp("create_time")));

                transactions.add(transaction);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // 获取用户余额（简化版本，供列表显示）
    private static Map<String, Object> getUserBalance(int userId) {
        Map<String, Object> balanceInfo = new HashMap<>();

        try {
            String sql = "SELECT currency, balance FROM user_balance WHERE user_id = ?";
            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);

            ResultSet rs = pstmt.executeQuery();
            Map<String, String> balances = new HashMap<>();
            BigDecimal totalCNY = BigDecimal.ZERO;

            while (rs.next()) {
                String currency = rs.getString("currency");
                BigDecimal balance = rs.getBigDecimal("balance");
                balances.put(currency, String.format("%.2f", balance));

                // 这里简化处理，实际需要根据汇率转换
                if ("CNY".equals(currency)) {
                    totalCNY = totalCNY.add(balance);
                }
            }

            balanceInfo.put("balances", balances);
            balanceInfo.put("total_cny", String.format("%.2f", totalCNY));

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return balanceInfo;
    }

    // 更新用户状态
    public static boolean updateUserStatus(int userId, String status, String reason) {
        try {
            String sql = "UPDATE user SET status = ?, update_time = NOW() WHERE id = ?";
            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            // 记录操作日志
            if (rows > 0) {
                logAdminAction("UPDATE_USER_STATUS", userId,
                        "更新用户状态为: " + getStatusDisplay(status) + ", 原因: " + reason);
            }

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 重置用户密码
    public static boolean resetUserPassword(int userId) {
        try {
            // 默认密码为123456（使用MD5加密）
            String defaultPassword = "123456";

            String sql = "UPDATE user SET password = MD5(?), update_time = NOW() WHERE id = ?";
            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, defaultPassword);
            pstmt.setInt(2, userId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            if (rows > 0) {
                logAdminAction("RESET_PASSWORD", userId, "重置用户密码为默认密码");
            }

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 添加新用户
    public static boolean addNewUser(String username, String password, String realName,
                                     String email, String phone, String country,
                                     String defaultCurrency, String status) {
        try {
            // 检查用户名是否已存在
            String checkSql = "SELECT id FROM user WHERE username = ?";
            PreparedStatement checkStmt = DB.getConn().prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                rs.close();
                checkStmt.close();
                return false; // 用户名已存在
            }
            rs.close();
            checkStmt.close();

            // 插入新用户
            String sql = "INSERT INTO user (username, password, real_name, email, phone, " +
                    "country, default_currency, status, create_time, update_time) " +
                    "VALUES (?, MD5(?), ?, ?, ?, ?, ?, ?, NOW(), NOW())";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, realName);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, country);
            pstmt.setString(7, defaultCurrency);
            pstmt.setString(8, status);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            if (rows > 0) {
                // 获取新用户的ID
                String getIdSql = "SELECT id FROM user WHERE username = ?";
                PreparedStatement getIdStmt = DB.getConn().prepareStatement(getIdSql);
                getIdStmt.setString(1, username);
                ResultSet newUserRs = getIdStmt.executeQuery();

                if (newUserRs.next()) {
                    int newUserId = newUserRs.getInt("id");

                    // 为新用户创建默认余额记录
                    createDefaultBalance(newUserId, defaultCurrency);

                    // 记录操作日志
                    logAdminAction("ADD_USER", newUserId, "添加新用户: " + username);
                }

                newUserRs.close();
                getIdStmt.close();
            }

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 创建默认余额记录
    private static void createDefaultBalance(int userId, String defaultCurrency) {
        try {
            String sql = "INSERT INTO user_balance (user_id, currency, balance, create_time, update_time) " +
                    "VALUES (?, ?, 0.00, NOW(), NOW()) " +
                    "ON DUPLICATE KEY UPDATE update_time = NOW()";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, defaultCurrency);
            pstmt.executeUpdate();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 更新用户信息
    public static boolean updateUserInfo(int userId, String realName, String email,
                                         String phone, String country, String defaultCurrency,
                                         String status) {
        try {
            String sql = "UPDATE user SET real_name = ?, email = ?, phone = ?, " +
                    "country = ?, default_currency = ?, status = ?, update_time = NOW() " +
                    "WHERE id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, realName);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, country);
            pstmt.setString(5, defaultCurrency);
            pstmt.setString(6, status);
            pstmt.setInt(7, userId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            if (rows > 0) {
                logAdminAction("UPDATE_USER_INFO", userId,
                        "更新用户信息: " + realName + " (" + email + ")");
            }

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 获取系统统计信息
    public static Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            String sql = "SELECT " +
                    "(SELECT COUNT(*) FROM user) as total_users, " +
                    "(SELECT COUNT(*) FROM user WHERE status = 'ACTIVE') as active_users, " +
                    "(SELECT COUNT(*) FROM user WHERE status = 'INACTIVE') as inactive_users, " +
                    "(SELECT COUNT(*) FROM user WHERE status = 'LOCKED') as locked_users, " +
                    "(SELECT COUNT(*) FROM user WHERE DATE(create_time) = CURDATE()) as today_new_users, " +
                    "(SELECT COUNT(*) FROM transaction) as total_transactions, " +
                    "(SELECT SUM(from_amount) FROM transaction WHERE status = 'SUCCESS') as total_transaction_amount, " +
                    "(SELECT SUM(fee) FROM transaction WHERE status = 'SUCCESS') as total_fee_amount";

            ResultSet rs = DB.runQuery(sql);
            if (rs.next()) {
                stats.put("total_users", rs.getInt("total_users"));
                stats.put("active_users", rs.getInt("active_users"));
                stats.put("inactive_users", rs.getInt("inactive_users"));
                stats.put("locked_users", rs.getInt("locked_users"));
                stats.put("today_new_users", rs.getInt("today_new_users"));
                stats.put("total_transactions", rs.getInt("total_transactions"));
                stats.put("total_transaction_amount", rs.getBigDecimal("total_transaction_amount"));
                stats.put("total_fee_amount", rs.getBigDecimal("total_fee_amount"));
            }
            rs.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }

    // 记录管理员操作
    private static void logAdminAction(String action, int targetId, String details) {
        try {
            // 注意：这里需要有一个 admin_log 表，如果没有可以先创建
            String sql = "INSERT INTO admin_log (admin_id, action, target_id, details, ip_address, create_time) " +
                    "VALUES (1, ?, ?, ?, '127.0.0.1', NOW())";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, action);
            pstmt.setInt(2, targetId);
            pstmt.setString(3, details);
            pstmt.executeUpdate();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 辅助方法：获取状态显示
    private static String getStatusDisplay(String status) {
        if (status == null) return "未知";

        switch (status.toUpperCase()) {
            case "ACTIVE": return "正常";
            case "INACTIVE": return "停用";
            case "LOCKED": return "锁定";
            case "PENDING": return "待激活";
            default: return status;
        }
    }

    // 辅助方法：获取交易类型显示
    private static String getTransactionTypeDisplay(String type) {
        if (type == null) return "未知";

        switch (type.toUpperCase()) {
            case "EXCHANGE": return "货币兑换";
            case "TRANSFER": return "跨境汇款";
            case "DEPOSIT": return "充值";
            case "WITHDRAW": return "提现";
            case "DOMESTIC": return "境内转账";
            default: return type;
        }
    }

    // 辅助方法：获取交易状态显示
    private static String getTransactionStatusDisplay(String status) {
        if (status == null) return "未知";

        switch (status.toUpperCase()) {
            case "PENDING": return "待审核";
            case "PROCESSING": return "处理中";
            case "SUCCESS": return "成功";
            case "FAILED": return "失败";
            case "CANCELLED": return "已取消";
            case "SUSPICIOUS": return "可疑";
            default: return status;
        }
    }
}