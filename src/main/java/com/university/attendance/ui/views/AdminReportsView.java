package com.university.attendance.ui.views;

import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.ReportService;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Route(value = "admin/reports", layout = MainLayout.class)
@PageTitle("Reports - Attendance")
@RoleAllowed(Role.ADMIN)
public class AdminReportsView extends Div {
    private final ReportService reports;
    private final AppEnvironment environment;
    private final DatePicker from = new DatePicker("From");
    private final DatePicker to = new DatePicker("To");
    private final Select<Course> course = new Select<>();
    private final Select<User> student = new Select<>();
    private final Div downloads = new Div();

    public AdminReportsView(ReportService reports, CourseRepository courses, UserRepository users,
                            AppEnvironment environment) {
        this.reports = reports;
        this.environment = environment;
        from.setValue(environment.today().minusDays(30));
        to.setValue(environment.today());

        course.setLabel("Course (for course report)");
        List<Course> allCourses = courses.findAll();
        course.setItems(allCourses);
        course.setItemLabelGenerator(Course::displayName);
        if (!allCourses.isEmpty()) {
            course.setValue(allCourses.get(0));
        }

        student.setLabel("Student (for per-student CSV)");
        List<User> allStudents = users.findAll().stream()
                .filter(user -> user.getRole() == Role.STUDENT)
                .toList();
        student.setItems(allStudents);
        student.setItemLabelGenerator(user -> user.getFullName() + " (" + user.getUsername() + ")");
        if (!allStudents.isEmpty()) {
            student.setValue(allStudents.get(0));
        }

        Button students = new Button("Students CSV", event -> addCsv("students.csv", reports.studentsCsv()));
        Button teachers = new Button("Teachers CSV", event -> addCsv("teachers.csv", reports.teachersCsv()));
        Button audit = new Button("Audit CSV", event -> addCsv("audit.csv", reports.auditCsv()));
        Button leaves = new Button("Leave CSV", event -> addCsv("leaves.csv", reports.leavesCsv()));
        Button sessions = new Button("Session CSV", event -> addCsv("sessions.csv", reports.sessionsCsv()));
        Button defaulters = new Button("Defaulters CSV", event -> {
            if (!validRange()) {
                return;
            }
            addCsv("defaulters.csv", reports.defaultersCsv(rangeFrom(), rangeTo()));
        });
        Button courseReport = new Button("Course attendance CSV", event -> {
            if (!validRange()) {
                return;
            }
            if (course.getValue() == null) {
                Notification.show("Choose a course first.", 3000, Notification.Position.BOTTOM_END);
                return;
            }
            addCsv("course-attendance.csv",
                    reports.courseAttendanceCsv(course.getValue().getId(), rangeFrom(), rangeTo()));
        });
        Button perStudent = new Button("Per-student CSV", event -> {
            if (!validRange()) {
                return;
            }
            if (student.getValue() == null) {
                Notification.show("Choose a student first.", 3000, Notification.Position.BOTTOM_END);
                return;
            }
            addCsv("student-attendance.csv",
                    reports.studentCsv(student.getValue().getId(), rangeFrom(), rangeTo()));
        });
        Button backup = new Button("Full backup ZIP", event -> addBytes("attendance-backup.zip",
                reports.fullBackupZip(), "application/zip"));
        backup.addClassName("primary");

        HorizontalLayout general = new HorizontalLayout(students, teachers, audit, leaves, sessions);
        HorizontalLayout targeted = new HorizontalLayout(defaulters, courseReport, perStudent, backup);
        general.setWidthFull();
        targeted.setWidthFull();

        HorizontalLayout range = new HorizontalLayout(from, to, course, student);
        range.setAlignItems(FlexComponent.Alignment.END);
        range.setWidthFull();
        downloads.getStyle().set("display", "flex");
        downloads.getStyle().set("flex-wrap", "wrap");
        downloads.getStyle().set("gap", "8px");

        add(ViewSupport.page("Reports and exports",
                "Every export is generated in memory from the current CSV store.",
                ViewSupport.section("Export", range, general, targeted),
                ViewSupport.section("Downloads", downloads)));
        setWidthFull();
    }

    private boolean validRange() {
        LocalDate start = from.getValue();
        LocalDate end = to.getValue();
        if (start == null || end == null) {
            Notification.show("Choose both From and To dates.", 3000, Notification.Position.BOTTOM_END);
            return false;
        }
        if (start.isAfter(end)) {
            Notification.show("From date must be on or before To date.", 3000,
                    Notification.Position.BOTTOM_END);
            return false;
        }
        return true;
    }

    private LocalDate rangeFrom() {
        return from.getValue() == null ? environment.today().minusDays(30) : from.getValue();
    }

    private LocalDate rangeTo() {
        return to.getValue() == null ? environment.today() : to.getValue();
    }

    private void addCsv(String filename, String csv) {
        addBytes(filename, csv.getBytes(StandardCharsets.UTF_8), "text/csv");
    }

    private void addBytes(String filename, byte[] bytes, String contentType) {
        downloads.removeAll();
        StreamResource resource = new StreamResource(filename,
                () -> new ByteArrayInputStream(bytes));
        resource.setContentType(contentType);
        Anchor link = new Anchor(resource, filename);
        link.getElement().setAttribute("download", true);
        link.getElement().setAttribute("class", "attendance-download");
        downloads.add(link);
    }
}
