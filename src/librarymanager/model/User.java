package librarymanager.model;

public class User {

    private String username;
    private String password;
    private String role;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role == null ? "reader" : role;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String toLine() {
        return String.format("%s:%s:%s", username, password, role == null ? "reader" : role);
    }

    public static User fromLine(String line) {
        if (line == null) {
            return null;
        }
        String[] parts = line.split(":", -1);
        if (parts.length < 2) {
            return null;
        }
        String u = parts[0].trim();
        String p = parts.length > 1 ? parts[1].trim() : "";
        String r = parts.length > 2 && !parts[2].trim().isEmpty() ? parts[2].trim() : "reader";
        return new User(u, p, r);
    }
}
