package librarymanager.model;

import java.time.LocalDate;

public class BorrowRecord {

    public enum Status {
        PENDING, APPROVED, REJECTED, CLOSED
    }

    private final String studentId;
    private final String studentName;
    private final String faculty;
    private final String course;
    private final String className;
    private final String documentId;
    private final String documentTitle;
    private final LocalDate borrowDate;
    private final int quantity;
    private boolean returned;
    private Status status;

    private int id = -1;
    private int requestId = -1;
    private LocalDate dueDate;
    private int requestedDays = -1;

    public BorrowRecord(String studentId, String studentName, String faculty, String course, String className,
            String documentId, String documentTitle, LocalDate borrowDate, int quantity, Status status) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.faculty = faculty;
        this.course = course;
        this.className = className;
        this.documentId = documentId;
        this.documentTitle = documentTitle;
        this.borrowDate = borrowDate;
        this.quantity = quantity;
        this.returned = false;
        this.status = status == null ? Status.PENDING : status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getRequestId() {
        return requestId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public int getRequestedDays() {
        return requestedDays;
    }

    public void setRequestedDays(int days) {
        this.requestedDays = days;
    }

   
    public BorrowRecord(String studentId, String studentName,
            String documentId, String documentTitle,
            LocalDate borrowDate, int quantity) {
        this(studentId, studentName, "", "", "", documentId, documentTitle, borrowDate, quantity, Status.APPROVED);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getFaculty() {
        return faculty;
    }

    public String getCourse() {
        return course;
    }

    public String getClassName() {
        return className;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getDocumentTitle() {
        return documentTitle;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status s) {
        this.status = s;
    }

    
    public String toLine() {
        String safeTitle = documentTitle == null ? "" : documentTitle.replace("|", "\\|");
        return String.join("|",
                studentId == null ? "" : studentId,
                studentName == null ? "" : studentName,
                faculty == null ? "" : faculty,
                course == null ? "" : course,
                className == null ? "" : className,
                documentId == null ? "" : documentId,
                safeTitle,
                borrowDate == null ? "" : borrowDate.toString(),
                Integer.toString(quantity),
                Boolean.toString(returned),
                (status == null ? "" : status.name())
        );
    }

    public static BorrowRecord fromLine(String line) {
        if (line == null) {
            return null;
        }
        
        java.util.List<String> parts = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (esc) {
                cur.append(ch);
                esc = false;
            } else if (ch == '\\') {
                esc = true;
            } else if (ch == '|') {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        parts.add(cur.toString());
        while (parts.size() < 11) {
            parts.add("");
        }
        try {
            String studentId = parts.get(0);
            String studentName = parts.get(1);
            String faculty = parts.get(2);
            String course = parts.get(3);
            String className = parts.get(4);
            String documentId = parts.get(5);
            String documentTitle = parts.get(6);
            java.time.LocalDate date = parts.get(7).isEmpty() ? java.time.LocalDate.now() : java.time.LocalDate.parse(parts.get(7));
            int qty = parts.get(8).isEmpty() ? 1 : Integer.parseInt(parts.get(8));
            boolean ret = Boolean.parseBoolean(parts.get(9));
            Status st = parts.get(10).isEmpty() ? Status.PENDING : Status.valueOf(parts.get(10));
            BorrowRecord r = new BorrowRecord(studentId, studentName, faculty, course, className, documentId, documentTitle, date, qty, st);
            r.setReturned(ret);
            return r;
        } catch (Exception ex) {
            return null;
        }
    }
}
