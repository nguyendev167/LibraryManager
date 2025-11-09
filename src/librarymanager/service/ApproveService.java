package librarymanager.service;

import java.sql.*;

public class ApproveService {
    
    //chấp nhận yêu cầu
    public static boolean approve(int requestId, int approverUserId, java.sql.Date dueDate) {
        String getReq = "SELECT student_id, book_id, qty FROM requests WHERE id=? AND status='PENDING' FOR UPDATE";
        String updReq = "UPDATE requests SET status='APPROVED', approved_by=? WHERE id=?";
        String insBorrow = "INSERT INTO borrow_records(request_id, student_id, book_id, qty, borrow_date, due_date) VALUES(?,?,?,?,CURRENT_DATE,?)";

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);

            int studentId, bookId, qty;
            try (PreparedStatement ps = c.prepareStatement(getReq)) {
                ps.setInt(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return false; }
                    studentId = rs.getInt(1);
                    bookId = rs.getInt(2);
                    qty = rs.getInt(3);
                }
            }

            // Trừ kho sách
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE books SET quantity = quantity - ? WHERE id=? AND quantity >= ?")) {
                ps.setInt(1, qty);
                ps.setInt(2, bookId);
                ps.setInt(3, qty);
                if (ps.executeUpdate() == 0) { c.rollback(); return false; }
            }

            // Cập nhật trạng thái request
            try (PreparedStatement ps = c.prepareStatement(updReq)) {
                ps.setInt(1, approverUserId);
                ps.setInt(2, requestId);
                ps.executeUpdate();
            }

            // Thêm bản ghi borrow
            try (PreparedStatement ps = c.prepareStatement(insBorrow)) {
                ps.setInt(1, requestId);
                ps.setInt(2, studentId);
                ps.setInt(3, bookId);
                ps.setInt(4, qty);
                ps.setDate(5, dueDate);
                ps.executeUpdate();
            }
            
            // Cập nhật số sách đang mượn của sinh viên
            try (PreparedStatement ps = c.prepareStatement("UPDATE students SET current_borrowed = current_borrowed + ? WHERE id=?")) {
                ps.setInt(1, qty);
                ps.setInt(2, studentId);
                ps.executeUpdate();
            }

            c.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    //Từ chối yêu cầu
    public static boolean reject(int requestId, int approverUserId) {
        String sql = "UPDATE requests SET status='REJECTED', approved_by=? WHERE id=? AND status='PENDING'";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, approverUserId);
            ps.setInt(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
