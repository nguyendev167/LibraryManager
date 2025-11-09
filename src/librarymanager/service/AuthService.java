package librarymanager.service;

import java.util.List;
import javax.swing.JOptionPane;
import librarymanager.model.User;

public class AuthService {

    public static String authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        return UserDAO.authenticate(username, password);
    }

    public static List<User> listUsers() {
        return UserDAO.findAll();
    }

    public static boolean deleteUser(String username) {
        return UserDAO.delete(username);
    }

    public static boolean updateUser(User user) {
        return UserDAO.update(user);
    }

    public static boolean saveUser(String username, String password, String role) {
        if (username == null || password == null || role == null) {
            return false;
        }
        // check user từ database
        if (UserDAO.exists(username)) {
            JOptionPane.showMessageDialog(null, "Tài khoản '" + username + "' đã tồn tại!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return UserDAO.save(new User(username.trim(), password.trim(), role.trim()));
    }

    public static boolean clearAllUsers() {
        // xoá all user
        try (java.sql.Connection c = Database.getConnection(); java.sql.Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM users");
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static String findRole(String username, String password) {
        return authenticate(username, password);
    }
}
