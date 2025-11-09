package librarymanager.ui;

import javax.swing.UIManager;

public class LibraryApp {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        javax.swing.SwingUtilities.invokeLater(() -> {
            String role = LoginDialog.showLogin(null);
            if (role == null) return; // người dùng không tồn tại
            new MainFrame(role).setVisible(true);
        });
    }
}
