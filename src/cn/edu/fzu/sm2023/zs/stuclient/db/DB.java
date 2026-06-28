package cn.edu.fzu.sm2023.zs.stuclient.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DB {
    static final String DB_URL="jdbc:mysql://127.0.0.1:3306/stuweb2023a?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=GMT%2B8";
    static final String DB_USER="root";
    static final String DB_PASSWORD="mysql";
    static Connection conn=null;//数据连接
    static Statement stmt=null;//连接状态
    static ResultSet rs=null;//查询结果

    public static Connection getConn(){
        if(conn==null){ //  如果为空 创建数据库连接
            try {
                conn= DriverManager.getConnection(DB_URL,DB_USER,DB_PASSWORD);//创建数据库的连接
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        return conn;
    }
    public static Statement getStmt(){
        if(stmt==null){
            try {
                stmt=getConn().createStatement();//获取数据库的连接，并创建连接状态
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        return stmt;//返回连接状态
    }
    public static ResultSet runQuery(String sql){
        try {
            return getStmt().executeQuery(sql);//查询数据
        }catch(Exception e){
            throw  new RuntimeException(e);//抛出异常
        }
    }
    public static int runUpdate(String sql){
        try {
            return getStmt().executeUpdate(sql);
        }catch(Exception e){
            throw  new RuntimeException(e);
        }
    }
}
