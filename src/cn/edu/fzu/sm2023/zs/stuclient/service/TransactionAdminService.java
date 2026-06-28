// TransactionAdminService.java
package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class TransactionAdminService {

    public static List<Map<String, Object>> getAllTransactions(int page, int pageSize,
                                                               String status, String type, String startDate, String endDate) {
        List<Map<String, Object>> transactions = new ArrayList<>();

        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT t.*, u.username, u.real_name, a.username as admin_name " +
                            "FROM transaction t " +
                            "LEFT JOIN user u ON t.user_id = u.id " +
                            "LEFT JOIN admin a ON t.admin_id = a.id " +
                            "WHERE 1=1 "
            );

            List<Object> params = new ArrayList<>();

            if (status != null && !status.isEmpty()) {
                sql.append("AND t.status = ? ");
                params.add(status);
            }

            if (type != null && !type.isEmpty()) {
                sql.append("AND t.type = ? ");
                params.add(type);
            }

            if (startDate != null && !startDate.isEmpty()) {
                sql.append("AND DATE(t.create_time) >= ? ");
                params.add(startDate);
            }

            if (endDate != null && !endDate.isEmpty()) {
                sql.append("AND DATE(t.create_time) <= ? ");
                params.add(endDate);
            }

            sql.append("ORDER BY t.create_time DESC ");
            sql.append("LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((page - 1) * pageSize);

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> transaction = new HashMap<>();
                transaction.put("id", rs.getInt("id"));
                transaction.put("transaction_no", rs.getString("transaction_no"));
                transaction.put("user_id", rs.getInt("user_id"));
                transaction.put("username", rs.getString("username"));
                transaction.put("real_name", rs.getString("real_name"));
                transaction.put("type", rs.getString("type"));
                transaction.put("type_display", getTransactionTypeDisplay(rs.getString("type")));
                transaction.put("from_currency", rs.getString("from_currency"));
                transaction.put("from_amount", rs.getBigDecimal("from_amount"));
                transaction.put("to_currency", rs.getString("to_currency"));
                transaction.put("to_amount", rs.getBigDecimal("to_amount"));
                transaction.put("exchange_rate", rs.getBigDecimal("exchange_rate"));
                transaction.put("fee", rs.getBigDecimal("fee"));
                transaction.put("total_amount", rs.getBigDecimal("total_amount"));
                transaction.put("status", rs.getString("status"));
                transaction.put("status_display", getStatusDisplay(rs.getString("status")));
                transaction.put("recipient_name", rs.getString("recipient_name"));
                transaction.put("recipient_country", rs.getString("recipient_country"));
                String riskLevel = rs.getString("risk_level");
                transaction.put("risk_level", riskLevel); // 保留原始值
                transaction.put("risk_level_display", getRiskLevelDisplay(riskLevel));
                transaction.put("admin_name", rs.getString("admin_name"));
                transaction.put("admin_notes", rs.getString("admin_notes"));
                transaction.put("processed_time", rs.getTimestamp("processed_time"));
                transaction.put("create_time", rs.getTimestamp("create_time"));
                transaction.put("remark", rs.getString("remark"));

                transactions.add(transaction);
            }

            pstmt.close();
            rs.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }

    public static int getTransactionCount(String status, String type, String startDate, String endDate) {
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) as total FROM transaction WHERE 1=1 ");
            List<Object> params = new ArrayList<>();

            if (status != null && !status.isEmpty()) {
                sql.append("AND status = ? ");
                params.add(status);
            }

            if (type != null && !type.isEmpty()) {
                sql.append("AND type = ? ");
                params.add(type);
            }

            if (startDate != null && !startDate.isEmpty()) {
                sql.append("AND DATE(create_time) >= ? ");
                params.add(startDate);
            }

            if (endDate != null && !endDate.isEmpty()) {
                sql.append("AND DATE(create_time) <= ? ");
                params.add(endDate);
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

            pstmt.close();
            rs.close();
            return total;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private static String getTransactionTypeDisplay(String type) {
        switch (type) {
            case "EXCHANGE": return "货币兑换";
            case "TRANSFER": return "跨境汇款";
            case "DEPOSIT": return "充值";
            case "WITHDRAW": return "提现";
            case "DOMESTIC": return "境内转账";
            default: return type;
        }
    }

    private static String getStatusDisplay(String status) {
        switch (status) {
            case "PENDING": return "待审核";
            case "PROCESSING": return "处理中";
            case "SUCCESS": return "成功";
            case "FAILED": return "失败";
            case "CANCELLED": return "已取消";
            case "SUSPICIOUS": return "可疑";
            default: return status;
        }

    }

    private static String getRiskLevelDisplay(String riskLevel) {
        if (riskLevel == null) return "中风险";
        switch (riskLevel.toUpperCase()) {
            case "LOW": return "低风险";
            case "MEDIUM": return "中风险";
            case "HIGH": return "高风险";
            default: return riskLevel;
        }
    }

    // 根据交易编号获取交易详情
    public static Map<String, Object> getTransactionByNo(String transactionNo) {
        Map<String, Object> transaction = new HashMap<>();

        try {
            String sql = "SELECT t.*, u.username, u.real_name, a.username as admin_name " +
                    "FROM transaction t " +
                    "LEFT JOIN user u ON t.user_id = u.id " +
                    "LEFT JOIN admin a ON t.admin_id = a.id " +
                    "WHERE t.transaction_no = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, transactionNo);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                transaction.put("id", rs.getInt("id"));
                transaction.put("transaction_no", rs.getString("transaction_no"));
                transaction.put("user_id", rs.getInt("user_id"));
                transaction.put("username", rs.getString("username"));
                transaction.put("real_name", rs.getString("real_name"));
                transaction.put("type", rs.getString("type"));
                transaction.put("type_display", getTransactionTypeDisplay(rs.getString("type")));
                transaction.put("from_currency", rs.getString("from_currency"));
                transaction.put("from_amount", rs.getBigDecimal("from_amount"));
                transaction.put("to_currency", rs.getString("to_currency"));
                transaction.put("to_amount", rs.getBigDecimal("to_amount"));
                transaction.put("exchange_rate", rs.getBigDecimal("exchange_rate"));
                transaction.put("fee", rs.getBigDecimal("fee"));
                transaction.put("total_amount", rs.getBigDecimal("total_amount"));
                transaction.put("status", rs.getString("status"));
                transaction.put("status_display", getStatusDisplay(rs.getString("status")));
                transaction.put("recipient_name", rs.getString("recipient_name"));
                transaction.put("recipient_country", rs.getString("recipient_country"));
                transaction.put("recipient_bank", rs.getString("recipient_bank"));
                transaction.put("recipient_account", rs.getString("recipient_account"));
                transaction.put("risk_level", rs.getString("risk_level"));
                transaction.put("admin_name", rs.getString("admin_name"));
                transaction.put("admin_notes", rs.getString("admin_notes"));
                transaction.put("processed_time", rs.getTimestamp("processed_time"));
                transaction.put("create_time", rs.getTimestamp("create_time"));
                transaction.put("remark", rs.getString("remark"));
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return transaction;
    }

    // 审核交易方法
    public static boolean reviewTransaction(int transactionId, int adminId,
                                            String action, String notes, JComponent parent) {
        try {
            String status = "";
            switch (action.toUpperCase()) {
                case "APPROVE":
                    status = "SUCCESS";
                    break;
                case "REJECT":
                    status = "FAILED";
                    break;
                case "SUSPICIOUS":
                    status = "SUSPICIOUS";
                    break;
                default:
                    JOptionPane.showMessageDialog(parent, "无效的操作类型");
                    return false;
            }

            String sql = "UPDATE transaction SET status = ?, admin_id = ?, " +
                    "admin_notes = ?, processed_time = NOW(), update_time = NOW() " +
                    "WHERE id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, adminId);
            pstmt.setString(3, notes);
            pstmt.setInt(4, transactionId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            // 如果是跨境汇款且审核通过，更新用户余额
            if (rows > 0 && "APPROVE".equalsIgnoreCase(action)) {
                updateUserBalanceForTransaction(transactionId);
            }

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "审核失败: " + e.getMessage());
            return false;
        }
    }
    // 更新用户余额（交易成功后）
    private static void updateUserBalanceForTransaction(int transactionId) {
        try {
            // 获取交易信息
            String sql = "SELECT user_id, from_currency, total_amount, type FROM transaction WHERE id = ?";
            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, transactionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String fromCurrency = rs.getString("from_currency");
                BigDecimal totalAmount = rs.getBigDecimal("total_amount");
                String type = rs.getString("type");

                // 如果是跨境汇款或货币兑换，需要扣款
                if ("TRANSFER".equals(type) || "EXCHANGE".equals(type)) {
                    // 获取用户当前余额
                    String balanceSql = "SELECT balance FROM user_balance WHERE user_id = ? AND currency = ?";
                    PreparedStatement balanceStmt = DB.getConn().prepareStatement(balanceSql);
                    balanceStmt.setInt(1, userId);
                    balanceStmt.setString(2, fromCurrency);
                    ResultSet balanceRs = balanceStmt.executeQuery();

                    if (balanceRs.next()) {
                        BigDecimal currentBalance = balanceRs.getBigDecimal("balance");
                        BigDecimal newBalance = currentBalance.subtract(totalAmount);

                        // 检查余额是否充足
                        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                            // 余额不足，记录日志
                            System.out.println("用户 " + userId + " 余额不足");
                        }

                        // 更新余额
                        String updateSql = "UPDATE user_balance SET balance = ?, update_time = NOW() " +
                                "WHERE user_id = ? AND currency = ?";
                        PreparedStatement updateStmt = DB.getConn().prepareStatement(updateSql);
                        updateStmt.setBigDecimal(1, newBalance);
                        updateStmt.setInt(2, userId);
                        updateStmt.setString(3, fromCurrency);
                        updateStmt.executeUpdate();
                        updateStmt.close();
                    }
                    balanceRs.close();
                    balanceStmt.close();
                }
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}