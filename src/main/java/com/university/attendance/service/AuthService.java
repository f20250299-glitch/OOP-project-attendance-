package com.university.attendance.service;

import com.university.attendance.exception.InvalidLoginException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.PasswordUtil;
import com.university.attendance.util.Validator;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Authenticates users against BCrypt hashes and role selection. */
@Service
public class AuthService {
    private final UserRepository users;
    private final AuditRepository audit;
    private final AppEnvironment environment;

    public AuthService(UserRepository users, AuditRepository audit, AppEnvironment environment) {
        this.users = users;
        this.audit = audit;
        this.environment = environment;
    }

    /** Verifies credentials and the selected role, then returns the user. */
    public User login(String username, String password, Role selectedRole) throws InvalidLoginException {
        User user;
        try {
            user = users.findByUsername(Validator.username(username)).orElse(null);
        } catch (ValidationException ex) {
            writeAudit("", "LOGIN_FAILURE", "auth", "", "", "", "Invalid username");
            throw new InvalidLoginException(ex.getMessage());
        }
        if (user == null) {
            writeAudit("", "LOGIN_FAILURE", "auth", "", "", "", "Unknown username");
            throw new InvalidLoginException("No account matches that username.");
        }
        if (!user.isActive()) {
            writeAudit(user.getId(), "LOGIN_FAILURE", "auth", "", "", "", "Disabled account");
            throw new InvalidLoginException("This account is disabled.");
        }
        if (user.getRole() != selectedRole) {
            writeAudit(user.getId(), "LOGIN_FAILURE", "auth", "", "", "", "Wrong role selected");
            throw new InvalidLoginException("Choose the correct role for this account.");
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            writeAudit(user.getId(), "LOGIN_FAILURE", "auth", "", "", "", "Incorrect password");
            throw new InvalidLoginException("Incorrect password.");
        }
        writeAudit(user.getId(), "LOGIN_SUCCESS", "auth", "", "", "", "Signed in");
        return user;
    }

    /** Changes a password after checking the current one and strength rules. */
    public void changePassword(String userId, String currentPassword, String newPassword)
            throws InvalidLoginException, ValidationException {
        User user = users.findById(userId).orElseThrow(() -> new InvalidLoginException("Account not found."));
        if (!PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidLoginException("Current password is incorrect.");
        }
        String strong = Validator.password(newPassword);
        if (PasswordUtil.matches(strong, user.getPasswordHash())) {
            throw new ValidationException("Choose a password different from the current one.");
        }
        user.setPasswordHash(PasswordUtil.hash(strong));
        user.setMustChangePassword(false);
        users.save(user);
        writeAudit(user.getId(), "PASSWORD_CHANGE", "user", user.getId(), "", "",
                "Password changed by account holder");
    }

    private void writeAudit(String actorId, String action, String entity, String entityId,
                            String oldValue, String newValue, String reason) {
        audit.save(new AuditEntry("audit-" + UUID.randomUUID(), actorId, action, entity,
                entityId, oldValue, newValue, reason, environment.now()));
    }
}
