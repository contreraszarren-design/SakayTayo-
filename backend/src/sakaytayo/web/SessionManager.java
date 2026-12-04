package sakaytayo.web;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Remembers who is logged in. The browser keeps a random token in a cookie; we map it to an email + role. */
public class SessionManager {
    private static final Map<String, String[]> SESSIONS = new HashMap<>(); // token -> {email, role}

    public static synchronized String start(String email, String role) {
        String token = UUID.randomUUID().toString();
        SESSIONS.put(token, new String[]{email, role});
        return token;
    }

    public static synchronized String[] get(String token) { return token == null ? null : SESSIONS.get(token); }
    public static synchronized void end(String token) { if (token != null) SESSIONS.remove(token); }

    public static synchronized void setRole(String token, String role) {
        String[] s = get(token);
        if (s != null) s[1] = role;
    }
}
