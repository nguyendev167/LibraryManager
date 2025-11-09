package librarymanager.service;

import java.sql.*;
import java.time.*;
import java.util.*;
import librarymanager.model.BorrowRecord;

public class BorrowRecordDAO {

    public static List<BorrowRecord> findAll() {
        List<BorrowRecord> out = new ArrayList<>();
        String sql = "SELECT br.id, br.request_id, s.student_code, s.name, br.book_id, b.title, br.qty, br.status, br.borrow_date, br.due_date, br.returned, rq.requested_days "
                + "FROM borrow_records br "
                + "LEFT JOIN students s ON s.id = br.student_id "
                + "LEFT JOIN books b ON b.id = br.book_id "
                + "LEFT JOIN requests rq ON rq.id = br.request_id "
                + "ORDER BY br.borrow_date DESC";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BorrowRecord r = new BorrowRecord(
                        rs.getString(3), // student_code
                        rs.getString(4), // name
                        "", "", "",
                        String.valueOf(rs.getInt(5)), // book_id as string
                        rs.getString(6), // title
                        rs.getDate(9) == null ? LocalDate.now() : rs.getDate(9).toLocalDate(),
                        rs.getInt(7),
                        BorrowRecord.Status.valueOf(rs.getString(8) == null ? "PENDING" : rs.getString(8))
                );
                r.setId(rs.getInt(1));
                r.setRequestId(rs.getInt(2));

                try {
                    java.sql.Date d = rs.getDate(10);
                    if (d != null) {
                        r.setDueDate(d.toLocalDate());
                    }
                } catch (Exception ex) {
                }
                r.setReturned(rs.getBoolean(11));
                try {
                    Object rqDays = rs.getObject(12);
                    if (rqDays != null) {
                        r.setRequestedDays(((Integer) rqDays).intValue());
                    } else {

                        try {
                            java.sql.Date bd = rs.getDate(9);
                            java.sql.Date dd = rs.getDate(10);
                            if (bd != null && dd != null) {
                                long days = java.time.temporal.ChronoUnit.DAYS.between(bd.toLocalDate(), dd.toLocalDate());
                                r.setRequestedDays((int) days);
                            }
                        } catch (Exception ex) {
                        }
                    }
                } catch (Exception ex) {
                }
                out.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    public static int findOpenBorrowId(String studentCode, String bookId) {
        String sql = "SELECT br.id FROM borrow_records br "
                + "JOIN students s ON s.id=br.student_id "
                + "LEFT JOIN books b ON b.id = br.book_id "
                + "WHERE s.student_code = ? AND COALESCE(br.status,'APPROVED') != 'CLOSED' "
                + "AND (br.book_id = ? OR b.title = ?) LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentCode);
            int numericId = -1;
            try {
                numericId = Integer.parseInt(bookId);
            } catch (NumberFormatException ex) {
            
            }
            ps.setInt(2, numericId);
            ps.setString(3, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
