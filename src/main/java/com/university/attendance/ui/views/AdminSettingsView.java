package com.university.attendance.ui.views;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AdminService;
import com.university.attendance.service.SettingsService;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.LinkedHashMap;
import java.util.Map;

@Route(value = "admin/settings", layout = MainLayout.class)
@PageTitle("Settings - Attendance")
@RoleAllowed(Role.ADMIN)
public class AdminSettingsView extends Div {
    private final AdminService admin;
    private final AuthContext auth;
    private final SettingsService settings;
    private final IntegerField threshold = new IntegerField("Attendance threshold (%)");
    private final IntegerField lockDays = new IntegerField("Edit lock window (days)");
    private final Checkbox lateCounts = new Checkbox("LATE counts as present");
    private final Checkbox excusedCounts = new Checkbox("EXCUSED counts as present");
    private final Div overview = new Div();

    public AdminSettingsView(AdminService admin, AuthContext auth, SettingsService settings) {
        this.admin = admin;
        this.auth = auth;
        this.settings = settings;
        threshold.setValue(settings.thresholdPercent());
        lockDays.setValue(settings.lockDays());
        lateCounts.setValue(settings.lateCounts());
        excusedCounts.setValue(settings.excusedCounts());

        Button save = new Button("Save settings", event -> save());
        save.addClassName("primary");
        HorizontalLayout fields = new HorizontalLayout(threshold, lockDays, save);
        fields.setAlignItems(FlexComponent.Alignment.END);

        Div card = new Div();
        card.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        card.getStyle().set("border", "1px solid "
                + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        card.getStyle().set("border-radius", Theme.RADIUS_CARD);
        card.getStyle().set("padding", Theme.SPACE_3);
        card.getStyle().set("display", "flex");
        card.getStyle().set("flex-direction", "column");
        card.getStyle().set("gap", Theme.SPACE_2);
        card.add(fields, lateCounts, excusedCounts);

        Span note = new Span("Changes affect every calculation immediately. Existing records are not rewritten.");
        note.getStyle().set("font", Theme.CAPTION);
        note.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        add(ViewSupport.page("Attendance policy",
                "Tune the threshold, lock window and how special statuses are counted.", card, note,
                ViewSupport.section("Current settings", overview)));
        setWidthFull();
        refreshOverview();
    }

    private void save() {
        Integer thresholdValue = threshold.getValue();
        Integer lockDaysValue = lockDays.getValue();
        if (thresholdValue == null || lockDaysValue == null) {
            Notification.show("Enter a value for both numeric settings.", 4000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        if (!inRange(thresholdValue) || !inRange(lockDaysValue)) {
            Notification.show("Numeric settings must be between 1 and 100.", 4000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        Map<String, String> values = new LinkedHashMap<>();
        values.put(SettingsService.THRESHOLD, String.valueOf(thresholdValue));
        values.put(SettingsService.LOCK_DAYS, String.valueOf(lockDaysValue));
        values.put(SettingsService.LATE_COUNTS, String.valueOf(lateCounts.getValue()));
        values.put(SettingsService.EXCUSED_COUNTS, String.valueOf(excusedCounts.getValue()));
        try {
            User actor = auth.currentUser();
            if (actor == null) {
                throw new ValidationException("Your session has ended. Please sign in again.");
            }
            admin.updateSettings(actor.getId(), values);
            refreshOverview();
            Notification.show("Settings saved.", 3000, Notification.Position.BOTTOM_END);
        } catch (ValidationException | RuntimeException ex) {
            String message = ex.getMessage() == null ? "Could not save settings." : ex.getMessage();
            Notification.show(message, 4000, Notification.Position.BOTTOM_END);
        }
    }

    private void refreshOverview() {
        overview.removeAll();
        Map<String, String> values = settings.all();
        if (values.isEmpty()) {
            overview.add(new Span("No settings stored yet."));
            return;
        }
        values.forEach((key, value) -> {
            Span label = new Span(key);
            label.getStyle().set("font", Theme.CAPTION);
            label.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
            Span current = new Span(value);
            current.getStyle().set("font", Theme.BODY);
            HorizontalLayout row = new HorizontalLayout(label, current);
            row.setWidthFull();
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.getStyle().set("justify-content", "space-between");
            overview.add(row);
        });
    }

    private static boolean inRange(int value) {
        return value >= 1 && value <= 100;
    }
}
