package com.university.attendance.security;

import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.AppEnvironment;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.UUID;

@Component
public class AuthContext {
    private final UserRepository users;
    private final AuditRepository audit;
    private final AppEnvironment environment;

    private static final class RequestedPath {
        private final String value;

        private RequestedPath(String value) {
            this.value = value;
        }
    }

    public AuthContext(UserRepository users, AuditRepository audit, AppEnvironment environment) {
        this.users = users;
        this.audit = audit;
        this.environment = environment;
    }

    public User currentUser() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return null;
        }
        User cached = session.getAttribute(User.class);
        if (cached == null) {
            return null;
        }
        User fresh = users.findById(cached.getId()).orElse(null);
        if (fresh == null || !fresh.isActive()) {
            session.close();
            return null;
        }
        session.setAttribute(User.class, fresh);
        return fresh;
    }

    public void signIn(User user) {
        VaadinSession.getCurrent().setAttribute(User.class, users.findById(user.getId()).orElse(user));
    }

    public void signOut() {
        User user = currentUser();
        if (user != null) {
            audit.save(new AuditEntry("audit-" + UUID.randomUUID(), user.getId(), "LOGOUT", "auth",
                    "", "", "", "Signed out", environment.now()));
        }
        VaadinSession.getCurrent().close();
        UI.getCurrent().navigate("login");
    }

    public boolean hasAnyRole(Role... roles) {
        User user = currentUser();
        return user != null && Arrays.asList(roles).contains(user.getRole());
    }

    public void rememberRequestedPath(String path) {
        if (path != null && !path.isBlank() && !path.startsWith("login")) {
            VaadinSession.getCurrent().setAttribute(RequestedPath.class, new RequestedPath(path));
        }
    }

    public String consumeRequestedPath() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return "";
        }
        RequestedPath stored = session.getAttribute(RequestedPath.class);
        session.setAttribute(RequestedPath.class, null);
        return stored == null ? "" : stored.value;
    }
}
