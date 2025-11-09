package librarymanager.service;

import java.sql.*;
import java.util.*;
import librarymanager.model.Book;

public class BookDAO {

    // Lấy toàn bộ danh sách sách
    public static List<Book> findAll() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT id, title, author, quantity, genre, publisher FROM books ORDER BY id";
        try (Connection c = Database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Book(
                        String.valueOf(rs.getInt("id")), 
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("quantity"),
                        rs.getString("genre"),
                        rs.getString("publisher")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Book findById(int id) {
        String sql = "SELECT id, title, author, quantity, genre, publisher FROM books WHERE id = ? LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            String.valueOf(rs.getInt("id")),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("quantity"),
                            rs.getString("genre"),
                            rs.getString("publisher")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thêm sách mới
    public static boolean insert(Book b) {
        String sql = "INSERT INTO books(title, author, quantity, genre, publisher) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
//            ps.setString(1, b.getId());
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setInt(3, b.getQuantity());
            ps.setString(4, b.getGenre());
            ps.setString(5, b.getPublisher());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật sách
    public static boolean update(Book b) {
        String sql = "UPDATE books SET title=?, author=?, quantity=?, genre=?, publisher=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setInt(3, b.getQuantity());
            ps.setString(4, b.getGenre());
            ps.setString(5, b.getPublisher());
            ps.setInt(6, Integer.parseInt(b.getId()));  
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa sách
    public static boolean delete(String id) {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Tìm sách theo tên hoặc tác giả
    public static List<Book> search(String keyword) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT id, title, author, quantity, genre, publisher FROM books "
                + "WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY id";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Book(
                            String.valueOf(rs.getInt("id")),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("quantity"),
                            rs.getString("genre"),
                            rs.getString("publisher")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách publishers duy nhất từ bảng books
    public static List<String> findPublishers() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT publisher FROM books WHERE publisher IS NOT NULL AND TRIM(publisher) <> '' ORDER BY publisher";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách genres duy nhất từ bảng books
    public static List<String> findGenres() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM books WHERE genre IS NOT NULL AND TRIM(genre) <> '' ORDER BY genre";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
