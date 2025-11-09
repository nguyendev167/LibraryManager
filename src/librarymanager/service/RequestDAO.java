package librarymanager.service;

import java.sql.*;
import java.util.*;

public class RequestDAO {

    public static boolean create(int studentId, int bookId, int qty) {
        return create(studentId, bookId, qty, -1);
    }

    public static boolean create(int studentId, int bookId, int qty, int requestedDays) {
        String sql = "INSERT INTO requests(student_id, book_id, qty, requested_days) VALUES(?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, bookId);
            ps.setInt(3, qty);
            if (requestedDays <= 0) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, requestedDays);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<Object[]> listPending() {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT r.id, s.student_code, s.name, s.faculty, s.course, s.class_name,
                   r.book_id, b.title, r.qty, r.requested_days, r.status, r.created_at
            FROM requests r
            JOIN students s ON s.id=r.student_id
            JOIN books b ON b.id=r.book_id
            WHERE r.status='PENDING'
            ORDER BY r.created_at DESC
        """;
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt(1), // request id
                    rs.getString(2), // student_code
                    rs.getString(3), // student name
                    rs.getString(4), // faculty
                    rs.getString(5), // course
                    rs.getString(6), // class_name
                    rs.getInt(7), // book_id
                    rs.getString(8), // title
                    rs.getInt(9), // qty
                    rs.getObject(10) == null ? null : rs.getInt(10), // requested_days (nullable)
                    rs.getString(11), // status
                    rs.getTimestamp(12) // created_at
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
