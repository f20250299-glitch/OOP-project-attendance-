package com.university.attendance.ui.views;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.CalculatorService;
import com.university.attendance.service.SettingsService;
import com.university.attendance.ui.charts.BarChart;
import com.university.attendance.ui.charts.DonutChart;
import com.university.attendance.ui.charts.LineChart;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.components.StatCard;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Route(value = "admin/dashboard", layout = MainLayout.class)
@PageTitle("Admin dashboard - Attendance")
@RoleAllowed(Role.ADMIN)
public class AdminDashboardView extends Div {
    private final AppEnvironment environment;
    private final UserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AttendanceRecordRepository records;
    private final CalculatorService calculator;
    private final SettingsService settings;

    private static final class CourseRow {
        private final String code;
        private final String name;
        private final int students;
        private final double percentage;

        private CourseRow(String code, String name, int students, double percentage) {
            this.code = code;
            this.name = name;
            this.students = students;
            this.percentage = percentage;
        }
    }

    public AdminDashboardView(AppEnvironment environment, UserRepository users, CourseRepository courses,
                              EnrollmentRepository enrollments, AttendanceRecordRepository records,
                              CalculatorService calculator, SettingsService settings) {
        this.environment = environment;
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.records = records;
        this.calculator = calculator;
        this.settings = settings;
        add(ViewSupport.page("Campus attendance control",
                "All courses, accounts and attendance signals across the university.", sections()));
        setWidthFull();
    }

    private Component[] sections() {
        List<User> allUsers = users.findAll();
        long studentCount = allUsers.stream().filter(user -> user.getRole() == Role.STUDENT).count();
        long teacherCount = allUsers.stream().filter(user -> user.getRole() == Role.TEACHER).count();
        List<Course> allCourses = courses.findAll();
        List<AttendanceRecord> recent = records.findByRange(environment.today().minusDays(30), environment.today());
        double overall = calculator.percentage(recent);

        HorizontalLayout stats = new HorizontalLayout(
                new StatCard(VaadinIcon.USERS, String.valueOf(studentCount), "Students",
                        "registered accounts", Theme.Color.PRIMARY),
                new StatCard(VaadinIcon.USER, String.valueOf(teacherCount), "Teachers",
                        "registered accounts", Theme.Color.SAFE),
                new StatCard(VaadinIcon.BOOK, String.valueOf(allCourses.size()), "Courses",
                        "active and archived", Theme.Color.EXCUSED),
                new StatCard(VaadinIcon.CHART_LINE, ViewSupport.percent(overall), "Attendance",
                        "last 30 days", Theme.Color.PRIMARY));
        stats.setWidthFull();
        stats.setFlexGrow(1, stats.getComponentAt(0), stats.getComponentAt(1),
                stats.getComponentAt(2), stats.getComponentAt(3));

        Button manageUsers = new Button("Manage users", event -> UI.getCurrent().navigate("admin/users"));
        manageUsers.addClassName("primary");
        Button manageSettings = new Button("Settings", event -> UI.getCurrent().navigate("admin/settings"));
        Button reports = new Button("Reports", event -> UI.getCurrent().navigate("admin/reports"));
        HorizontalLayout actions = new HorizontalLayout(manageUsers, manageSettings, reports);

        Map<String, Double> courseAverages = new LinkedHashMap<>();
        List<CourseRow> courseRows = new ArrayList<>();
        for (Course course : allCourses) {
            List<AttendanceRecord> courseRecords = recent.stream()
                    .filter(record -> course.getId().equals(record.getCourseId()))
                    .toList();
            double percentage = calculator.percentage(courseRecords);
            courseAverages.put(course.getCode(), percentage);
            courseRows.add(new CourseRow(course.getCode(), course.getName(),
                    enrollments.studentIdsFor(course.getId()).size(), percentage));
        }

        Map<AttendanceStatus, Integer> counts = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus status : AttendanceStatus.values()) {
            counts.put(status, 0);
        }
        Map<LocalDate, List<AttendanceRecord>> byDate = new TreeMap<>();
        recent.forEach(record -> byDate.computeIfAbsent(record.getSessionDate(), key -> new ArrayList<>()).add(record));
        Map<LocalDate, Double> trend = new LinkedHashMap<>();
        byDate.forEach((date, daily) -> trend.put(date, calculator.percentage(daily)));
        recent.forEach(record -> counts.merge(record.getStatus(), 1, Integer::sum));

        HorizontalLayout charts = new HorizontalLayout(
                ViewSupport.section("Course attendance", new BarChart(courseAverages)),
                ViewSupport.section("Status mix", new DonutChart(counts)),
                ViewSupport.section("Daily trend", new LineChart(trend)));
        charts.setWidthFull();
        charts.getStyle().set("flex-wrap", "wrap");

        Grid<CourseRow> grid = ViewSupport.grid(new Grid<>(CourseRow.class, false));
        grid.addColumn(row -> row.code).setHeader("Code");
        grid.addColumn(row -> row.name).setHeader("Course");
        grid.addColumn(row -> row.students).setHeader("Students");
        grid.addColumn(row -> ViewSupport.percent(row.percentage)).setHeader("Attendance");
        grid.addComponentColumn(row -> new Badge(
                calculator.status(row.percentage) == com.university.attendance.model.HealthStatus.SAFE
                        ? "Healthy" : "Watch", calculator.status(row.percentage)
                        == com.university.attendance.model.HealthStatus.SAFE
                        ? Badge.Tone.SAFE : Badge.Tone.WARNING)).setHeader("Signal");
        grid.setItems(courseRows);
        grid.setHeight("320px");
        Div gridWrapper = new Div(grid);
        gridWrapper.setWidthFull();

        return new Component[]{stats, actions, charts,
                ViewSupport.section("Course overview", gridWrapper),
                ViewSupport.section("Policy", new com.vaadin.flow.component.html.Span(
                        "Threshold " + settings.thresholdPercent() + "% - records lock after "
                                + settings.lockDays() + " days - late counted "
                                + (settings.lateCounts() ? "present" : "absent")))};
    }
}
