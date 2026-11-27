package com.university.attendance.ui.views;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.CalculatorService;
import com.university.attendance.service.WarningService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.components.EmptyState;
import com.university.attendance.ui.layout.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

@Route(value = "teacher/students", layout = MainLayout.class)
@PageTitle("Student watchlist - Attendance")
@RoleAllowed(Role.TEACHER)
public class TeacherStudentsView extends Div implements BeforeEnterObserver {
    private final AuthContext auth;
    private final TextField search = new TextField("Search");
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final AttendanceRecordRepository records;
    private final CalculatorService calculator;
    private final WarningService warnings;

    private static final class StudentRow {
        private final String studentId;
        private final String name;
        private final String username;
        private final double percentage;
        private final String health;

        private StudentRow(String studentId, String name, String username, double percentage, String health) {
            this.studentId = studentId;
            this.name = name;
            this.username = username;
            this.percentage = percentage;
            this.health = health;
        }
    }

    public TeacherStudentsView(AuthContext auth, CourseRepository courses, EnrollmentRepository enrollments,
                               UserRepository users, AttendanceRecordRepository records, CalculatorService calculator,
                               WarningService warnings) {
        this.auth = auth;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.records = records;
        this.calculator = calculator;
        this.warnings = warnings;
        add(ViewSupport.page("Student watchlist", "Students below the threshold rise to the top.",
                warningPanel(), allStudentsPanel()));
        setWidthFull();
    }

    private Component warningPanel() {
        List<WarningService.Defaulter> defaulters = warnings.professorDefaulters(auth.currentUser().getId());
        if (defaulters.isEmpty()) {
            return ViewSupport.section("Students below threshold", new EmptyState(VaadinIcon.CHECK_CIRCLE,
                    "No student in your courses is below the threshold.", null, null));
        }
        Grid<WarningService.Defaulter> grid = ViewSupport.grid(new Grid<>(WarningService.Defaulter.class, false));
        grid.addColumn(WarningService.Defaulter::studentName).setHeader("Student");
        grid.addColumn(WarningService.Defaulter::courseName).setHeader("Course");
        grid.addColumn(row -> ViewSupport.percent(row.percentage())).setHeader("Attendance");
        grid.addComponentColumn(row -> new Badge("Needs attention", Badge.Tone.DANGER)).setHeader("Signal");
        grid.setItems(defaulters);
        grid.setHeight("320px");
        return ViewSupport.section("Students below threshold", grid);
    }

    private Component allStudentsPanel() {
        List<Course> owned = courses.findByTeacher(auth.currentUser().getId());
        List<String> courseIds = owned.stream().map(Course::getId).toList();
        LinkedHashSet<String> studentIds = new LinkedHashSet<>();
        courseIds.forEach(courseId -> studentIds.addAll(enrollments.studentIdsFor(courseId)));
        List<StudentRow> rows = new ArrayList<>();
        for (String studentId : studentIds) {
            User user = users.findById(studentId).orElse(null);
            if (user == null || user.getRole() != Role.STUDENT) {
                continue;
            }
            List<AttendanceRecord> relevant = records.findByStudent(user.getId()).stream()
                    .filter(record -> courseIds.contains(record.getCourseId()))
                    .toList();
            double percentage = calculator.percentage(relevant);
            String health = switch (calculator.status(percentage)) {
                case SAFE -> "Safe";
                case AT_RISK -> "At risk";
                case LOW -> "Low";
            };
            rows.add(new StudentRow(user.getId(), user.getFullName(), user.getUsername(), percentage, health));
        }
        Grid<StudentRow> grid = ViewSupport.grid(new Grid<>(StudentRow.class, false));
        grid.addColumn(row -> row.name).setHeader("Student");
        grid.addColumn(row -> row.username).setHeader("Username");
        grid.addColumn(row -> ViewSupport.percent(row.percentage)).setHeader("Attendance");
        grid.addComponentColumn(row -> new Badge(row.health, tone(row.health))).setHeader("Status");
        grid.addComponentColumn(row -> {
            Button corrections = new Button("Corrections",
                    event -> UI.getCurrent().navigate("corrections?student=" + row.studentId));
            Button leaves = new Button("Leaves",
                    event -> UI.getCurrent().navigate("leaves?student=" + row.studentId));
            corrections.addClassName("small");
            leaves.addClassName("small");
            return new HorizontalLayout(corrections, leaves);
        }).setHeader("Actions");
        search.setPlaceholder("Name or username");
        search.setClearButtonVisible(true);
        search.setWidth("260px");
        search.addValueChangeListener(event -> grid.setItems(filter(rows, search.getValue())));
        grid.setItems(rows);
        grid.setHeight("380px");
        Div wrapper = new Div(search, grid);
        wrapper.setWidthFull();
        return ViewSupport.section("All students in your courses", wrapper);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var values = event.getLocation().getQueryParameters().getParameters().get("query");
        search.setValue(values == null || values.isEmpty() ? "" : values.get(0));
    }

    private static List<StudentRow> filter(List<StudentRow> rows, String query) {
        if (query == null || query.isBlank()) {
            return rows;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return rows.stream()
                .filter(row -> row.name.toLowerCase(Locale.ROOT).contains(needle)
                        || row.username.toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    private static Badge.Tone tone(String health) {
        return switch (health) {
            case "Safe" -> Badge.Tone.SAFE;
            case "At risk" -> Badge.Tone.WARNING;
            default -> Badge.Tone.DANGER;
        };
    }
}
