package com.university.attendance.ui.views;

import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;

@Route(value = "admin/audit", layout = MainLayout.class)
@PageTitle("Audit trail - Attendance")
@RoleAllowed(Role.ADMIN)
public class AdminAuditView extends Div {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminAuditView(AuditRepository audit, UserRepository users, AppEnvironment environment) {
        Grid<AuditEntry> grid = ViewSupport.grid(new Grid<>(AuditEntry.class, false));
        grid.addColumn(entry -> actorName(users, entry)).setHeader("Actor");
        grid.addComponentColumn(entry -> new Badge(text(entry.getAction()), tone(entry.getAction())))
                .setHeader("Action");
        grid.addColumn(entry -> text(entry.getEntity())).setHeader("Entity");
        grid.addColumn(entry -> text(entry.getEntityId())).setHeader("Entity ID");
        grid.addColumn(entry -> text(entry.getOldValue())).setHeader("Old value");
        grid.addColumn(entry -> text(entry.getNewValue())).setHeader("New value");
        grid.addColumn(entry -> text(entry.getReason())).setHeader("Reason");
        grid.addColumn(entry -> entry.getTimestamp() == null
                ? "" : TIME.withZone(environment.zoneId()).format(entry.getTimestamp())).setHeader("Time");
        grid.setItems(audit.findRecentFirst());
        grid.setHeight("600px");
        add(ViewSupport.page("Audit trail",
                "Recent administrative and attendance changes, newest first.",
                ViewSupport.section("Recent activity", grid)));
        setWidthFull();
    }

    private static String actorName(UserRepository users, AuditEntry entry) {
        String actorId = entry.getActorId();
        if (actorId == null || actorId.isBlank()) {
            return "System";
        }
        return users.findById(actorId).map(User::getFullName).orElse(actorId);
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static Badge.Tone tone(String action) {
        if (action == null) {
            return Badge.Tone.MUTED;
        }
        if (action.endsWith("CREATE") || action.endsWith("ENABLE")
                || action.endsWith("ACTIVATE") || action.endsWith("ENROLL")) {
            return Badge.Tone.SAFE;
        }
        if (action.endsWith("DISABLE") || action.endsWith("ARCHIVE") || action.endsWith("UNENROLL")) {
            return Badge.Tone.WARNING;
        }
        if (action.endsWith("RESET")) {
            return Badge.Tone.DANGER;
        }
        return Badge.Tone.INFO;
    }
}
