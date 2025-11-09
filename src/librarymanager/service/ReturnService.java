package librarymanager.service;

import java.sql.*;

public class ReturnService {

    // trả sách.
    public static boolean returnBooks(int borrowId, int returnQty) {
        String getBorrow = "SELECT student_id, book_id, qty, status FROM borrow_records WHERE id=? FOR UPDATE";
        String insReturn = "INSERT INTO return_records(borrow_id, qty, return_date) VALUES(?,?,CURRENT_DATE)";
        String closeBorrow = "UPDATE borrow_records SET status='CLOSED' WHERE id=?";

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);

            int studentId, bookId, qty;
            String status;
            try (PreparedStatement ps = c.prepareStatement(getBorrow)) {
                ps.setInt(1, borrowId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        c.rollback();
                        return false;
                    }
                    studentId = rs.getInt(1);
                    bookId = rs.getInt(2);
                    qty = rs.getInt(3);
                    status = rs.getString(4);
                    if ("CLOSED".equals(status)) {
                        c.rollback();
                        return false;
                    }
                }
            }

            // Tổng đã trả
            int returned = 0;
            try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(qty),0) FROM return_records WHERE borrow_id=?")) {
                ps.setInt(1, borrowId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        returned = rs.getInt(1);
                    }
                }
            }
            if (returned + returnQty > qty) {
                c.rollback();
                return false;
            }

            // Ghi bản ghi trả
            try (PreparedStatement ps = c.prepareStatement(insReturn)) {
                ps.setInt(1, borrowId);
                ps.setInt(2, returnQty);
                ps.executeUpdate();
            }

            // Cộng lại kho sách
            try (PreparedStatement ps = c.prepareStatement("UPDATE books SET quantity = quantity + ? WHERE id=?")) {
                ps.setInt(1, returnQty);
                ps.setInt(2, bookId);
                ps.executeUpdate();
            }
            //trả sách
            try (PreparedStatement ps = c.prepareStatement("UPDATE borrow_records SET returned = TRUE WHERE id=?")) {
                ps.setInt(1, borrowId);
                ps.executeUpdate();
            }

            // Cập nhật số sách đang mượn của sinh viên (giảm đi)
            try (PreparedStatement ps = c.prepareStatement("UPDATE students SET current_borrowed = GREATEST(current_borrowed - ?, 0) WHERE id=?")) {
                ps.setInt(1, returnQty);
                ps.setInt(2, studentId);
                ps.executeUpdate();
            }

            if (returned + returnQty == qty) {
                try (PreparedStatement ps = c.prepareStatement(closeBorrow)) {
                    ps.setInt(1, borrowId);
                    ps.executeUpdate();
                }
            }

            c.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
