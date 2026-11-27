package com.university.attendance.ui.views;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AttendanceService;
import com.university.attendance.ui.components.KeyCap;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.ShortcutRegistration;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Route(value = "teacher/roll-call", layout = MainLayout.class)
@PageTitle("Roll call - Attendance")
@RoleAllowed(Role.TEACHER)
public class TeacherRollCallView extends Div {
    private final String actorId;
    private final AppEnvironment environment;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final AttendanceRecordRepository records;
    private final AttendanceService attendance;
    private final Select<Course> course = new Select<>();
    private final DatePicker date = new DatePicker("Date");
    private final Grid<RollCallRow> grid = ViewSupport.grid(new Grid<>(RollCallRow.class, false));
    private final List<ShortcutRegistration> shortcuts = new ArrayList<>();

    private static final class RollCallRow {
        private final String studentId;
        private final String name;
        private AttendanceStatus status;

        private RollCallRow(String studentId, String name, AttendanceStatus status) {
            this.studentId = studentId;
            this.name = name;
            this.status = status;
        }
    }

    public TeacherRollCallView(AuthContext auth, AppEnvironment environment, CourseRepository courses,
                               EnrollmentRepository enrollments, UserRepository users,
                               AttendanceRecordRepository records, AttendanceService attendance) {
        User user = auth.currentUser();
        this.actorId = user.getId();
        this.environment = environment;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.records = records;
        this.attendance = attendance;

        List<Course> owned = courses.findByTeacher(actorId);
        course.setLabel("Course");
        course.setItems(owned);
        course.setItemLabelGenerator(Course::displayName);
        if (!owned.isEmpty()) {
            course.setValue(owned.get(0));
        }
        date.setValue(environment.today());
        course.addValueChangeListener(event -> loadRows());
        date.addValueChangeListener(event -> loadRows());

        Button load = new Button("Load students", event -> loadRows());
        Button save = new Button("Save roll call", event -> save());
        save.addClassName("primary");
        Button allPresent = new Button("Mark all present", event -> markAll());
        HorizontalLayout controls = new HorizontalLayout(course, date, load, allPresent, save);
        controls.setAlignItems(FlexComponent.Alignment.END);
        controls.setWidthFull();

        grid.addColumn(row -> row.name).setHeader("Student").setFlexGrow(2);
        grid.addComponentColumn(this::statusButtons).setHeader("Status").setFlexGrow(3);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.setHeight("420px");
        grid.setWidthFull();

        HorizontalLayout legend = new HorizontalLayout(
                key(VaadinShortcut.P, "Present"), key(VaadinShortcut.L, "Late"),
                key(VaadinShortcut.A, "Absent"), key(VaadinShortcut.E, "Excused"));
        legend.setAlignItems(FlexComponent.Alignment.CENTER);
        Span hint = new Span("Select a row, then press P, L, A or E. Changes are saved only when you click Save.");
        hint.getStyle().set("font", Theme.CAPTION);
        hint.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Div legendBox = new Div(legend, hint);
        legendBox.getStyle().set("display", "flex");
        legendBox.getStyle().set("flex-direction", "column");
        legendBox.getStyle().set("gap", Theme.SPACE_1);

        add(ViewSupport.page("Fast, keyboard-first roll call",
                "Mark a whole class in seconds with a full audit trail for every change.",
                ViewSupport.section("Select class", controls),
                ViewSupport.section("Students", legendBox, grid)));
        setWidthFull();
        registerShortcuts();
        loadRows();
        addDetachListener(event -> shortcuts.forEach(ShortcutRegistration::remove));
    }

    private enum VaadinShortcut {
        P, L, A, E
    }

    private Component key(VaadinShortcut shortcut, String label) {
        HorizontalLayout row = new HorizontalLayout(new KeyCap(shortcut.name()), new Span(label));
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        return row;
    }

    private void registerShortcuts() {
        shortcuts.add(UI.getCurrent().addShortcutListener(
                () -> applyToSelected(AttendanceStatus.PRESENT), Key.KEY_P)
                .listenOn(grid).allowBrowserDefault());
        shortcuts.add(UI.getCurrent().addShortcutListener(
                () -> applyToSelected(AttendanceStatus.LATE), Key.KEY_L)
                .listenOn(grid).allowBrowserDefault());
        shortcuts.add(UI.getCurrent().addShortcutListener(
                () -> applyToSelected(AttendanceStatus.ABSENT), Key.KEY_A)
                .listenOn(grid).allowBrowserDefault());
        shortcuts.add(UI.getCurrent().addShortcutListener(
                () -> applyToSelected(AttendanceStatus.EXCUSED), Key.KEY_E)
                .listenOn(grid).allowBrowserDefault());
    }

    private void applyToSelected(AttendanceStatus status) {
        RollCallRow selected = grid.asSingleSelect().getValue();
        if (selected == null) {
            Notification.show("Select a student row first.", 2500, Notification.Position.BOTTOM_END);
            return;
        }
        selected.status = status;
        grid.getDataProvider().refreshItem(selected);
    }

    private Component statusButtons(RollCallRow row) {
        HorizontalLayout buttons = new HorizontalLayout();
        for (AttendanceStatus status : AttendanceStatus.values()) {
            Button button = new Button(status.displayName(), event -> {
                row.status = status;
                grid.getDataProvider().refreshItem(row);
            });
            if (row.status == status) {
                button.addClassName("primary");
            }
            button.addClassName("small");
            buttons.add(button);
        }
        buttons.setSpacing(true);
        return buttons;
    }

    private void loadRows() {
        Course selected = course.getValue();
        if (selected == null || date.getValue() == null) {
            Notification.show("Choose a course and date.", 3000, Notification.Position.BOTTOM_END);
            return;
        }
        List<RollCallRow> rows = new ArrayList<>();
        for (String studentId : enrollments.studentIdsFor(selected.getId())) {
            String name = users.findById(studentId).map(User::getFullName).orElse(studentId);
            AttendanceRecord record = records.findByUnique(studentId, selected.getId(), date.getValue()).orElse(null);
            rows.add(new RollCallRow(studentId, name, record == null ? null : record.getStatus()));
        }
        grid.setItems(rows);
    }

    private void save() {
        Course selected = course.getValue();
        if (selected == null || date.getValue() == null) {
            Notification.show("Choose a course and date.", 3000, Notification.Position.BOTTOM_END);
            return;
        }
        Map<String, AttendanceStatus> marks = new LinkedHashMap<>();
        grid.getGenericDataView().getItems().forEach(row -> {
            if (row.status != null) {
                marks.put(row.studentId, row.status);
            }
        });
        if (marks.isEmpty()) {
            Notification.show("Mark at least one student before saving.", 3000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        try {
            attendance.saveRollCall(actorId, selected.getId(), date.getValue(), marks, Role.TEACHER);
            loadRows();
            Notification.show("Roll call saved with audit entries.", 3000, Notification.Position.BOTTOM_END);
        } catch (AttendanceLockedException | ValidationException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }

    private void markAll() {
        Course selected = course.getValue();
        LocalDate selectedDate = date.getValue();
        if (selected == null || selectedDate == null) {
            Notification.show("Choose a course and date.", 3000, Notification.Position.BOTTOM_END);
            return;
        }
        try {
            attendance.markAllPresent(actorId, selected.getId(), selectedDate, Role.TEACHER);
            loadRows();
            Notification.show("All students marked present.", 3000, Notification.Position.BOTTOM_END);
        } catch (AttendanceLockedException | ValidationException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }
}
