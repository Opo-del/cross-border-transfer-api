package cn.edu.fzu.sm2023.zs.stuclient.model;

import cn.edu.fzu.sm2023.zs.stuclient.entity.Student;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class StudentTableModel extends AbstractTableModel {
    private List<Student> studentList;
    private List<String> colNames;
    public StudentTableModel(List<String> colName, List<Student> studentList) {
        this.colNames=colName;
        this.studentList=studentList;
    }

    @Override
    public int getRowCount() {
        return studentList.size(); //表格行数等于链表长度
    }

    @Override
    public int getColumnCount() {
        return colNames.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student student=studentList.get(rowIndex); //获取每行的学生信息
        if (columnIndex==0){ //第一列显示学生序号
            return student.getSid();
        }else if (columnIndex==1){
            return student.getSname();
        }else if (columnIndex==2){
            return student.getSnumber();
        }else if (columnIndex==3){
            return student.getSage();
        }else if (columnIndex==4){
            return student.getSphone();
        }else if (columnIndex==5){
            return student.getSaddress();
        }
        return null;
    }
    @Override
    public String getColumnName(int column) {
        return colNames.get(column);
    }

    public void setStudentList(ArrayList<Student> studentList) {
        this.studentList=studentList;//更新学生链表
    }
}
