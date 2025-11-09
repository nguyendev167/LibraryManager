package librarymanager.ui;

import java.awt.*;
import javax.swing.*;
import librarymanager.model.*;
import librarymanager.service.BooksApi;

public class Dialogs {

    public static Book promptBook(java.awt.Component parent) {
        javax.swing.JTextField id = new javax.swing.JTextField();
        javax.swing.JTextField title = new javax.swing.JTextField();
        javax.swing.JTextField author = new javax.swing.JTextField();
        javax.swing.JTextField genre = new javax.swing.JTextField();
        javax.swing.JTextField publisher = new javax.swing.JTextField();
        javax.swing.JSpinner qty = new javax.swing.JSpinner(
                new javax.swing.SpinnerNumberModel(1, 0, 9999, 1)
        );

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        panel.add(new javax.swing.JLabel("ID Sách:"));
        panel.add(id);
        panel.add(new javax.swing.JLabel("Tiêu đề:"));
        panel.add(title);
        panel.add(new javax.swing.JLabel("Tác giả:"));
        panel.add(author);
        panel.add(new javax.swing.JLabel("Thể loại:"));
        panel.add(genre);
        panel.add(new javax.swing.JLabel("Nhà xuất bản:"));
        panel.add(publisher);
        panel.add(new javax.swing.JLabel("Số lượng:"));
        panel.add(qty);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Thêm / Sửa Sách",
                javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE
        );

        if (result == javax.swing.JOptionPane.OK_OPTION) {

            String finalId = id.getText().trim();
            if (finalId.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(parent, "ID Sách không được để trống.");
                return null;
            }

            String titleVal = title.getText().trim();
            String authorVal = author.getText().trim();
            String genreVal = genre.getText().trim();
            String publisherVal = publisher.getText().trim();
            int qtyVal = (Integer) qty.getValue();

            return new librarymanager.model.Book(finalId, titleVal, authorVal, qtyVal, genreVal, publisherVal);
        }
        return null;
    }

    public static Student promptStudent(Component parent) {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField faculty = new JTextField();
        JTextField course = new JTextField();
        JTextField className = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Mã sinh viên:"));
        panel.add(id);
        panel.add(new JLabel("Họ tên:"));
        panel.add(name);
        panel.add(new JLabel("Khoa/Trường:"));
        panel.add(faculty);
        panel.add(new JLabel("Khóa:"));
        panel.add(course);
        panel.add(new JLabel("Lớp/Ngành:"));
        panel.add(className);

        int result = JOptionPane.showConfirmDialog(parent, panel, "Thêm sinh viên",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return new Student(id.getText().trim(), name.getText().trim(),
                    faculty.getText().trim(), course.getText().trim(), className.getText().trim());
        }
        return null;
    }
}
