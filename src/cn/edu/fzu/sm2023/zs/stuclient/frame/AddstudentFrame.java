package cn.edu.fzu.sm2023.zs.stuclient.frame;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;
import cn.edu.fzu.sm2023.zs.stuclient.entity.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class AddstudentFrame extends JFrame {
    private JTextField nameText;
    private JTextField numberText;
    private JTextField ageText;
    private JTextField phoneText;
    private JTextField addressText;
    private StudentFrame studentFrame;
    private Student student;

    public AddstudentFrame(StudentFrame studentFrame, Student student) {
        this.studentFrame=studentFrame;
        this.student=student;
        if (student != null) {
            this.setTitle("修改学生信息");
        }else {
            this.setTitle("添加学生信息");
        }
        this.setSize(360,400);
        this.setLocationRelativeTo(null);
        initUI(); //调用初始化UI函数
    }

    private void initUI() {
        this.setLayout(new GridLayout(6,1)); //采用网格布局
        JPanel namePanel = new JPanel(); //用户名面板
        JLabel nameLabel=new JLabel("姓名:");
        namePanel.add(nameLabel);//标签添加到面板
        nameText=new JTextField(18);//输入用户名的文本框
        nameText.setText("zhangsan");
        namePanel.add(nameText);//文本框添加到面板
        this.add(namePanel);//用户名面板添加到窗口

        JPanel numberPanel = new JPanel(); //用户名面板
        JLabel numberLabel=new JLabel("学号:");
        numberPanel.add(numberLabel);//标签添加到面板
        numberText = new JTextField(18);//输入用户名的文本框
        numberText.setText("112300001");
        numberPanel.add(numberText);//文本框添加到面板
        this.add(numberPanel);//用户名面板添加到窗口

        JPanel agePanel = new JPanel(); //用户名面板
        JLabel ageLabel=new JLabel("年龄:");
        agePanel.add(ageLabel);//标签添加到面板
        ageText = new JTextField(18);//输入用户名的文本框
        ageText.setText("20");
        agePanel.add(ageText);//文本框添加到面板
        this.add(agePanel);//用户名面板添加到窗口

        JPanel phonePanel = new JPanel(); //用户名面板
        JLabel phoneLabel=new JLabel("电话:");
        phonePanel.add(phoneLabel);//标签添加到面板
        phoneText = new JTextField(18);//输入用户名的文本框
        phoneText.setText("135");
        phonePanel.add(phoneText);//文本框添加到面板
        this.add(phonePanel);//用户名面板添加到窗口

        JPanel addressPanel = new JPanel(); //用户名面板
        JLabel addressLabel=new JLabel("住址:");
        addressPanel.add(addressLabel);//标签添加到面板
        addressText = new JTextField(18);//输入用户名的文本框
        addressText.setText("福州大学");
        addressPanel.add(addressText);//文本框添加到面板
        this.add(addressPanel);//用户名面板添加到窗口

        if (student != null) {//如果是修改学生信息
            nameText.setText(student.getSname());
            numberText.setText(student.getSnumber());
            ageText.setText(String.valueOf(student.getSage()));
            phoneText.setText(student.getSphone());
            addressText.setText(student.getSaddress());
        }

        JPanel loginPanel = new JPanel();
        JButton closeButton=new JButton("关闭");
        loginPanel.add(closeButton);
        closeButton.addActionListener(e -> {
            this.dispose();
        });
        JButton submitButton=new JButton("提交");
        loginPanel.add(submitButton);
        submitButton.addActionListener(new SubmitHandle() {});
        this.add(loginPanel);
    }


    private class SubmitHandle implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name=nameText.getText();
            String number=numberText.getText();
            String age=ageText.getText();
            String phone=phoneText.getText();
            String address=addressText.getText();
            if (name==null||name.length()==0){
                JOptionPane.showMessageDialog(AddstudentFrame.this,"请输入姓名");
            }else if (number==null||number.length()==0){
                JOptionPane.showMessageDialog(AddstudentFrame.this,"请输入学号");
            }
//            Student student=new Student();
//            student.setSname(name);
//            student.setSnumber(number);
//            try {
//                student.setSage(Integer.parseInt(age));
//            }catch (Exception ex){
//                JOptionPane.showMessageDialog(AddstudentFrame.this,"请输入正确年龄");
//            }
//            student.setSphone(phone);
//            student.setSaddress(address);
            String sql="insert into student(sname,snumber,sage,sphone,saddress) values(?,?,?,?,?)";
            if (student != null) {
                sql="update student set sname=?,snumber=?,sage=?,sphone=?,saddress=? where sid="+student.getSid();
            }
            try {
                PreparedStatement pstmt = DB.getConn().prepareStatement(sql);
                pstmt.setString(1,name);
                pstmt.setString(2,number);
                pstmt.setInt(3,Integer.parseInt(age));
                pstmt.setString(4,phone);
                pstmt.setString(5,address);
                int row=pstmt.executeUpdate();
                if (row>0){
                    studentFrame.updateTable(); //添加成功后 刷新表格
                    JOptionPane.showMessageDialog(AddstudentFrame.this,"添加成功");
                }
            }catch (Exception ex){
                JOptionPane.showMessageDialog(AddstudentFrame.this,ex.getMessage());
            }
        }
    }
}
