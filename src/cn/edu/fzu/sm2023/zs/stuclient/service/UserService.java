package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class UserService {

    /**
     * 获取用户信息
     */
    public static Map<String, String> getUserInfo(int userId) {
        Map<String, String> userInfo = new HashMap<>();

        try {
            String sql = "SELECT username, real_name, email, phone, country, " +
                    "default_currency, account_balance, last_login " +
                    "FROM user WHERE id = ?";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    userInfo.put("username", rs.getString("username"));
                    userInfo.put("real_name", rs.getString("real_name"));
                    userInfo.put("email", rs.getString("email"));
                    userInfo.put("phone", rs.getString("phone"));
                    userInfo.put("country", rs.getString("country"));
                    userInfo.put("default_currency", rs.getString("default_currency"));
                    userInfo.put("account_balance", rs.getString("account_balance"));

                    Timestamp lastLoginTimestamp = rs.getTimestamp("last_login");
                    if (lastLoginTimestamp != null) {
                        Date lastLogin = new Date(lastLoginTimestamp.getTime());
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        userInfo.put("last_login", sdf.format(lastLogin));
                    } else {
                        userInfo.put("last_login", "从未登录");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return userInfo;
    }

    /**
     * 获取用户交易历史
     */
    public static ResultSet getTransactionHistory(int userId) {
        try {
            String sql = "SELECT transaction_no, type, from_currency, from_amount, " +
                    "to_currency, to_amount, exchange_rate, fee, status, create_time " +
                    "FROM transaction WHERE user_id = ? ORDER BY create_time DESC LIMIT 100";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            return pstmt.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 更新用户最后登录时间
     */
    public static boolean updateLastLogin(int userId) {
        try {
            String sql = "UPDATE user SET last_login = NOW() WHERE id = ?";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                int rows = pstmt.executeUpdate();
                return rows > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取用户余额
     */
    public static String getUserBalance(int userId) {
        try {
            String sql = "SELECT account_balance, default_currency FROM user WHERE id = ?";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    String balance = rs.getString("account_balance");
                    String currency = rs.getString("default_currency");
                    return balance + " " + currency;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0.00";
    }

    /**
     * 检查用户是否存在
     */
    public static boolean checkUserExists(String username, String password) {
        try {
            String sql = "SELECT id FROM user WHERE username = ? AND password = ? AND status = 'ACTIVE'";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}