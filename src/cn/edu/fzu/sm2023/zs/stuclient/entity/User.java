package cn.edu.fzu.sm2023.zs.stuclient.entity;

public class User {//定义一个类，与数据库表对应
    private String Username;
    private String Password;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return Username;
    }

    public void setUsername(String username) {
        Username = username;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }
}
