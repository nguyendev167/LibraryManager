package librarymanager.ui;

import librarymanager.model.Student;
import librarymanager.service.AuthService;
import librarymanager.service.Library;

import javax.swing.*;
import java.awt.*;

public class RegistrationDialog extends JDialog {

    private RegistrationDialog(Frame owner) {
        super(owner, "Register account", true);
        initUI(owner);
    }

    public static boolean showRegister(Frame owner) {
        RegistrationDialog dlg = new RegistrationDialog(owner);
        dlg.setVisible(true);
        return dlg.isRegistered;
    }

    private boolean isRegistered = false;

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

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("Mã SV:"), c);
        JTextField txtId = new JTextField(20);
        c.gridx = 1;
        form.add(txtId, c);

        c.gridx = 0;
        c.gridy = 3;
        form.add(new JLabel("Họ Tên:"), c);
        JTextField txtName = new JTextField(30);
        c.gridx = 1;
        form.add(txtName, c);

        
        final String[][] majors = {
            {"Điện - Điện tử", "Điện tử", "Tự động hoá", "Cơ điện tử", "Kỹ thuật điện", "Viễn thông"},
            {"Công nghệ thông tin", "CNTT", "Khoa học máy tính", "An toàn thông tin", "Kỹ thuật phần mềm", "Trí tuệ nhân tạo"},
            {"Kinh tế", "Kế toán", "Kiểm toán", "Quản trị kinh doanh", "Marketing", "Thương mại điện tử"},
            {"Ngoại ngữ - Du lịch", "Du lịch", "Quản trị khách sạn", "Hướng dẫn viên", "Ngôn ngữ Anh", "Ngôn ngữ Nhật", "Ngôn ngữ Trung"},
            {"Ngôn ngữ học", "Ngôn ngữ Anh", "Ngôn ngữ Nhật", "Ngôn ngữ Hàn", "Ngôn ngữ Trung", "Ngôn ngữ Pháp", "Ngôn ngữ Đức", "Ngôn ngữ Tây Ban Nha"}
        };

        c.gridx = 0;
        c.gridy = 4;
        form.add(new JLabel("Trường/Khoa:"), c);
        JComboBox<String> cbFaculty = new JComboBox<>();
        for (String[] f : majors) {
            cbFaculty.addItem(f[0]);
        }
        c.gridx = 1;
        form.add(cbFaculty, c);

        c.gridx = 0;
        c.gridy = 5;
        form.add(new JLabel("Lớp :"), c);
        JComboBox<String> cbClass = new JComboBox<>();
        c.gridx = 1;
        form.add(cbClass, c);

        cbFaculty.addActionListener(e -> {
            cbClass.removeAllItems();
            String sel = (String) cbFaculty.getSelectedItem();
            for (String[] arr : majors) {
                if (arr[0].equals(sel)) {
                    for (int i = 1; i < arr.length; i++) {
                        cbClass.addItem(arr[i]);
                    }
                    break;
                }
            }
        });
        if (cbFaculty.getItemCount() > 0) {
            cbFaculty.setSelectedIndex(0);
        }

        c.gridx = 0;
        c.gridy = 6;
        form.add(new JLabel("Khoá:"), c);
        String[] courses = {"k16", "k17", "k18", "k19", "k20"};
        JComboBox<String> cbCourse = new JComboBox<>(courses);
        c.gridx = 1;
        form.add(cbCourse, c);

        p.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Register");
        JButton btnCancel = new JButton("Cancel");
        buttons.add(btnOk);
        buttons.add(btnCancel);
        p.add(buttons, BorderLayout.SOUTH);

        btnOk.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String faculty = (String) cbFaculty.getSelectedItem();
            String className = (String) cbClass.getSelectedItem();
            String course = (String) cbCourse.getSelectedItem();
            int days = 14; // default borrow days

            if (u.isEmpty() || pass.isEmpty() || id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Các trường Username, Password, Student ID và Full name là bắt buộc.");
                return;
            }

            boolean ok = AuthService.saveUser(u, pass, "reader");
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Lưu user thất bại (có thể username đã tồn tại).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            
            Student s = new Student(id, name, faculty == null ? "" : faculty, course == null ? "" : course, className == null ? "" : className, days);
            Library lib = new Library();
            lib.addStudent(s);

            JOptionPane.showMessageDialog(this, "Đăng ký thành công. Vui lòng đăng nhập.");
            this.isRegistered = true;
            dispose();
        });

        btnCancel.addActionListener(e -> {
            this.isRegistered = false;
            dispose();
        });

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
