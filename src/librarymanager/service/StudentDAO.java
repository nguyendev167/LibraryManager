package librarymanager.service;

import java.sql.*;
import java.util.*;
import librarymanager.model.Student;

public class StudentDAO {

    // trả về database id nếu sai thì trả về -1
    public static int getIdByCode(String code) {
        String sql = "SELECT id FROM students WHERE student_code = ? LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public static Student findByCode(String code) {
    String sql = "SELECT student_code, name, faculty, course, class_name, current_borrowed, id FROM students WHERE student_code = ? LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5));
                    int current = 0;
                    try { current = rs.getInt(6); } catch (Exception ex) {}
                    if (current > 0) {
                        s.getBorrowedMap().put("__total__", current);
                    }
                    return s;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static int save(Student s) {
        // nếu tòn tại thì cập nhật và trả về id
        int id = getIdByCode(s.getStudentId());
        if (id != -1) {
            update(s);
            return id;
        }
        String sql = "INSERT INTO students(student_code, name, faculty, course, class_name, current_borrowed) VALUES(?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStudentId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getFaculty());
            ps.setString(4, s.getCourse());
            ps.setString(5, s.getClassName());
            ps.setInt(6, s.getBorrowedCount());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public static boolean update(Student s) {
        String sql = "UPDATE students SET name=?, faculty=?, course=?, class_name=?, current_borrowed=? WHERE student_code=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getFaculty());
            ps.setString(3, s.getCourse());
            ps.setString(4, s.getClassName());
            ps.setInt(5, s.getBorrowedCount());
            ps.setString(6, s.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public static boolean deleteByCode(String code) {
        String sql = "DELETE FROM students WHERE student_code = ?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public static java.util.List<Student> findAll() {
        java.util.List<Student> out = new java.util.ArrayList<>();
        String sql = "SELECT id, student_code, name, faculty, course, class_name, current_borrowed FROM students ORDER BY student_code";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            // tạo các đối tượng student
            java.util.Map<Integer, Student> map = new java.util.HashMap<>();
            while (rs.next()) {
                int id = rs.getInt(1);
                Student s = new Student(rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6));
                int current = 0;
                try { current = rs.getInt(7); } catch (Exception ex) {}
                if (current > 0) s.getBorrowedMap().put("__total__", current);
                map.put(id, s);
            }
            out.addAll(map.values());
        } catch (SQLException e) { e.printStackTrace(); }
        return out;
    }
}
