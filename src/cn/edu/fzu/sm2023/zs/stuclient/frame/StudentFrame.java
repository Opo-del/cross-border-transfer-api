package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;
import cn.edu.fzu.sm2023.zs.stuclient.entity.Student;
import cn.edu.fzu.sm2023.zs.stuclient.entity.User;
import cn.edu.fzu.sm2023.zs.stuclient.model.StudentTableModel;

import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StudentFrame extends JFrame {
    private User user;
    private JPanel contentPane;
    private JTable stuTable;
    private StudentTableModel studentTableModel;
    private ArrayList<Student> studentList;
    private StudentFrame student;

    StudentFrame(User user){
        this.setTitle("学生管理系统");
        this.setSize(1024,768);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.setLocationRelativeTo(null);
        ImageIcon imageIcon = new ImageIcon("res/img/img.png");
        this.setIconImage(imageIcon.getImage());
        this.user=user;
        initUI();//调用初始化UI的函数
        initDataPanel();
    }

    private void initDataPanel() {
        contentPane=new JPanel();//显示学生信息的面板
        contentPane.setLayout(new BorderLayout());
        contentPane.setBackground(Color.GRAY);
        contentPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        this.add(contentPane,BorderLayout.CENTER);
        stuTable=new JTable();//创建一张表格 显示学生信息
        List<String> colName=new ArrayList<>();
        colName.add("序号");
        colName.add("姓名");
        colName.add("学号");
        colName.add("年龄");
        colName.add("电话");
        colName.add("住址");
        String sql="select * from student";
        try {
            ResultSet rs= DB.runQuery(sql);
            studentList=new ArrayList<Student>();
            while(rs.next()){
                Student student=new Student();
                student.setSid(rs.getInt("sid"));
                student.setSname(rs.getString("sname"));
                student.setSnumber(rs.getString("snumber"));
                student.setSage(rs.getInt("sage"));
                student.setSphone(rs.getString("sphone"));
                student.setSaddress(rs.getString("saddress"));
                studentList.add(student);
            }
            studentTableModel=new StudentTableModel(colName,studentList);//创建学生表格模型
            stuTable.setModel(studentTableModel);
            JScrollPane scrollPane=new JScrollPane(stuTable);//创建滚动面板
            contentPane.add(scrollPane,BorderLayout.CENTER);
            System.out.println(studentList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void initUI() {
        JPanel comPanel = new JPanel();
        JLabel nameLable=new JLabel("当前用户:"+user.getName());
        comPanel.add(nameLable);
        JButton logoutButton=new JButton("退出");
        comPanel.add(logoutButton);
        logoutButton.addActionListener(new  ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StudentFrame.this.dispose();//销毁当前窗口
                new LoginFrame().setVisible(true);//创建并显示登录框
            }
        });
        JButton addButton=new JButton("添加");
        comPanel.add(addButton);
        addButton.addActionListener(new InsertButtonListener());
        JButton delButton=new JButton("删除");
        comPanel.add(delButton);
        delButton.addActionListener(new DeletButtonListener());
        JButton editButton=new JButton("修改");
        comPanel.add(editButton);
        editButton.addActionListener(new EditButtonListener());
        this.add(comPanel, BorderLayout.NORTH);
    }

    private class InsertButtonListener implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e) {
            new AddstudentFrame(StudentFrame.this,null).setVisible(true);//新建一个添加学生信息的窗口并打开
        }
    }

    private class DeletButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow=stuTable.getSelectedRow(); //获取当前选中的行
            if(selectedRow==-1){ //如果没有选中
                JOptionPane.showMessageDialog(StudentFrame.this,"请先选择一条记录，再进行删除");
                return;
            }
            Student student=studentList.get(selectedRow);//获取选中的学生信息
            int result=JOptionPane.showConfirmDialog(StudentFrame.this,"是否确认删除学生"+student.getSname()+"'");
            if(result==JOptionPane.YES_OPTION){//如果确认
                String sql="delete from student where sid="+student.getSid();
                DB.runUpdate(sql);
                JOptionPane.showMessageDialog(StudentFrame.this,"删除成功");
                //studentList.remove(selectedRow);//从链表中删除信息
                updateTable();//更新表格
            }
        }
    }

    public void updateTable() {
        String sql="select * from student";
        try {
            ResultSet rs= DB.runQuery(sql);
            studentList=new ArrayList<Student>();
            while(rs.next()){
                Student student=new Student();
                student.setSid(rs.getInt("sid"));
                student.setSname(rs.getString("sname"));
                student.setSnumber(rs.getString("snumber"));
                student.setSage(rs.getInt("sage"));
                student.setSphone(rs.getString("sphone"));
                student.setSaddress(rs.getString("saddress"));
                studentList.add(student);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        studentTableModel.setStudentList(studentList);//重新将学生链表传递给学生表格模型
        studentTableModel.fireTableDataChanged();//表格数据变化 刷新表格
    }

    private class EditButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow=stuTable.getSelectedRow(); //获取当前选中的行
            if(selectedRow==-1){ //如果没有选中
                JOptionPane.showMessageDialog(StudentFrame.this,"请先选择一条记录，再进行删除");
                return;
            }
            Student student=studentList.get(selectedRow);//获取选中的学生信息
            new AddstudentFrame(StudentFrame.this,student).setVisible(true);
        }
    }
}
