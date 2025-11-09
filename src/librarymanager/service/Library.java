package librarymanager.service;

import java.time.LocalDate;
import java.util.*;
import librarymanager.model.*;

public class Library {

    private final List<Document> documents = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final List<BorrowRecord> borrowRecords = new ArrayList<>();
    private final List<String> publishers = new ArrayList<>();
    private final List<String> genres = new ArrayList<>();

    public Library() {
        refreshAllFromDb();
    }

    public void refreshAllFromDb() {
        documents.clear();
        documents.addAll(BookDAO.findAll());
        students.clear();
        students.addAll(StudentDAO.findAll());
        borrowRecords.clear();
        borrowRecords.addAll(BorrowRecordDAO.findAll());
    }

    // --- Documents ---
    public List<Document> getDocuments() {
        return documents;
    }

    public void addDocument(Document d) {
        BookDAO.insert((librarymanager.model.Book) d);
        documents.clear();
        documents.addAll(BookDAO.findAll());
    }

    public void removeDocument(String id) {
        BookDAO.delete(id);
        documents.clear();
        documents.addAll(BookDAO.findAll());
    }

    public Document findDocument(String id) {
        for (Document d : documents) {
            if (d.getId().equals(id)) {
                return d;
            }
        }
        return null;
    }

    public List<Document> searchDocuments(String kw) {
        return new ArrayList<>(BookDAO.search(kw));
    }

    // --- Students ---
    public List<Student> getStudents() {
        return students;
    }

    public boolean addStudent(Student s) {
        int id = StudentDAO.save(s);
        if (id != -1) {
            students.clear();
            students.addAll(StudentDAO.findAll());
            return true;
        }
        return false;
    }

    public boolean removeStudent(String studentId) {
        boolean ok = StudentDAO.deleteByCode(studentId);
        if (ok) {
            students.clear();
            students.addAll(StudentDAO.findAll());
        }
        return ok;
    }

    public Student findStudent(String studentId) {
        for (Student s : students) {
            if (s.getStudentId().equals(studentId)) {
                return s;
            }
        }
        return null;
    }

    // --- Records / Requests ---
    public List<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }

    // Full borrow (immediate approve) — persist to DB
    public boolean borrow(String studentId, String name, String faculty, String course, String className,
            String docId, int qty, int days) {
        if (qty <= 0) {
            return false;
        }
        Student s = findStudent(studentId);
        if (s == null) {
            s = new Student(studentId, name, faculty, course, className);
            if (!addStudent(s)) {
                return false;
            }
        } else {
            if (!isEmpty(name)) {
                s.setName(name);
            }
            if (!isEmpty(faculty)) {
                s.setFaculty(faculty);
            }
            if (!isEmpty(course)) {
                s.setCourse(course);
            }
            if (!isEmpty(className)) {
                s.setClassName(className);
            }
            StudentDAO.update(s);
        }

        Book b = null;
        try {
            b = BookDAO.findById(Integer.parseInt(docId));
        } catch (Exception ex) {
        }
        if (b == null || b.getQuantity() < qty) {
            return false;
        }

        try (java.sql.Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try (java.sql.PreparedStatement ps = c.prepareStatement(
                    "UPDATE books SET quantity = quantity - ? WHERE id=? AND quantity >= ?")) {
                ps.setInt(1, qty);
                ps.setInt(2, Integer.parseInt(docId));
                ps.setInt(3, qty);
                if (ps.executeUpdate() == 0) {
                    c.rollback();
                    return false;
                }
            }

            // tìm kiếm sv
            int stuId = StudentDAO.getIdByCode(studentId);
            if (days > 0) {
                try (java.sql.PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO borrow_records(student_id, book_id, qty, borrow_date, due_date, status) VALUES(?,?,?,?,?,?)")) {
                    ps.setInt(1, stuId);
                    ps.setInt(2, Integer.parseInt(docId));
                    ps.setInt(3, qty);
                    ps.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setDate(5, java.sql.Date.valueOf(LocalDate.now().plusDays(days)));
                    ps.setString(6, "APPROVED");
                    ps.executeUpdate();
                }
            } else {
                try (java.sql.PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO borrow_records(student_id, book_id, qty, borrow_date, status) VALUES(?,?,?,?,?)")) {
                    ps.setInt(1, stuId);
                    ps.setInt(2, Integer.parseInt(docId));
                    ps.setInt(3, qty);
                    ps.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setString(5, "APPROVED");
                    ps.executeUpdate();
                }
            }
            // Cập nhật số sách đang mượn của sinh viên
            try (java.sql.PreparedStatement ps = c.prepareStatement("UPDATE students SET current_borrowed = current_borrowed + ? WHERE id=?")) {
                ps.setInt(1, qty);
                ps.setInt(2, stuId);
                ps.executeUpdate();
            }

            c.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }

        refreshAllFromDb();
        return true;
    }

    // Mượn sách
    public boolean borrow(String studentId, String docId, int qty) {
        Student s = findStudent(studentId);
        if (s == null) {
            s = new Student(studentId, "Sinh viên " + studentId);
            addStudent(s);
        }
        int days = s.getMaxBorrowDays() > 0 ? s.getMaxBorrowDays() : 14;
        return borrow(studentId, s.getName(), s.getFaculty(), s.getCourse(), s.getClassName(), docId, qty, days);
    }

    // gửi yêu cầu mượn và ktra ở bảng requests
    public boolean sendBorrowRequest(String studentId, String name, String faculty, String course, String className,
            String docId, int qty, int requestedDays) {
        if (qty <= 0) {
            return false;
        }
        Book b = null;
        try {
            b = BookDAO.findById(Integer.parseInt(docId));
        } catch (Exception ex) {
        }
        if (b == null) {
            return false;
        }

        Student s = findStudent(studentId);
        if (s == null) {
            s = new Student(studentId, name, faculty, course, className);
            if (!addStudent(s)) {
                return false;
            }
        } else {
            if (!isEmpty(name)) {
                s.setName(name);
            }
            StudentDAO.update(s);
        }

        int stuDbId = StudentDAO.getIdByCode(studentId);
        if (stuDbId == -1) {
            return false;
        }

        return RequestDAO.create(stuDbId, Integer.parseInt(docId), qty, requestedDays);
    }

    // Trả về danh sách đang chờ xử lý
    public java.util.List<BorrowRecord> getPendingRequests() {
        java.util.List<BorrowRecord> out = new java.util.ArrayList<>();
        java.util.List<Object[]> rows = RequestDAO.listPending();
        for (Object[] r : rows) {
            BorrowRecord br = new BorrowRecord(
                    (String) r[1], // student_code
                    (String) r[2], // student name
                    r[3] == null ? "" : (String) r[3], // faculty
                    r[4] == null ? "" : (String) r[4], // course
                    r[5] == null ? "" : (String) r[5], // className
                    String.valueOf(r[6]), // book_id
                    (String) r[7], // title
                    r[11] instanceof java.sql.Timestamp ? ((java.sql.Timestamp) r[11]).toLocalDateTime().toLocalDate() : LocalDate.now(),
                    (Integer) r[8],
                    BorrowRecord.Status.PENDING
            );
            try {
                br.setRequestId((Integer) r[0]);
            } catch (Exception ex) {
            }
            try {
                br.setRequestedDays(r[9] instanceof Integer ? (Integer) r[9] : -1);
            } catch (Exception ex) {
            }
            out.add(br);
        }
        return out;
    }

    // Phê duyệt yêu cầu
    public boolean approveBorrowRequest(BorrowRecord req) {
        if (req == null || req.getRequestId() <= 0) {
            return false;
        }
        // check đk sinh viên tồn tại
        int stuDbId = StudentDAO.getIdByCode(req.getStudentId());
        if (stuDbId == -1) {
            return false;
        }
        int bookId;
        try {
            bookId = Integer.parseInt(req.getDocumentId());
        } catch (Exception ex) {
            return false;
        }

        // Kiểm tra tình trạng 
        try (java.sql.Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try (java.sql.PreparedStatement ps = c.prepareStatement(
                    "UPDATE books SET quantity = quantity - ? WHERE id=? AND quantity >= ?")) {
                ps.setInt(1, req.getQuantity());
                ps.setInt(2, bookId);
                ps.setInt(3, req.getQuantity());
                if (ps.executeUpdate() == 0) {
                    c.rollback();
                    return false;
                }
            }

            try (java.sql.PreparedStatement ps = c.prepareStatement(
                    "UPDATE requests SET status='APPROVED' WHERE id=?")) {
                ps.setInt(1, req.getRequestId());
                ps.executeUpdate();
            }

            int days = req.getRequestedDays() > 0 ? req.getRequestedDays() : findStudent(req.getStudentId()).getMaxBorrowDays();
            java.sql.Date due = java.sql.Date.valueOf(LocalDate.now().plusDays(days));
            try (java.sql.PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO borrow_records(request_id, student_id, book_id, qty, borrow_date, due_date, status) VALUES(?,?,?,?,CURRENT_DATE,?,?)")) {
                ps.setInt(1, req.getRequestId());
                ps.setInt(2, stuDbId);
                ps.setInt(3, bookId);
                ps.setInt(4, req.getQuantity());
                ps.setDate(5, due);
                ps.setString(6, "APPROVED");
                ps.executeUpdate();
            }
            // Cập nhật danh sách mượn sách của sinh viên
            try (java.sql.PreparedStatement ps = c.prepareStatement("UPDATE students SET current_borrowed = current_borrowed + ? WHERE id=?")) {
                ps.setInt(1, req.getQuantity());
                ps.setInt(2, stuDbId);
                ps.executeUpdate();
            }

            c.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }

        refreshAllFromDb();
        return true;
    }

    public boolean rejectBorrowRequest(BorrowRecord req) {
        if (req == null || req.getRequestId() <= 0) {
            return false;
        }
        String sql = "UPDATE requests SET status='REJECTED' WHERE id=?";
        try (java.sql.Connection c = Database.getConnection(); java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, req.getRequestId());
            int u = ps.executeUpdate();
            if (u > 0) {
                refreshAllFromDb();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean returnOne(String studentId, String docId) {
        int borrowId = BorrowRecordDAO.findOpenBorrowId(studentId, docId);
        if (borrowId <= 0) {
            return false;
        }
        boolean ok = ReturnService.returnBooks(borrowId, 1);
        if (ok) {
            refreshAllFromDb();
        }
        return ok;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    // --- Publishers & Genres (in-memory only now; file-persistence removed) ---
    public java.util.List<String> getPublishers() {
        return new ArrayList<>(publishers);
    }

    public boolean addPublisher(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        if (publishers.contains(name)) {
            return false;
        }
        publishers.add(name);
        return true;
    }

    public boolean removePublisher(String name) {
        return publishers.remove(name);
    }

    public java.util.List<String> getGenres() {
        return new ArrayList<>(genres);
    }

    public boolean addGenre(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        if (genres.contains(name)) {
            return false;
        }
        genres.add(name);
        return true;
    }

    public boolean removeGenre(String name) {
        return genres.remove(name);
    }
}
