package pos.system.java.util;

import pos.system.java.model.User;

/**
 * Sesión de usuario actual del sistema.
 * Singleton in-memory; se limpia al cerrar sesión o salir.
 */
public final class Session {

    private static User currentUser;

    private Session() {}

    public static void setCurrentUser(User user) { currentUser = user; }

    public static User getCurrentUser() { return currentUser; }

    public static boolean isAuthenticated() { return currentUser != null; }

    public static boolean isAdmin() { return currentUser != null && currentUser.isAdmin(); }

    public static void clear() { currentUser = null; }

    public static String displayName() {
        if (currentUser == null) return "Invitado";
        String fn = currentUser.getFullName();
        return (fn != null && !fn.isBlank()) ? fn : currentUser.getUsername();
    }

    public static String roleLabel() {
        return currentUser != null ? currentUser.getRole().getLabel() : "—";
    }
}
