package librarymanager.ui;

import librarymanager.model.*;
import librarymanager.model.User;
import librarymanager.service.AuthService;
import librarymanager.service.Library;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

public class MainFrame extends JFrame {

    private final Library library = new Library();

    private final DocumentTableModel docModel = new DocumentTableModel(library.getDocuments());
    private final StudentTableModel studentModel = new StudentTableModel(library.getStudents());
    private final BorrowRecordTableModel recordModel = new BorrowRecordTableModel(library.getBorrowRecords());

    private final String role;
    private final boolean isAdmin;
    private final boolean isStaff;
    private final boolean isReader;

    private JTable tblDocs, tblStudents, tblRecords;
    private ReturnRecordTableModel returnModel;
    private JTable tblReturnRecords;
    private JButton btnLogout;

    public MainFrame() {
        this("reader");
    }

    public MainFrame(String role) {
        super("Ứng Dụng Quản Lý Thư Viện Sách - HaUI");
        this.role = role == null ? "reader" : role.toLowerCase();
        this.isAdmin = "admin".equalsIgnoreCase(this.role);
        this.isStaff = "employee".equalsIgnoreCase(this.role) || "staff".equalsIgnoreCase(this.role);
        this.isReader = !isAdmin && !isStaff;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 720);
        setLocationRelativeTo(null);

        initDummyData();
        initUI();
    }

    private void initDummyData() {
//        library.addDocument(new Book("1", "Code", "abc", 5, "Programming", "VN"));
//        library.addDocument(new Book("2", "Java", "xyz", 3, "Programming", "VN"));
//        library.addStudent(new Student("SV001", "Nguyen Van A"));
//        library.addStudent(new Student("SV002", "Tran Thi B"));
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Books", createDocumentsPanel());
//        if (isAdmin) {
//            tabs.add("Admin", createAdminPanel(role));
//        }
        if (isAdmin || isStaff) {
            tabs.add("Admin", createAdminPanel(role));
        }
        tabs.add("Sinh Viên", createStudentsPanel());
        tabs.add("Mượn Sách / Trả Sách", createBorrowPanel());
        // staff (employee/manager) should see Requests tab; admins have it inside Admin panel
//        if (isStaff && !isAdmin) {
//            tabs.add("Requests", createRequestsPanel());
//        }
        tabs.add("Danh Sách Mượn Sách", createRecordsPanel());
        tabs.add("Danh Sách Trả Sách", createReturnRecordsPanel());
        tabs.add("Đổi Mật Khẩu", createChangePasswordPanel());
//        tabs.add("Logout", createLogoutPanel());
        tabs.add("Đăng Xuất", new JPanel());
        tabs.addChangeListener(e -> {
            int i = tabs.getSelectedIndex();
            if (i >= 0 && "Đăng Xuất".equals(tabs.getTitleAt(i))) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Bạn có chắc chắn muốn đăng xuất?",
                        "Xác nhận đăng xuất",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    this.dispose();
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        this.setVisible(false);
                        String newRole = LoginDialog.showLogin(this);
                        if (newRole == null) {
                            dispose();
                            System.exit(0);
                            return;
                        }
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            MainFrame f = new MainFrame(newRole);
                            f.setVisible(true);
                        });
                        dispose();
                    });
                } else {
                    // Nếu chọn No thì quay lại tab trước
                    tabs.setSelectedIndex(0);
                }
            }
        });
        setContentPane(tabs);

    }

//    private JPanel createLogoutPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        JButton btnLogout = new JButton("Đăng xuất");
//        btnLogout.addActionListener(e -> {
//            // Hiện hộp thoại xác nhận
//            int choice = JOptionPane.showConfirmDialog(
//                    this,
//                    "Bạn có chắc chắn muốn đăng xuất?",
//                    "Xác nhận đăng xuất",
//                    JOptionPane.YES_NO_OPTION,
//                    JOptionPane.QUESTION_MESSAGE
//            );
//
//            if (choice == JOptionPane.YES_OPTION) {
//                // Đóng form hiện tại
//                this.dispose();
//
//                // Mở lại form đăng nhập (đổi tên theo form login thật của bạn)
//                javax.swing.SwingUtilities.invokeLater(() -> {
//                    this.setVisible(false);
//                    String newRole = LoginDialog.showLogin(this);
//                    if (newRole == null) {
//                        dispose();
//                        System.exit(0);
//                        return;
//                    }
//                    javax.swing.SwingUtilities.invokeLater(() -> {
//                        MainFrame f = new MainFrame(newRole);
//                        f.setVisible(true);
//                    });
//                    dispose();
//                });
//            }
//            // Nếu chọn "Không" thì không làm gì cả
//        });
//
//        // Thêm nút vào giữa panel
//        panel.add(btnLogout, BorderLayout.CENTER);
//        return panel;
//    }
    private JPanel createChangePasswordPanel() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // fonts and sizes
        Font lblFont = new Font("SansSerif", Font.BOLD, 14);
        Font inputFont = new Font("SansSerif", Font.PLAIN, 14);

        JPanel formWrap = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(lblFont);
        lblUser.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.2;
        formWrap.add(lblUser, c);

        JTextField txtUser = new JTextField();
        txtUser.setFont(inputFont);
        txtUser.setColumns(20);
        txtUser.setPreferredSize(new Dimension(340, 34));
        c.gridx = 1;
        c.gridy = 0;
        c.weightx = 0.8;
        formWrap.add(txtUser, c);

        JLabel lblOld = new JLabel("Mật Khẩu Hiện Tại:");
        lblOld.setFont(lblFont);
        lblOld.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0.2;
        formWrap.add(lblOld, c);

        JPasswordField txtOld = new JPasswordField();
        txtOld.setFont(inputFont);
        txtOld.setPreferredSize(new Dimension(340, 34));
        c.gridx = 1;
        c.gridy = 1;
        c.weightx = 0.8;
        formWrap.add(txtOld, c);

        JLabel lblNew = new JLabel("Mật Khẩu Mới:");
        lblNew.setFont(lblFont);
        lblNew.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0.2;
        formWrap.add(lblNew, c);

        JPasswordField txtNew = new JPasswordField();
        txtNew.setFont(inputFont);
        txtNew.setPreferredSize(new Dimension(340, 34));
        c.gridx = 1;
        c.gridy = 2;
        c.weightx = 0.8;
        formWrap.add(txtNew, c);

        JLabel lblNew2 = new JLabel("Xác Nhận Mật Khẩu:");
        lblNew2.setFont(lblFont);
        lblNew2.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridx = 0;
        c.gridy = 3;
        c.weightx = 0.2;
        formWrap.add(lblNew2, c);

        JPasswordField txtNew2 = new JPasswordField();
        txtNew2.setFont(inputFont);
        txtNew2.setPreferredSize(new Dimension(340, 34));
        c.gridx = 1;
        c.gridy = 3;
        c.weightx = 0.8;
        formWrap.add(txtNew2, c);

        p.add(formWrap, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnChange = new JButton("Đổi Mật Khẩu");
        btnChange.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnChange.setPreferredSize(new Dimension(200, 36));
        actions.add(btnChange);
        p.add(actions, BorderLayout.SOUTH);

        
        SwingUtilities.invokeLater(() -> {
            try {
                getRootPane().setDefaultButton(btnChange);
            } catch (Exception ignored) {
            }
            txtOld.requestFocusInWindow();
        });

        btnChange.addActionListener(e -> {
            String user = txtUser.getText().trim();
            char[] oldp = txtOld.getPassword();
            char[] newp = txtNew.getPassword();
            char[] newp2 = txtNew2.getPassword();

            if (user.isEmpty() || oldp.length == 0 || newp.length == 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin.");
                if (oldp.length == 0) {
                    txtOld.requestFocusInWindow();
                } else {
                    txtNew.requestFocusInWindow();
                }
                
                Arrays.fill(oldp, '\0');
                Arrays.fill(newp, '\0');
                Arrays.fill(newp2, '\0');
                return;
            }

            if (!java.util.Arrays.equals(newp, newp2)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới không khớp.");
                txtNew.setText("");
                txtNew2.setText("");
                txtNew.requestFocusInWindow();
                Arrays.fill(oldp, '\0');
                Arrays.fill(newp, '\0');
                Arrays.fill(newp2, '\0');
                return;
            }

            if (newp.length < 6) {
                JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự.");
                txtNew.requestFocusInWindow();
                Arrays.fill(oldp, '\0');
                Arrays.fill(newp, '\0');
                Arrays.fill(newp2, '\0');
                return;
            }

            String oldpStr = new String(oldp);
            String roleFound = AuthService.authenticate(user, oldpStr);
            
            Arrays.fill(oldp, '\0');
            if (roleFound == null) {
                JOptionPane.showMessageDialog(this, "Username hoặc mật khẩu cũ không đúng.");
                txtOld.setText("");
                txtOld.requestFocusInWindow();
                Arrays.fill(newp, '\0');
                Arrays.fill(newp2, '\0');
                return;
            }

            // thực hiện cập nhật
            String newpStr = new String(newp);
            librarymanager.model.User u = new librarymanager.model.User(user, newpStr, roleFound);
            boolean ok = AuthService.updateUser(u);
            JOptionPane.showMessageDialog(this, ok ? "Đổi mật khẩu thành công." : "Đổi mật khẩu thất bại.");
            if (ok) {
                txtOld.setText("");
                txtNew.setText("");
                txtNew2.setText("");
            }
            
            Arrays.fill(newp, '\0');
            Arrays.fill(newp2, '\0');
        });

        return p;
    }

    private JPanel createReturnRecordsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        returnModel = new ReturnRecordTableModel(library.getBorrowRecords());
        tblReturnRecords = new JTable(returnModel);
        tblReturnRecords.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblReturnRecords), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> returnModel.refresh());
        actions.add(btnRefresh);
//        JButton btnLogout = new JButton("Logout");
//        btnLogout.addActionListener(e -> {
//            this.setVisible(false);
//            String newRole = LoginDialog.showLogin(this);
//            if (newRole == null) {
//                dispose();
//                System.exit(0);
//                return;
//            }
//            javax.swing.SwingUtilities.invokeLater(() -> {
//                MainFrame f = new MainFrame(newRole);
//                f.setVisible(true);
//            });
//            dispose();
//        });
//        actions.add(btnLogout);
        p.add(actions, BorderLayout.NORTH);
        return p;
    }

    private JPanel createAdminPanel(String role) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JTabbedPane adminTabs = new JTabbedPane();

        // ========== USERS MANAGEMENT ==========
        JPanel usersPanel = new JPanel(new BorderLayout(6, 6));
        java.util.List<User> users = AuthService.listUsers();

        javax.swing.table.AbstractTableModel userModel = new javax.swing.table.AbstractTableModel() {
            private final String[] cols = {"Username", "Password", "Role"};

            @Override
            public int getRowCount() {
                return users.size();
            }

            @Override
            public int getColumnCount() {
                return cols.length;
            }

            @Override
            public String getColumnName(int c) {
                return cols[c];
            }

            @Override
            public Object getValueAt(int r, int c) {
                User u = users.get(r);
                switch (c) {
                    case 0:
                        return u.getUsername();
                    case 1:
                        return u.getPassword();
                    case 2:
                        return u.getRole();
                }
                return null;
            }
        };

        JTable tblUsers = new JTable(userModel);
        usersPanel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);

        JPanel userActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnUserRefresh = new JButton("Refresh");
        JButton btnUserAdd = new JButton("Thêm");
        JButton btnUserEdit = new JButton("Sửa");
        JButton btnUserDelete = new JButton("Xoá");
        userActions.add(btnUserAdd);
        userActions.add(btnUserEdit);
        userActions.add(btnUserDelete);
        userActions.add(btnUserRefresh);
        usersPanel.add(userActions, BorderLayout.NORTH);

        btnUserRefresh.addActionListener(e -> {
            users.clear();
            users.addAll(AuthService.listUsers());
            userModel.fireTableDataChanged();
        });

        btnUserAdd.addActionListener(e -> {
            JTextField txtUser = new JTextField();
            JPasswordField txtPass = new JPasswordField();
            String[] roles = {"admin", "employee", "reader"};
            JComboBox<String> cbRole = new JComboBox<>(roles);
            JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
            f.add(new JLabel("Username:"));
            f.add(txtUser);
            f.add(new JLabel("Password:"));
            f.add(txtPass);
            f.add(new JLabel("Role:"));
            f.add(cbRole);
            int res = JOptionPane.showConfirmDialog(this, f, "Add user", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                String u = txtUser.getText().trim();
                String passVal = new String(txtPass.getPassword());
                String r = (String) cbRole.getSelectedItem();
                if (u.isEmpty() || passVal.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Username & password Yêu cầu");
                    return;
                }
                AuthService.saveUser(u, passVal, r);
                users.clear();
                users.addAll(AuthService.listUsers());
                userModel.fireTableDataChanged();
            }
        });

        btnUserEdit.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui Lòng Chọn Người Dùng Trước!");
                return;
            }
            User sel = users.get(row);
            JTextField txtUser = new JTextField(sel.getUsername());
            txtUser.setEnabled(false);
            JPasswordField txtPass = new JPasswordField(sel.getPassword());
            String[] roles = {"admin", "employee", "reader"};
            JComboBox<String> cbRole = new JComboBox<>(roles);
            cbRole.setSelectedItem(sel.getRole());
            JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
            f.add(new JLabel("Username:"));
            f.add(txtUser);
            f.add(new JLabel("Password:"));
            f.add(txtPass);
            f.add(new JLabel("Role:"));
            f.add(cbRole);
            int res = JOptionPane.showConfirmDialog(this, f, "Edit user", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                sel.setPassword(new String(txtPass.getPassword()));
                sel.setRole((String) cbRole.getSelectedItem());
                AuthService.updateUser(sel);
                users.clear();
                users.addAll(AuthService.listUsers());
                userModel.fireTableDataChanged();
            }
        });

        btnUserDelete.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui Lòng Chọn Người Dùng Trước");
                return;
            }
            User sel = users.get(row);
            int ok = JOptionPane.showConfirmDialog(this,
                    "Delete user " + sel.getUsername() + "?",
                    "Xác Nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                AuthService.deleteUser(sel.getUsername());
                users.clear();
                users.addAll(AuthService.listUsers());
                userModel.fireTableDataChanged();
            }
        });

        // Chỉ admin mới thấy tab Users
        if ("admin".equalsIgnoreCase(role)) {
            adminTabs.add("Users", usersPanel);
        }

        // ========== PUBLISHERS MANAGEMENT ==========
        JPanel pubPanel = new JPanel(new BorderLayout(6, 6));
        DefaultListModel<String> pubModel = new DefaultListModel<>();
        for (String s : library.getPublishers()) {
            pubModel.addElement(s);
        }
        JList<String> lstPub = new JList<>(pubModel);
        pubPanel.add(new JScrollPane(lstPub), BorderLayout.CENTER);

        JPanel pubActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPubAdd = new JButton("Thêm");
        JButton btnPubDelete = new JButton("Sửa");
        JButton btnPubRefresh = new JButton("Xoá");
        pubActions.add(btnPubAdd);
        pubActions.add(btnPubDelete);
        pubActions.add(btnPubRefresh);
        pubPanel.add(pubActions, BorderLayout.NORTH);

        btnPubAdd.addActionListener(e -> {
            String v = JOptionPane.showInputDialog(this, "Tên Nhà Xuất Bản:");
            if (v == null || v.trim().isEmpty()) {
                return;
            }
            if (library.addPublisher(v.trim())) {
                pubModel.addElement(v.trim());
            } else {
                JOptionPane.showMessageDialog(this, "Không Thể Thêm.");
            }
        });
        btnPubDelete.addActionListener(e -> {
            String sel = lstPub.getSelectedValue();
            if (sel == null) {
                return;
            }
            if (library.removePublisher(sel)) {
                pubModel.removeElement(sel);
            }
        });
        btnPubRefresh.addActionListener(e -> {
            pubModel.clear();
            for (String s : library.getPublishers()) {
                pubModel.addElement(s);
            }
        });
        adminTabs.add("Nhà Xuất Bản", pubPanel);

        // ========== GENRES MANAGEMENT ==========
        JPanel genPanel = new JPanel(new BorderLayout(6, 6));
        DefaultListModel<String> genModel = new DefaultListModel<>();
        for (String s : library.getGenres()) {
            genModel.addElement(s);
        }
        JList<String> lstGen = new JList<>(genModel);
        genPanel.add(new JScrollPane(lstGen), BorderLayout.CENTER);

        JPanel genActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnGenAdd = new JButton("Thêm");
        JButton btnGenDelete = new JButton("Xoá");
        JButton btnGenRefresh = new JButton("Refresh");
        genActions.add(btnGenAdd);
        genActions.add(btnGenDelete);
        genActions.add(btnGenRefresh);
        genPanel.add(genActions, BorderLayout.NORTH);

        btnGenAdd.addActionListener(e -> {
            String v = JOptionPane.showInputDialog(this, "Thể Loại:");
            if (v == null || v.trim().isEmpty()) {
                return;
            }
            if (library.addGenre(v.trim())) {
                genModel.addElement(v.trim());
            } else {
                JOptionPane.showMessageDialog(this, "Không Thể Thêm.");
            }
        });
        btnGenDelete.addActionListener(e -> {
            String sel = lstGen.getSelectedValue();
            if (sel == null) {
                return;
            }
            if (library.removeGenre(sel)) {
                genModel.removeElement(sel);
            }
        });
        btnGenRefresh.addActionListener(e -> {
            genModel.clear();
            for (String s : library.getGenres()) {
                genModel.addElement(s);
            }
        });
        adminTabs.add("Thẻ Loại", genPanel);

        // ========== REQUESTS ==========
        adminTabs.add("Requests", createRequestsPanel());

        // Nếu là employee → tab đầu tiên hiển thị là Requests
        if ("employee".equalsIgnoreCase(role)) {
            adminTabs.setSelectedIndex(adminTabs.indexOfTab("Requests"));
        }

        p.add(adminTabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel createRequestsPanel() {
        JPanel reqPanel = new JPanel(new BorderLayout(6, 6));
        java.util.List<BorrowRecord> pending = library.getPendingRequests();
        javax.swing.table.AbstractTableModel reqModel = new javax.swing.table.AbstractTableModel() {
            private final String[] cols = {"Mã SV", "Tên SV", "Khoa", "Khóa", "Lớp", "ID Sách", "Tên Sách", "Số lượng", "Số ngày", "Ngày", "Trạng thái"};

            @Override
            public int getRowCount() {
                return pending.size();
            }

            @Override
            public int getColumnCount() {
                return cols.length;
            }

            @Override
            public String getColumnName(int c) {
                return cols[c];
            }

            @Override
            public Object getValueAt(int r, int c) {
                BorrowRecord b = pending.get(r);
                switch (c) {
                    case 0:
                        return b.getStudentId();
                    case 1:
                        return b.getStudentName();
                    case 2:
                        return b.getFaculty();
                    case 3:
                        return b.getCourse();
                    case 4:
                        return b.getClassName();
                    case 5:
                        return b.getDocumentId();
                    case 6:
                        return b.getDocumentTitle();
                    case 7:
                        return b.getQuantity();
                    case 8:
                        return b.getRequestedDays();
                    case 9:
                        return b.getBorrowDate();
                    case 10:
                        return b.getStatus();
                }
                return null;
            }
        };
        JTable tblReq = new JTable(reqModel);
        tblReq.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reqPanel.add(new JScrollPane(tblReq), BorderLayout.CENTER);
        JPanel reqActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnReqRefresh = new JButton("Refresh");
        JButton btnReqAccept = new JButton("Chấp Nhận");
        JButton btnReqReject = new JButton("Từ Chối");
        reqActions.add(btnReqAccept);
        reqActions.add(btnReqReject);
        reqActions.add(btnReqRefresh);
        reqPanel.add(reqActions, BorderLayout.NORTH);

        btnReqRefresh.addActionListener(e -> {
            pending.clear();
            pending.addAll(library.getPendingRequests());
            reqModel.fireTableDataChanged();
        });

        btnReqAccept.addActionListener(e -> {
            int row = tblReq.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 yêu cầu trước");
                return;
            }
            BorrowRecord sel = pending.get(row);
            boolean ok = library.approveBorrowRequest(sel);
            JOptionPane.showMessageDialog(this, ok ? "Đã chấp nhận yêu cầu" : "Không thể chấp nhận (không khớp sinh viên hoặc không đủ sách)");
            pending.clear();
            pending.addAll(library.getPendingRequests());
            reqModel.fireTableDataChanged();
            refreshAllTables();
        });

        btnReqReject.addActionListener(e -> {
            int row = tblReq.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 yêu cầu trước");
                return;
            }
            BorrowRecord sel = pending.get(row);
            boolean ok = library.rejectBorrowRequest(sel);
            JOptionPane.showMessageDialog(this, ok ? "Đã từ chối yêu cầu" : "Từ chối không thành công");
            pending.clear();
            pending.addAll(library.getPendingRequests());
            reqModel.fireTableDataChanged();
            refreshAllTables();
        });

        return reqPanel;
    }

    private JPanel createDocumentsPanel() {

        JPanel p = new JPanel(new BorderLayout(8, 8));
        tblDocs = new JTable(docModel);
        tblDocs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblDocs), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xoá");
        JButton btnSearch = new JButton("Tìm Kiếm");
        JButton btnRefresh = new JButton("Refresh");

        // Truy cập dựa trên vai trò: admin = full, staff = add/edit/delete, reader = view only
        btnAdd.setEnabled(isAdmin || isStaff);
        btnEdit.setEnabled(isAdmin || isStaff);
        btnDelete.setEnabled(isAdmin || isStaff);

        btnAdd.addActionListener(e -> {
            Book b = Dialogs.promptBook(this);
            if (b != null) {
                if (library.findDocument(b.getId()) != null) {
                    JOptionPane.showMessageDialog(this, "ID sách đã tồn tại!");
                    return;
                }
                library.addDocument(b);
                docModel.fireAll();
            }
        });

        btnEdit.addActionListener(e -> {
            int row = tblDocs.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng trước.");
                return;
            }
            Document d = docModel.getAt(row);
            Book edited = Dialogs.promptBook(this);
            if (edited != null) {
                d.setTitle(edited.getTitle());
                d.setAuthor(edited.getAuthor());
                d.setQuantity(edited.getQuantity());
                if (d instanceof Book) {
                    ((Book) d).setGenre(edited.getGenre());
                }
                docModel.fireAll();
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblDocs.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng trước.");
                return;
            }
            Document d = docModel.getAt(row);
            int ok = JOptionPane.showConfirmDialog(this, "Xóa sách " + d.getId() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                library.removeDocument(d.getId());
                docModel.fireAll();
            }
        });
        btnSearch.addActionListener(e -> {
            String keyword = JOptionPane.showInputDialog(this, "Nhập tên sách để tra cứu:");
            if (keyword == null || keyword.trim().isEmpty()) {
                return;
            }

            try {
                String url = "https://www.googleapis.com/books/v1/volumes?q="
                        + java.net.URLEncoder.encode(keyword.trim(), "UTF-8");
                java.net.HttpURLConnection conn
                        = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();

                String json = sb.toString();

                // Lấy tên sách (title) bằng regex đơn giản
                java.util.regex.Pattern pTitle = java.util.regex.Pattern.compile("\"title\":\\s*\"(.*?)\"");
                java.util.regex.Matcher mTitle = pTitle.matcher(json);
                StringBuilder result = new StringBuilder();
                int count = 0;
                while (mTitle.find() && count < 20) { // giới hạn 20 kết quả
                    count++;
                    String title = mTitle.group(1).replace("\\\"", "\"");
                    result.append(count).append(". ").append(title).append("\n");
                }

                if (count == 0) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy kết quả nào.");
                } else {
                    JTextArea area = new JTextArea(result.toString());
                    area.setEditable(false);
                    JScrollPane scroll = new JScrollPane(area);
                    scroll.setPreferredSize(new Dimension(450, 300));
                    JOptionPane.showMessageDialog(this, scroll, "Kết quả tìm kiếm", JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi kết nối API:\n" + ex.getMessage());
            }
        });

        btnRefresh.addActionListener(e -> docModel.fireAll());

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnSearch);
        actions.add(btnRefresh);
//        JButton btnLogout = new JButton("Logout");
//        btnLogout.addActionListener(e -> {
//            this.setVisible(false);
//            String newRole = LoginDialog.showLogin(this);
//            if (newRole == null) {
//                dispose();
//                System.exit(0);
//                return;
//            }
//            javax.swing.SwingUtilities.invokeLater(() -> {
//                MainFrame f = new MainFrame(newRole);
//                f.setVisible(true);
//            });
//            dispose();
//        });
//        actions.add(btnLogout);
        p.add(actions, BorderLayout.NORTH);
        return p;
    }

    private JPanel createStudentsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        tblStudents = new JTable(studentModel);
        tblStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblStudents), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("xoá");
        JButton btnSearch = new JButton("Tìm Kiếm");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.setEnabled(isAdmin || isStaff);
        btnEdit.setEnabled(isAdmin || isStaff);
        btnDelete.setEnabled(isAdmin);

        btnAdd.addActionListener(e -> {
            Student s = Dialogs.promptStudent(this);
            if (s != null) {
                if (library.findStudent(s.getStudentId()) != null) {
                    JOptionPane.showMessageDialog(this, "Mã sinh viên đã tồn tại!");
                    return;
                }
                library.addStudent(s);
                studentModel.fireAll();
            }
        });

        btnEdit.addActionListener(e -> {
            int row = tblStudents.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng trước.");
                return;
            }
            Student s = studentModel.getAt(row);
            String name = JOptionPane.showInputDialog(this, "Tên mới:", s.getName());
            if (name != null && !name.trim().isEmpty()) {
                s.setName(name.trim());
                studentModel.fireAll();
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblStudents.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng trước.");
                return;
            }
            Student s = studentModel.getAt(row);
            int ok = JOptionPane.showConfirmDialog(this, "Xóa sinh viên " + s.getStudentId() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                library.removeStudent(s.getStudentId());
                studentModel.fireAll();
            }
        });
        btnSearch.addActionListener(e -> {
            String keyword = JOptionPane.showInputDialog(this, "Nhập tên sách để tra cứu:");
            if (keyword == null || keyword.trim().isEmpty()) {
                return;
            }

            try {
                String url = "https://www.googleapis.com/books/v1/volumes?q="
                        + java.net.URLEncoder.encode(keyword.trim(), "UTF-8");
                java.net.HttpURLConnection conn
                        = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();

                String json = sb.toString();

                // Lấy tên sách (title) bằng regex đơn giản
                java.util.regex.Pattern pTitle = java.util.regex.Pattern.compile("\"title\":\\s*\"(.*?)\"");
                java.util.regex.Matcher mTitle = pTitle.matcher(json);
                StringBuilder result = new StringBuilder();
                int count = 0;
                while (mTitle.find() && count < 20) { // giới hạn 20 kết quả
                    count++;
                    String title = mTitle.group(1).replace("\\\"", "\"");
                    result.append(count).append(". ").append(title).append("\n");
                }

                if (count == 0) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy kết quả nào.");
                } else {
                    JTextArea area = new JTextArea(result.toString());
                    area.setEditable(false);
                    JScrollPane scroll = new JScrollPane(area);
                    scroll.setPreferredSize(new Dimension(450, 300));
                    JOptionPane.showMessageDialog(this, scroll, "Kết quả tìm kiếm", JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi kết nối API:\n" + ex.getMessage());
            }
        });

        btnRefresh.addActionListener(e -> studentModel.fireAll());

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnRefresh);
//        JButton btnLogout = new JButton("Logout");
//        btnLogout.addActionListener(e -> {
//            this.setVisible(false);
//            String newRole = LoginDialog.showLogin(this);
//            if (newRole == null) {
//                dispose();
//                System.exit(0);
//                return;
//            }
//            javax.swing.SwingUtilities.invokeLater(() -> {
//                MainFrame f = new MainFrame(newRole);
//                f.setVisible(true);
//            });
//            dispose();
//        });
//        actions.add(btnLogout);
        p.add(actions, BorderLayout.NORTH);
        return p;
    }

    private JPanel createBorrowPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JComboBox<String> cbCourse = new JComboBox<>(new String[]{"k16", "k17", "k18", "k19", "k20"});
        JTextField txtBook = new JTextField();
        JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        JSpinner spDays = new JSpinner(new SpinnerNumberModel(14, 1, 365, 1));

        String[][] majors = {
            {"Điện - Điện tử", "Điện tử", "Tự động hoá", "Cơ điện tử", "Kỹ thuật điện", "Viễn thông"},
            {"Công nghệ thông tin", "CNTT", "Khoa học máy tính", "An toàn thông tin", "Kỹ thuật phần mềm", "Trí tuệ nhân tạo"},
            {"Kinh tế", "Kế toán", "Kiểm toán", "Quản trị kinh doanh", "Marketing", "Thương mại điện tử"},
            {"Ngoại ngữ - Du lịch", "Du lịch", "Quản trị khách sạn", "Hướng dẫn viên", "Ngôn ngữ Anh", "Ngôn ngữ Nhật", "Ngôn ngữ Trung"},
            {"Ngôn ngữ học", "Ngôn ngữ Anh", "Ngôn ngữ Nhật", "Ngôn ngữ Hàn", "Ngôn ngữ Trung", "Ngôn ngữ Pháp", "Ngôn ngữ Đức", "Ngôn ngữ Tây Ban Nha"}
        };
        JComboBox<String> cbFaculty = new JComboBox<>();
        JComboBox<String> cbClass = new JComboBox<>();

        for (String[] f : majors) {
            cbFaculty.addItem(f[0]);
        }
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

        JButton btnBorrow = new JButton("Mượn Sách");
        JButton btnReturnOne = new JButton("Trả Sách");
        int y = 0;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Mã sinh viên:"), c);
        c.gridx = 1;
        p.add(txtId, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Họ tên:"), c);
        c.gridx = 1;
        p.add(txtName, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Khoa/Trường:"), c);
        c.gridx = 1;
        p.add(cbFaculty, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Lớp/Ngành:"), c);
        c.gridx = 1;
        p.add(cbClass, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Khóa:"), c);
        c.gridx = 1;
        p.add(cbCourse, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("ID Sách cần mượn:"), c);
        c.gridx = 1;
        p.add(txtBook, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Số lượng:"), c);
        c.gridx = 1;
        p.add(spQty, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(new JLabel("Số ngày mượn:"), c);
        c.gridx = 1;
        p.add(spDays, c);

        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(btnBorrow, c);
        c.gridx = 1;
        p.add(btnReturnOne, c);

        // Gửi yêu cầu mượn sách đến manager
        btnBorrow.addActionListener(e -> {
            boolean ok = library.sendBorrowRequest(
                    txtId.getText().trim(),
                    txtName.getText().trim(),
                    (String) cbFaculty.getSelectedItem(),
                    (String) cbCourse.getSelectedItem(),
                    (String) cbClass.getSelectedItem(),
                    txtBook.getText().trim(),
                    (Integer) spQty.getValue(),
                    (Integer) spDays.getValue()
            );
            JOptionPane.showMessageDialog(this, ok ? "Yêu cầu đã được gửi!" : "Gửi yêu cầu thất bại (kiểm tra ID sách / số lượng).");
            // refresh request/record views
            refreshAllTables();
        });

        btnReturnOne.addActionListener(e -> {
            boolean ok = library.returnOne(txtId.getText().trim(), txtBook.getText().trim());
            JOptionPane.showMessageDialog(this, ok ? "Trả sách thành công!" : "Thất bại (kiểm tra mã SV / sách).");
            refreshAllTables();
        });

        return p;
    }

    private JPanel createRecordsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        tblRecords = new JTable(recordModel);
        tblRecords.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblRecords), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> recordModel.fireAll());
        actions.add(btnRefresh);
//        JButton btnLogout = new JButton("Logout");
//        btnLogout.addActionListener(e -> {
//            this.setVisible(false);
//            String newRole = LoginDialog.showLogin(this);
//            if (newRole == null) {
//                dispose();
//                System.exit(0);
//                return;
//            }
//            javax.swing.SwingUtilities.invokeLater(() -> {
//                MainFrame f = new MainFrame(newRole);
//                f.setVisible(true);
//            });
//            dispose();
//        });
//        actions.add(btnLogout);
        p.add(actions, BorderLayout.NORTH);

        return p;
    }

    private void refreshAllTables() {
        docModel.fireAll();
        studentModel.fireAll();
        recordModel.fireAll();
        if (returnModel != null) {
            returnModel.refresh();
        }
    }

}
