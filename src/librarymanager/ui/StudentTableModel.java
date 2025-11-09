package librarymanager.ui;

import librarymanager.model.*;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class StudentTableModel extends AbstractTableModel {

    private final String[] columns = {"Mã SV", "Họ tên", "Khoa/Trường", "Khóa", "Lớp/Ngành", "Số sách đang mượn"};
    private final List<Student> data;

    public StudentTableModel(List<Student> students) {
        this.data = students;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int c) {
        return columns[c];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Student s = data.get(row);
        switch (col) {
            case 0:
                return s.getStudentId();
            case 1:
                return s.getName();
            case 2:
                return s.getFaculty();
            case 3:
                return s.getCourse();
            case 4:
                return s.getClassName();
            case 5:
                return s.getBorrowedCount();
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }

    public Student getAt(int row) {
        return data.get(row);
    }

    public void fireAll() {
        fireTableDataChanged();
    }
}
