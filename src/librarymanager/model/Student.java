package librarymanager.model;

import java.util.HashMap;
import java.util.Map;

public class Student {

    private String studentId;
    private String name;
    private String faculty;
    private String course;
    private String className;
    private int maxBorrowDays = 14;
    private final Map<String, Integer> borrowed = new HashMap<>();

    public Student(String studentId, String name) {
        this(studentId, name, "", "", "");
    }

    public Student(String studentId, String name, String faculty, String course, String className) {
        this.studentId = studentId;
        this.name = name;
        this.faculty = faculty;
        this.course = course;
        this.className = className;
    }

    public Student(String studentId, String name, String faculty, String course, String className, int maxBorrowDays) {
        this(studentId, name, faculty, course, className);
        this.maxBorrowDays = maxBorrowDays;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getMaxBorrowDays() {
        return maxBorrowDays;
    }

    public void setMaxBorrowDays(int days) {
        this.maxBorrowDays = days;
    }

    
    public String toLine() {
        return String.format("%s:%s:%s:%s:%s:%d",
                studentId == null ? "" : studentId.trim(),
                name == null ? "" : name.trim(),
                faculty == null ? "" : faculty.trim(),
                course == null ? "" : course.trim(),
                className == null ? "" : className.trim(),
                maxBorrowDays
        );
    }

    public static Student fromLine(String line) {
        if (line == null) {
            return null;
        }
        String[] p = line.split(":", -1);
        if (p.length < 2) {
            return null;
        }
        String id = p[0].trim();
        String name = p.length > 1 ? p[1].trim() : "";
        String faculty = p.length > 2 ? p[2].trim() : "";
        String course = p.length > 3 ? p[3].trim() : "";
        String className = p.length > 4 ? p[4].trim() : "";
        int days = 14;
        try {
            if (p.length > 5) {
                days = Integer.parseInt(p[5].trim());
            }
        } catch (Exception ex) {
            days = 14;
        }
        return new Student(id, name, faculty, course, className, days);
    }

    public Map<String, Integer> getBorrowedMap() {
        return borrowed;
    }

    public int getBorrowedCount() {
        int sum = 0;
        for (int q : borrowed.values()) {
            sum += q;
        }
        return sum;
    }

    public void addBorrow(String docId, int qty) {
        borrowed.put(docId, borrowed.getOrDefault(docId, 0) + qty);
    }

    public boolean returnOne(String docId) {
        Integer cur = borrowed.get(docId);
        if (cur == null || cur <= 0) {
            return false;
        }
        if (cur == 1) {
            borrowed.remove(docId);
        } else {
            borrowed.put(docId, cur - 1);
        }
        return true;
    }
}
