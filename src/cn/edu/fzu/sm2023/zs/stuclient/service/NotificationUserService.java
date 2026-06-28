package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import java.sql.*;
import java.util.*;

public class NotificationUserService {

    // 获取用户的通知列表
    public static List<Map<String, Object>> getUserNotifications(int userId, int page, int pageSize) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            String sql = "SELECT n.*, un.is_read, un.read_time " +
                    "FROM notification n " +
                    "JOIN user_notification un ON n.id = un.notification_id " +
                    "WHERE un.user_id = ? AND n.is_published = TRUE " +
                    "ORDER BY n.publish_time DESC " +
                    "LIMIT ? OFFSET ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, pageSize);
            pstmt.setInt(3, (page - 1) * pageSize);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("is_read", rs.getBoolean("is_read"));
                notification.put("read_time", rs.getTimestamp("read_time"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }

    // 获取用户未读通知数量
    public static int getUnreadCount(int userId) {
        try {
            String sql = "SELECT COUNT(*) as count FROM user_notification un " +
                    "JOIN notification n ON un.notification_id = n.id " +
                    "WHERE un.user_id = ? AND un.is_read = FALSE AND n.is_published = TRUE";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            if (rs.next()) {
                count = rs.getInt("count");
            }

            rs.close();
            pstmt.close();
            return count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 标记通知为已读
    public static boolean markAsRead(int userId, int notificationId) {
        try {
            String sql = "UPDATE user_notification SET is_read = TRUE, read_time = NOW() " +
                    "WHERE user_id = ? AND notification_id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, notificationId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 标记所有通知为已读
    public static boolean markAllAsRead(int userId) {
        try {
            String sql = "UPDATE user_notification SET is_read = TRUE, read_time = NOW() " +
                    "WHERE user_id = ? AND is_read = FALSE";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 获取用户通知总数
    public static int getUserNotificationCount(int userId) {
        try {
            String sql = "SELECT COUNT(*) as total FROM user_notification un " +
                    "JOIN notification n ON un.notification_id = n.id " +
                    "WHERE un.user_id = ? AND n.is_published = TRUE";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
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

    // 删除用户通知（用户侧删除）
    public static boolean deleteUserNotification(int userId, int notificationId) {
        try {
            String sql = "DELETE FROM user_notification WHERE user_id = ? AND notification_id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, notificationId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 获取最新通知（用于显示在用户主界面）
    public static List<Map<String, Object>> getRecentNotifications(int userId, int limit) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            String sql = "SELECT n.id, n.title, n.content, n.admin_name, n.publish_time, un.is_read " +
                    "FROM notification n " +
                    "JOIN user_notification un ON n.id = un.notification_id " +
                    "WHERE un.user_id = ? AND n.is_published = TRUE " +
                    "ORDER BY n.publish_time DESC " +
                    "LIMIT ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("is_read", rs.getBoolean("is_read"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }
}