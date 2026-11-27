package com.university.attendance.ui.auth;

import com.university.attendance.exception.InvalidLoginException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.model.Role;
import com.university.attendance.service.AuthService;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "change-password", layout = MainLayout.class)
@PageTitle("Change password - Attendance")
@RoleAllowed({Role.ADMIN, Role.TEACHER, Role.STUDENT})
public class ChangePasswordView extends Div {
    private final AuthService authService;
    private final AuthContext auth;
    private final PasswordField current = new PasswordField("Current password");
    private final PasswordField next = new PasswordField("New password");
    private final PasswordField confirm = new PasswordField("Confirm new password");
    private final Span error = new Span();

    public ChangePasswordView(AuthService authService, AuthContext auth) {
        this.authService = authService;
        this.auth = auth;
        var user = auth.currentUser();
        H2 heading = new H2(user != null && user.isMustChangePassword()
                ? "Set a new password" : "Change password");
        heading.getStyle().set("font", Theme.PAGE_TITLE);
        Paragraph note = new Paragraph("Use at least eight characters. The change is saved and recorded in the audit log immediately.");
        note.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        error.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.DANGER));
        error.setVisible(false);

        Div card = new Div();
        card.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        card.getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        card.getStyle().set("border-radius", Theme.RADIUS_CARD);
        card.getStyle().set("padding", Theme.SPACE_3);
        card.getStyle().set("box-shadow", Theme.cardShadow(UI.getCurrent()));
        card.getStyle().set("max-width", "460px");
        card.getStyle().set("display", "flex");
        card.getStyle().set("flex-direction", "column");
        card.getStyle().set("gap", Theme.SPACE_2);

        current.setWidthFull();
        next.setWidthFull();
        confirm.setWidthFull();
        Button save = new Button("Update password", event -> save());
        save.addClassName("primary");
        Button cancel = new Button("Cancel", event -> UI.getCurrent().navigate(
                user == null ? "login" : user.getHomeRoute()));
        cancel.addClassName("tertiary");
        card.add(heading, note, current, next, confirm, error, save, cancel);
        add(card);
        getStyle().set("padding", Theme.SPACE_3);
    }

    private void save() {
        error.setVisible(false);
        var user = auth.currentUser();
        if (user == null) {
            UI.getCurrent().navigate("login");
            return;
        }
        if (!next.getValue().equals(confirm.getValue())) {
            showError("New passwords do not match.");
            return;
        }
        try {
            authService.changePassword(user.getId(), current.getValue(), next.getValue());
            Notification.show("Password updated.", 3000, Notification.Position.BOTTOM_END);
            current.setValue("");
            next.setValue("");
            confirm.setValue("");
            UI.getCurrent().navigate(user.getHomeRoute());
        } catch (InvalidLoginException | ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisible(true);
    }
}
