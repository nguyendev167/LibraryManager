package librarymanager.ui;

import librarymanager.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginDialog extends JDialog {

    private String role;

    private LoginDialog(Frame owner) {
        super(owner, "Login", true);
        initUI(owner);
    }

    public static String showLogin(Frame owner) {
        LoginDialog dlg = new LoginDialog(owner);
        dlg.setVisible(true);
        return dlg.role;
    }

    private void initUI(Frame owner) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Username:"), c);
        JTextField txtUser = new JTextField(20);
        c.gridx = 1;
        form.add(txtUser, c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Password:"), c);
        JPasswordField txtPass = new JPasswordField(20);
        c.gridx = 1;
        form.add(txtPass, c);

        JLabel lblMsg = new JLabel(" ");
        lblMsg.setForeground(Color.RED);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        form.add(lblMsg, c);

        p.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDeleteAll = new JButton("Delete All Data");
        JButton btnAdmin = new JButton("Admin");
        JButton btnManager = new JButton("Manager");
        JButton btnRegister = new JButton("Register");
        JButton btnLogin = new JButton("Login");
        JButton btnCancel = new JButton("Cancel");

        buttons.add(btnDeleteAll);
        buttons.add(btnAdmin);
        buttons.add(btnManager);
        buttons.add(btnRegister);
        buttons.add(btnLogin);
        buttons.add(btnCancel);
        p.add(buttons, BorderLayout.SOUTH);

        btnDeleteAll.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Xóa tất cả dữ liệu user?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                boolean res = AuthService.clearAllUsers();
                lblMsg.setText(res ? "Đã xóa tất cả dữ liệu." : "Xóa thất bại.");
            }
        });

        btnAdmin.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            if (u.isEmpty() || pass.isEmpty()) {
                lblMsg.setText("Username và password bắt buộc.");
                return;
            }
            boolean okSave = AuthService.saveUser(u, pass, "admin");
            if (okSave) {
                this.role = "admin";
                dispose();
            } else {
                lblMsg.setText("Lưu admin thất bại.");
            }
        });

        btnManager.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            if (u.isEmpty() || pass.isEmpty()) {
                lblMsg.setText("Username và password bắt buộc.");
                return;
            }
            boolean okSave = AuthService.saveUser(u, pass, "employee");
            if (okSave) {
                this.role = "employee";
                dispose();
            } else {
                lblMsg.setText("Lưu manager thất bại.");
            }
        });

        btnRegister.addActionListener(e -> {
            // form đăng kí
            boolean registered = RegistrationDialog.showRegister(owner);
            if (registered) {
                lblMsg.setText("Đăng ký hoàn tất. Vui lòng đăng nhập.");
                txtUser.setText("");
                txtPass.setText("");
                txtUser.requestFocusInWindow();
            } else {
                lblMsg.setText(" ");
            }
        });

        btnLogin.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            if (u.isEmpty() || pass.isEmpty()) {
                lblMsg.setText("Nhập username và password để đăng nhập.");
                return;
            }
            String found = AuthService.findRole(u, pass);
            if (found != null) {
                this.role = found;
                dispose();
            } else {
                lblMsg.setText("Sai username hoặc password.");
            }
        });

        btnCancel.addActionListener(e -> {
            this.role = null;
            dispose();
        });

        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    btnLogin.doClick();
                }
            }
        };
        txtUser.addKeyListener(enter);
        txtPass.addKeyListener(enter);

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
