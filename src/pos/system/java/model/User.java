package pos.system.java.model;

public class User {

    public enum Role {
        ADMIN("Administrador"),
        CAJERO("Cajero"),
        MESERO("Mesero");

        private final String label;
        Role(String label) { this.label = label; }
        public String getLabel() { return label; }

        public static Role fromString(String s) {
            if (s == null) return CAJERO;
            try { return Role.valueOf(s.trim().toUpperCase()); }
            catch (IllegalArgumentException e) { return CAJERO; }
        }
    }

    private int     id;
    private String  username;
    private String  fullName;
    private Role    role;
    private String  passwordHash;
    private String  passwordSalt;
    private boolean active;
    private String  createdAt;

    public User() {}

    public User(int id, String username, String fullName, Role role,
                String passwordHash, String passwordSalt,
                boolean active, String createdAt) {
        this.id           = id;
        this.username     = username;
        this.fullName     = fullName != null ? fullName : "";
        this.role         = role != null ? role : Role.CAJERO;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.active       = active;
        this.createdAt    = createdAt != null ? createdAt : "";
    }

    public int     getId()             { return id; }
    public void    setId(int id)       { this.id = id; }

    public String  getUsername()       { return username; }
    public void    setUsername(String u) { this.username = u; }

    public String  getFullName()       { return fullName; }
    public void    setFullName(String n) { this.fullName = n != null ? n : ""; }

    public Role    getRole()           { return role; }
    public void    setRole(Role r)     { this.role = r != null ? r : Role.CAJERO; }

    public String  getPasswordHash()   { return passwordHash; }
    public void    setPasswordHash(String h) { this.passwordHash = h; }

    public String  getPasswordSalt()   { return passwordSalt; }
    public void    setPasswordSalt(String s) { this.passwordSalt = s; }

    public boolean isActive()          { return active; }
    public void    setActive(boolean a){ this.active = a; }

    public String  getCreatedAt()      { return createdAt; }
    public void    setCreatedAt(String c) { this.createdAt = c != null ? c : ""; }

    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() {
        return (fullName != null && !fullName.isEmpty()) ? fullName : username;
    }
}
