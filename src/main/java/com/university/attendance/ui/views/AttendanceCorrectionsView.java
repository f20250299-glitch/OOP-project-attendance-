package com.university.attendance.ui.views;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.Student;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AttendanceService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.layout.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Route(value = "corrections", layout = MainLayout.class)
@PageTitle("Attendance corrections - Attendance")
@RoleAllowed({Role.ADMIN, Role.TEACHER})
public class AttendanceCorrectionsView extends Div implements BeforeEnterObserver {
    private final AttendanceService attendance;
    private final AttendanceRecordRepository records;
    private final CourseRepository courses;
    private final UserRepository users;
    private final String actorId;
    private final Role role;
    private final Set<String> allowedCourseIds;

    private final Select<Course> course = new Select<>();
    private final DatePicker date = new DatePicker("Date");
    private final TextField studentQuery = new TextField("Student");
    private final Grid<AttendanceRecord> grid = ViewSupport.grid(new Grid<>(AttendanceRecord.class, false));

    public AttendanceCorrectionsView(AuthContext auth, AttendanceService attendance,
                                     AttendanceRecordRepository records, CourseRepository courses,
                                     UserRepository users) {
        this.attendance = attendance;
        this.records = records;
        this.courses = courses;
        this.users = users;
        User current = auth.currentUser();
        this.actorId = current.getId();
        this.role = current.getRole();

        List<Course> options = role == Role.ADMIN
                ? courses.findAll()
                : courses.findAll().stream()
                        .filter(option -> actorId.equals(option.getTeacherId()))
                        .toList();
        this.allowedCourseIds = new HashSet<>();
        options.forEach(option -> allowedCourseIds.add(option.getId()));

        course.setLabel("Course");
        course.setItems(options);
        course.setEmptySelectionAllowed(true);
        course.setEmptySelectionCaption("All courses");
        course.setItemLabelGenerator(Course::displayName);
        date.setClearButtonVisible(true);
        studentQuery.setPlaceholder("Name, username or id");
        studentQuery.setClearButtonVisible(true);

        course.addValueChangeListener(event -> reload());
        date.addValueChangeListener(event -> reload());
        studentQuery.addValueChangeListener(event -> reload());

        grid.addColumn(record -> userName(record.getStudentId())).setHeader("Student").setFlexGrow(2);
        grid.addColumn(record -> courseName(record.getCourseId())).setHeader("Course");
        grid.addColumn(AttendanceRecord::getSessionDate).setHeader("Date");
        grid.addComponentColumn(record -> {
            AttendanceStatus status = record.getStatus();
            String label = status == null ? "" : status.displayName();
            return new Badge(label, tone(status));
        }).setHeader("Status");
        grid.addColumn(record -> record.getSource() == null ? "" : record.getSource()).setHeader("Source");
        grid.addColumn(record -> record.getReason() == null ? "" : record.getReason())
                .setHeader("Reason").setFlexGrow(2);
        grid.addComponentColumn(this::editButton).setHeader("Action");
        grid.setHeight("520px");

        HorizontalLayout filters = new HorizontalLayout(course, date, studentQuery);
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.setWidthFull();
        add(ViewSupport.page("Attendance corrections",
                role == Role.ADMIN
                        ? "Find and correct any attendance record across all courses."
                        : "Find and correct attendance records in courses you teach.",
                ViewSupport.section("Filters", filters),
                ViewSupport.section("Attendance records", grid)));
        setWidthFull();
        reload();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("student").ifPresent(studentQuery::setValue);
        reload();
    }

    private Button editButton(AttendanceRecord record) {
        Button edit = new Button("Edit", event -> openEditor(record));
        edit.addClassName("small");
        return edit;
    }

    private void openEditor(AttendanceRecord record) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit attendance");

        Select<AttendanceStatus> status = new Select<>();
        status.setLabel("Status");
        status.setItems(AttendanceStatus.values());
        status.setItemLabelGenerator(AttendanceStatus::displayName);
        status.setValue(record.getStatus());
        status.setWidthFull();

        TextArea reason = new TextArea("Reason");
        reason.setValue(record.getReason() == null ? "" : record.getReason());
        reason.setRequiredIndicatorVisible(true);
        reason.setWidthFull();

        Button save = new Button("Save", event -> {
            if (status.getValue() == null) {
                Notification.show("Choose a status.", 3000, Notification.Position.BOTTOM_END);
                return;
            }
            if (reason.getValue() == null || reason.getValue().isBlank()) {
                reason.setInvalid(true);
                reason.setErrorMessage("Reason is required.");
                Notification.show("Reason is required.", 3000, Notification.Position.BOTTOM_END);
                return;
            }
            try {
                attendance.editRecord(actorId, record.getId(), status.getValue(), reason.getValue(), role);
                dialog.close();
                reload();
                Notification.show("Attendance corrected.", 3000, Notification.Position.BOTTOM_END);
            } catch (ValidationException | AttendanceLockedException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
            }
        });
        save.addClassName("primary");
        Button cancel = new Button("Cancel", event -> dialog.close());
        dialog.add(status, reason);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void reload() {
        String query = studentQuery.getValue() == null
                ? "" : studentQuery.getValue().trim().toLowerCase(Locale.ROOT);
        Course selectedCourse = course.getValue();
        LocalDate selectedDate = date.getValue();
        List<AttendanceRecord> filtered = records.findAll().stream()
                .filter(record -> role == Role.ADMIN || allowedCourseIds.contains(record.getCourseId()))
                .filter(record -> selectedCourse == null || selectedCourse.getId().equals(record.getCourseId()))
                .filter(record -> selectedDate == null || selectedDate.equals(record.getSessionDate()))
                .filter(record -> matchesStudent(record, query))
                .sorted(Comparator.comparing(AttendanceRecord::getSessionDate).reversed())
                .toList();
        grid.setItems(filtered);
    }

    private boolean matchesStudent(AttendanceRecord record, String query) {
        if (query.isEmpty()) {
            return true;
        }
        User user = users.findById(record.getStudentId()).orElse(null);
        if (user == null) {
            return record.getStudentId().toLowerCase(Locale.ROOT).contains(query);
        }
        if (text(user.getId()).contains(query)
                || text(user.getFullName()).contains(query)
                || text(user.getUsername()).contains(query)) {
            return true;
        }
        return user instanceof Student student
                && student.getStudentCode() != null
                && student.getStudentCode().toLowerCase(Locale.ROOT).contains(query);
    }

    private static String text(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private String userName(String userId) {
        return users.findById(userId).map(User::getFullName).orElse(userId);
    }

    private String courseName(String courseId) {
        return courses.findById(courseId).map(Course::displayName).orElse(courseId);
    }

    private static Badge.Tone tone(AttendanceStatus status) {
        if (status == null) {
            return Badge.Tone.MUTED;
        }
        return switch (status) {
            case PRESENT -> Badge.Tone.SAFE;
            case LATE -> Badge.Tone.WARNING;
            case ABSENT -> Badge.Tone.DANGER;
            case EXCUSED -> Badge.Tone.INFO;
        };
    }
}
