package com.university.attendance.ui.views;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.CalculatorService;
import com.university.attendance.service.SettingsService;
import com.university.attendance.service.WarningService;
import com.university.attendance.ui.charts.BarChart;
import com.university.attendance.ui.charts.DonutChart;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.components.EmptyState;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Route(value = "teacher/dashboard", layout = MainLayout.class)
@PageTitle("Teacher dashboard - Attendance")
@RoleAllowed(Role.TEACHER)
public class TeacherDashboardView extends Div {
    private final AuthContext auth;
    private final AppEnvironment environment;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AttendanceRecordRepository records;
    private final CalculatorService calculator;
    private final WarningService warnings;
    private final SettingsService settings;

    public TeacherDashboardView(AuthContext auth, AppEnvironment environment, CourseRepository courses,
                                EnrollmentRepository enrollments, AttendanceRecordRepository records,
                                CalculatorService calculator, WarningService warnings, SettingsService settings) {
        this.auth = auth;
        this.environment = environment;
        this.courses = courses;
        this.enrollments = enrollments;
        this.records = records;
        this.calculator = calculator;
        this.warnings = warnings;
        this.settings = settings;
        add(ViewSupport.page("Teach with live signals", "Your classes, attendance and students in one view.", sections()));
        setWidthFull();
    }

    private Component[] sections() {
        User user = auth.currentUser();
        List<Course> owned = courses.findByTeacher(user.getId());
        List<String> courseIds = owned.stream().map(Course::getId).toList();
        LocalDate from = environment.today().minusDays(30);
        List<AttendanceRecord> recent = records.findByRange(from, environment.today()).stream()
                .filter(record -> courseIds.contains(record.getCourseId()))
                .toList();
        double average = calculator.percentage(recent);
        List<WarningService.Defaulter> defaulters = warnings.professorDefaulters(user.getId());
        LinkedHashSet<String> studentIds = new LinkedHashSet<>();
        courseIds.forEach(courseId -> studentIds.addAll(enrollments.studentIdsFor(courseId)));

        HorizontalLayout stats = new HorizontalLayout(
                new StatCard(VaadinIcon.BOOK, String.valueOf(owned.size()), "Active courses",
                        "assigned to you", Theme.Color.PRIMARY),
                new StatCard(VaadinIcon.USERS, String.valueOf(studentIds.size()), "Students taught",
                        "unique enrolments", Theme.Color.SAFE),
                new StatCard(VaadinIcon.CHART_LINE, ViewSupport.percent(average), "Average attendance",
                        "last 30 days", Theme.Color.EXCUSED),
                new StatCard(VaadinIcon.WARNING, String.valueOf(defaulters.size()), "Below threshold",
                        "target " + settings.thresholdPercent() + "%", Theme.Color.WARNING));
        stats.setWidthFull();
        stats.setFlexGrow(1, stats.getComponentAt(0), stats.getComponentAt(1),
                stats.getComponentAt(2), stats.getComponentAt(3));

        Button live = new Button("Start live QR", event -> UI.getCurrent().navigate("teacher/live"));
        live.addClassName("primary");
        Button rollCall = new Button("Open roll call", event -> UI.getCurrent().navigate("teacher/roll-call"));
        Button watchlist = new Button("Student watchlist", event -> UI.getCurrent().navigate("teacher/students"));
        HorizontalLayout actions = new HorizontalLayout(live, rollCall, watchlist);

        Map<String, Double> courseAverages = new LinkedHashMap<>();
        Map<AttendanceStatus, Integer> counts = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus status : AttendanceStatus.values()) {
            counts.put(status, 0);
        }
        for (Course course : owned) {
            List<AttendanceRecord> courseRecords = recent.stream()
                    .filter(record -> course.getId().equals(record.getCourseId()))
                    .toList();
            courseAverages.put(course.getCode(), calculator.percentage(courseRecords));
        }
        recent.forEach(record -> counts.merge(record.getStatus(), 1, Integer::sum));

        HorizontalLayout charts = new HorizontalLayout(
                ViewSupport.section("Course attendance", new BarChart(courseAverages)),
                ViewSupport.section("Marked status mix", new DonutChart(counts)));
        charts.setWidthFull();
        charts.getStyle().set("flex-wrap", "wrap");

        Grid<WarningService.Defaulter> grid = ViewSupport.grid(new Grid<>(WarningService.Defaulter.class, false));
        grid.addColumn(WarningService.Defaulter::studentName).setHeader("Student");
        grid.addColumn(WarningService.Defaulter::courseName).setHeader("Course");
        grid.addColumn(defaulter -> ViewSupport.percent(defaulter.percentage())).setHeader("Attendance");
        grid.addComponentColumn(defaulter -> new Badge("Below target", Badge.Tone.DANGER)).setHeader("Signal");
        grid.setItems(defaulters);
        grid.setHeight("320px");

        Component warningPanel = defaulters.isEmpty()
                ? ViewSupport.section("Students below threshold", new EmptyState(VaadinIcon.CHECK_CIRCLE,
                        "Every student is above the configured threshold.", null, null))
                : ViewSupport.section("Students below threshold", grid);
        return new Component[]{stats, actions, charts, warningPanel};
    }
}
