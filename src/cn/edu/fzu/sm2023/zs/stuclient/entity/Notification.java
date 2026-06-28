package cn.edu.fzu.sm2023.zs.stuclient.entity;

import java.sql.Timestamp;

public class Notification {
    private int id;
    private String title;
    private String content;
    private int adminId;
    private String adminName;
    private String receiverType; // ALL_USERS, SPECIFIC_USER, USER_GROUP
    private Integer receiverId;
    private boolean isPublished;
    private Timestamp publishTime;
    private Timestamp createTime;
    private Timestamp updateTime;

    // 构造方法
    public Notification() {}

    public Notification(String title, String content, int adminId, String adminName) {
        this.title = title;
        this.content = content;
        this.adminId = adminId;
        this.adminName = adminName;
        this.receiverType = "ALL_USERS";
        this.isPublished = false;
    }

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }

    public String getReceiverType() { return receiverType; }
    public void setReceiverType(String receiverType) { this.receiverType = receiverType; }

    public Integer getReceiverId() { return receiverId; }
    public void setReceiverId(Integer receiverId) { this.receiverId = receiverId; }

    public boolean isPublished() { return isPublished; }
    public void setPublished(boolean published) { isPublished = published; }

    public Timestamp getPublishTime() { return publishTime; }
    public void setPublishTime(Timestamp publishTime) { this.publishTime = publishTime; }

    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }

    public Timestamp getUpdateTime() { return updateTime; }
    public void setUpdateTime(Timestamp updateTime) { this.updateTime = updateTime; }
}