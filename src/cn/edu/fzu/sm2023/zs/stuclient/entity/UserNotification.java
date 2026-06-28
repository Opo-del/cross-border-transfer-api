package cn.edu.fzu.sm2023.zs.stuclient.entity;

import java.sql.Timestamp;

public class UserNotification {
    private int id;
    private int userId;
    private int notificationId;
    private boolean isRead;
    private Timestamp readTime;
    private Timestamp createTime;

    // 构造方法
    public UserNotification() {}

    public UserNotification(int userId, int notificationId) {
        this.userId = userId;
        this.notificationId = notificationId;
        this.isRead = false;
    }

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public Timestamp getReadTime() { return readTime; }
    public void setReadTime(Timestamp readTime) { this.readTime = readTime; }

    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
}