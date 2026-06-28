package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;

import java.sql.*;
import java.util.*;

public class NotificationAdminService {

    // 创建新通知（草稿状态）
    public static boolean createNotification(String title, String content, int adminId, String adminName) {
        try {
            String sql = "INSERT INTO notification (title, content, admin_id, admin_name, " +
                    "receiver_type, is_published) " +
                    "VALUES (?, ?, ?, ?, 'ALL_USERS', FALSE)";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, title);
            pstmt.setString(2, content);
            pstmt.setInt(3, adminId);
            pstmt.setString(4, adminName);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 发布通知给所有用户
    public static boolean publishNotification(int notificationId) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DB.getConn();
            conn.setAutoCommit(false);

            // 1. 更新通知为已发布状态
            String sql1 = "UPDATE notification SET is_published = TRUE, " +
                    "publish_time = NOW() WHERE id = ?";
            pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, notificationId);
            pstmt1.executeUpdate();

            // 2. 给所有活跃用户创建通知记录
            String sql2 = "INSERT INTO user_notification (user_id, notification_id) " +
                    "SELECT id, ? FROM user WHERE status = 'ACTIVE'";
            pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, notificationId);
            pstmt2.executeUpdate();

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (pstmt1 != null) pstmt1.close();
                if (pstmt2 != null) pstmt2.close();
                //if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 获取所有通知列表（管理员查看）
    public static List<Map<String, Object>> getAllNotifications(int page, int pageSize) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            String sql = "SELECT n.*, " +
                    "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id) as receiver_count " +
                    "FROM notification n " +
                    "ORDER BY n.create_time DESC " +
                    "LIMIT ? OFFSET ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, (page - 1) * pageSize);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_id", rs.getInt("admin_id"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("receiver_type", rs.getString("receiver_type"));
                notification.put("receiver_count", rs.getInt("receiver_count"));
                notification.put("is_published", rs.getBoolean("is_published"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("create_time", rs.getTimestamp("create_time"));
                notification.put("update_time", rs.getTimestamp("update_time"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }

    // 获取通知总数
    public static int getNotificationCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DB.getConn(); // 获取连接
            String sql = "SELECT COUNT(*) as total FROM notification";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            // 注意：只关闭语句和结果集，不要关闭连接
            try { if (rs != null) rs.close(); } catch (Exception e) { e.printStackTrace(); }
            try { if (pstmt != null) pstmt.close(); } catch (Exception e) { e.printStackTrace(); }
            // 不要关闭连接：try { if (conn != null) conn.close(); }
        }
    }

    // 删除通知
    public static boolean deleteNotification(int notificationId) {
        try {
            // 先删除用户通知关联记录
            String sql1 = "DELETE FROM user_notification WHERE notification_id = ?";
            PreparedStatement pstmt1 = DB.getConn().prepareStatement(sql1);
            pstmt1.setInt(1, notificationId);
            pstmt1.executeUpdate();
            pstmt1.close();

            // 再删除通知本身
            String sql2 = "DELETE FROM notification WHERE id = ?";
            PreparedStatement pstmt2 = DB.getConn().prepareStatement(sql2);
            pstmt2.setInt(1, notificationId);
            int rows = pstmt2.executeUpdate();
            pstmt2.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 获取通知详情
    public static Map<String, Object> getNotificationDetail(int notificationId) {
        Map<String, Object> notification = new HashMap<>();

        try {
            String sql = "SELECT n.*, " +
                    "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id) as receiver_count, " +
                    "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id AND un.is_read = TRUE) as read_count " +
                    "FROM notification n WHERE n.id = ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, notificationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_id", rs.getInt("admin_id"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("receiver_type", rs.getString("receiver_type"));
                notification.put("receiver_count", rs.getInt("receiver_count"));
                notification.put("read_count", rs.getInt("read_count"));
                notification.put("is_published", rs.getBoolean("is_published"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("create_time", rs.getTimestamp("create_time"));
                notification.put("update_time", rs.getTimestamp("update_time"));
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notification;
    }

    // 修改通知内容
    public static boolean updateNotification(int notificationId, String title, String content) {
        try {
            String sql = "UPDATE notification SET title = ?, content = ?, update_time = NOW() " +
                    "WHERE id = ? AND is_published = FALSE";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setString(1, title);
            pstmt.setString(2, content);
            pstmt.setInt(3, notificationId);

            int rows = pstmt.executeUpdate();
            pstmt.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 批量删除通知
    public static boolean deleteNotifications(List<Integer> notificationIds) {
        if (notificationIds == null || notificationIds.isEmpty()) {
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DB.getConn();
            conn.setAutoCommit(false);

            // 构建IN子句
            StringBuilder inClause = new StringBuilder();
            for (int i = 0; i < notificationIds.size(); i++) {
                inClause.append("?");
                if (i < notificationIds.size() - 1) {
                    inClause.append(",");
                }
            }

            // 1. 删除用户通知关联记录
            String sql1 = "DELETE FROM user_notification WHERE notification_id IN (" + inClause + ")";
            pstmt1 = conn.prepareStatement(sql1);
            for (int i = 0; i < notificationIds.size(); i++) {
                pstmt1.setInt(i + 1, notificationIds.get(i));
            }
            pstmt1.executeUpdate();

            // 2. 删除通知本身
            String sql2 = "DELETE FROM notification WHERE id IN (" + inClause + ")";
            pstmt2 = conn.prepareStatement(sql2);
            for (int i = 0; i < notificationIds.size(); i++) {
                pstmt2.setInt(i + 1, notificationIds.get(i));
            }
            int rows = pstmt2.executeUpdate();

            conn.commit();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (pstmt1 != null) pstmt1.close();
                if (pstmt2 != null) pstmt2.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 获取通知统计信息
    public static Map<String, Object> getNotificationStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // 总通知数
            String sql1 = "SELECT COUNT(*) as total FROM notification";
            ResultSet rs1 = DB.runQuery(sql1);
            if (rs1.next()) {
                stats.put("total_count", rs1.getInt("total"));
            }
            rs1.close();

            // 已发布通知数
            String sql2 = "SELECT COUNT(*) as published FROM notification WHERE is_published = TRUE";
            ResultSet rs2 = DB.runQuery(sql2);
            if (rs2.next()) {
                stats.put("published_count", rs2.getInt("published"));
            }
            rs2.close();

            // 草稿数
            String sql3 = "SELECT COUNT(*) as draft FROM notification WHERE is_published = FALSE";
            ResultSet rs3 = DB.runQuery(sql3);
            if (rs3.next()) {
                stats.put("draft_count", rs3.getInt("draft"));
            }
            rs3.close();

            // ==== 修复：总接收用户数 ====
            // 方法1：统计不重复的接收用户总数
            String sql4 = "SELECT COUNT(DISTINCT un.user_id) as total_receivers " +
                    "FROM user_notification un " +
                    "JOIN notification n ON un.notification_id = n.id " +
                    "WHERE n.is_published = TRUE";
            ResultSet rs4 = DB.runQuery(sql4);
            if (rs4.next()) {
                stats.put("total_receivers", rs4.getInt("total_receivers"));
            } else {
                stats.put("total_receivers", 0);
            }
            rs4.close();

            // 可选：同时显示活跃用户总数作为参考
            String sql5 = "SELECT COUNT(*) as active_users FROM user WHERE status = 'ACTIVE'";
            ResultSet rs5 = DB.runQuery(sql5);
            if (rs5.next()) {
                stats.put("active_users", rs5.getInt("active_users"));
            } else {
                stats.put("active_users", 0);
            }
            rs5.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }

    // 搜索通知
    public static List<Map<String, Object>> searchNotifications(String keyword, String status,
                                                                int page, int pageSize) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT n.*, " +
                            "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id) as receiver_count " +
                            "FROM notification n WHERE 1=1 "
            );

            List<Object> params = new ArrayList<>();

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (n.title LIKE ? OR n.content LIKE ?) ");
                String likeKeyword = "%" + keyword + "%";
                params.add(likeKeyword);
                params.add(likeKeyword);
            }

            if (status != null && !status.trim().isEmpty()) {
                if ("published".equals(status)) {
                    sql.append("AND n.is_published = TRUE ");
                } else if ("draft".equals(status)) {
                    sql.append("AND n.is_published = FALSE ");
                }
            }

            sql.append("ORDER BY n.create_time DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((page - 1) * pageSize);

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_id", rs.getInt("admin_id"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("receiver_type", rs.getString("receiver_type"));
                notification.put("receiver_count", rs.getInt("receiver_count"));
                notification.put("is_published", rs.getBoolean("is_published"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("create_time", rs.getTimestamp("create_time"));
                notification.put("update_time", rs.getTimestamp("update_time"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }

    // 在 NotificationAdminService 类中添加搜索方法
    public static List<Map<String, Object>> searchNotificationsById(int notificationId, int page, int pageSize) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            String sql = "SELECT n.*, " +
                    "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id) as receiver_count " +
                    "FROM notification n " +
                    "WHERE n.id = ? " +
                    "ORDER BY n.create_time DESC " +
                    "LIMIT ? OFFSET ?";

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, notificationId);
            pstmt.setInt(2, pageSize);
            pstmt.setInt(3, (page - 1) * pageSize);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_id", rs.getInt("admin_id"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("receiver_type", rs.getString("receiver_type"));
                notification.put("receiver_count", rs.getInt("receiver_count"));
                notification.put("is_published", rs.getBoolean("is_published"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("create_time", rs.getTimestamp("create_time"));
                notification.put("update_time", rs.getTimestamp("update_time"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }

    // 添加按ID搜索的计数方法
    public static int getNotificationCountById(int notificationId) {
        try {
            String sql = "SELECT COUNT(*) as total FROM notification WHERE id = ?";
            PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
            pstmt.setInt(1, notificationId);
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

    // 添加按状态筛选的方法
    public static List<Map<String, Object>> getNotificationsByStatus(String status, int page, int pageSize) {
        List<Map<String, Object>> notifications = new ArrayList<>();

        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT n.*, " +
                            "(SELECT COUNT(*) FROM user_notification un WHERE un.notification_id = n.id) as receiver_count " +
                            "FROM notification n WHERE 1=1 "
            );

            if ("published".equals(status)) {
                sql.append("AND n.is_published = TRUE ");
            } else if ("draft".equals(status)) {
                sql.append("AND n.is_published = FALSE ");
            }
            // "all" 或其他值显示全部

            sql.append("ORDER BY n.create_time DESC LIMIT ? OFFSET ?");

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, (page - 1) * pageSize);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", rs.getInt("id"));
                notification.put("title", rs.getString("title"));
                notification.put("content", rs.getString("content"));
                notification.put("admin_id", rs.getInt("admin_id"));
                notification.put("admin_name", rs.getString("admin_name"));
                notification.put("receiver_type", rs.getString("receiver_type"));
                notification.put("receiver_count", rs.getInt("receiver_count"));
                notification.put("is_published", rs.getBoolean("is_published"));
                notification.put("publish_time", rs.getTimestamp("publish_time"));
                notification.put("create_time", rs.getTimestamp("create_time"));
                notification.put("update_time", rs.getTimestamp("update_time"));

                notifications.add(notification);
            }

            rs.close();
            pstmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return notifications;
    }

    // 添加按状态计数的方桋
    public static int getNotificationCountByStatus(String status) {
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) as total FROM notification WHERE 1=1 ");

            if ("published".equals(status)) {
                sql.append("AND is_published = TRUE ");
            } else if ("draft".equals(status)) {
                sql.append("AND is_published = FALSE ");
            }
            // "all" 或其他值统计全部

            PreparedStatement pstmt = DB.getConn().prepareStatement(sql.toString());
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
}