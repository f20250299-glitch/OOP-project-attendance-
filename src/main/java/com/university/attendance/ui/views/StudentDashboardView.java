package com.university.attendance.ui.views;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.DuplicateAttendanceException;
import com.university.attendance.exception.SessionExpiredException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AttendanceService;
import com.university.attendance.service.CalculatorService;
import com.university.attendance.service.SettingsService;
import com.university.attendance.service.WarningService;
import com.university.attendance.ui.charts.BarChart;
import com.university.attendance.ui.charts.DonutChart;
import com.university.attendance.ui.charts.LineChart;
import com.university.attendance.ui.components.EmptyState;
import com.university.attendance.ui.components.ProgressRing;
import com.university.attendance.ui.components.StatCard;
import com.university.attendance.ui.components.SubjectCard;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Route(value = "student/dashboard", layout = MainLayout.class)
@PageTitle("Student dashboard - Attendance")
@RoleAllowed(Role.STUDENT)
public class StudentDashboardView extends com.vaadin.flow.component.html.Div implements BeforeEnterObserver {
    private final AuthContext auth;
    private final AttendanceService attendance;
    private final CalculatorService calculator;
    private final WarningService warnings;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final SettingsService settings;
    private String query = "";

    public StudentDashboardView(AuthContext auth, AttendanceService attendance,
                                CalculatorService calculator, WarningService warnings,
                                CourseRepository courses, EnrollmentRepository enrollments,
                                SettingsService settings) {
        this.auth = auth;
        this.attendance = attendance;
        this.calculator = calculator;
        this.warnings = warnings;
        this.courses = courses;
        this.enrollments = enrollments;
        this.settings = settings;
        setWidthFull();
        render();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var values = event.getLocation().getQueryParameters().getParameters().get("query");
        query = values == null || values.isEmpty() ? "" : values.get(0).trim();
        render();
    }

    private void render() {
        removeAll();
        add(ViewSupport.page("Your attendance, clearly", "Live numbers from every marked class.", buildSections()));
    }

    private com.vaadin.flow.component.Component[] buildSections() {
        User user = auth.currentUser();
        List<AttendanceRecord> records = attendance.recordsForStudent(user.getId());
        double overall = calculator.percentage(records);
        long present = calculator.attendedCount(records);
        int safeSkip = calculator.safeSkip((int) present, records.size());
        var alertList = warnings.studentWarnings(user.getId());

        HorizontalLayout stats = new HorizontalLayout(
                new StatCard(VaadinIcon.CHART_LINE, ViewSupport.percent(overall), "Overall attendance",
                        "Target " + calculatorTarget(), Theme.Color.PRIMARY),
                new StatCard(VaadinIcon.CHECK_CIRCLE, String.valueOf(present), "Classes attended",
                        "from " + records.size() + " records", Theme.Color.SAFE),
                new StatCard(VaadinIcon.SHIELD, String.valueOf(safeSkip), "Safe skips remaining",
                        "without dropping below target", Theme.Color.EXCUSED),
                new StatCard(VaadinIcon.WARNING, String.valueOf(alertList.size()), "Courses needing attention",
                        "personalised risk alerts", alertList.isEmpty() ? Theme.Color.SAFE : Theme.Color.WARNING));
        stats.setWidthFull();
        stats.setFlexGrow(1, stats.getComponentAt(0), stats.getComponentAt(1),
                stats.getComponentAt(2), stats.getComponentAt(3));
        stats.setAlignItems(FlexComponent.Alignment.STRETCH);

        com.vaadin.flow.component.Component subjects = subjectSection(user, records);
        com.vaadin.flow.component.Component trends = trendSection(records);
        com.vaadin.flow.component.Component alerts = alertSection(alertList);
        com.vaadin.flow.component.Component quickMark = quickMarkSection(user);
        return new com.vaadin.flow.component.Component[]{stats, quickMark, subjects, trends, alerts};
    }

    private String calculatorTarget() {
        return settings.thresholdPercent() + "%";
    }

    private com.vaadin.flow.component.Component subjectSection(User user, List<AttendanceRecord> records) {
        List<SubjectCard> cards = new ArrayList<>();
        Map<String, List<AttendanceRecord>> byCourse = new LinkedHashMap<>();
        for (AttendanceRecord record : records) {
            byCourse.computeIfAbsent(record.getCourseId(), key -> new ArrayList<>()).add(record);
        }
        for (String courseId : enrollments.courseIdsFor(user.getId())) {
            Course course = courses.findById(courseId).orElse(null);
            if (course == null || !course.isActive() || !matchesQuery(course)) {
                continue;
            }
            List<AttendanceRecord> courseRecords = byCourse.getOrDefault(courseId, List.of());
            double percentage = calculator.percentage(courseRecords);
            var health = calculator.status(percentage);
            long attended = calculator.attendedCount(courseRecords);
            int safeSkip = calculator.safeSkip((int) attended, courseRecords.size());
            int recovery = calculator.recovery((int) attended, courseRecords.size());
            String action = safeSkip > 0 ? "Safe skip " + safeSkip
                    : recovery > 0 ? "Recover in " + recovery : "On track";
            SubjectCard card = new SubjectCard(course.getName(), percentage, (int) attended,
                    courseRecords.size(), health, action);
            card.onClick(event -> UI.getCurrent().navigate("mark", QueryParameters.of("course", courseId)));
            cards.add(card);
        }
        HorizontalLayout row = new HorizontalLayout(cards.toArray(com.vaadin.flow.component.Component[]::new));
        row.setWidthFull();
        row.getStyle().set("flex-wrap", "wrap");
        if (cards.isEmpty()) {
            row.add(new EmptyState(VaadinIcon.SEARCH,
                    query.isBlank() ? "No active subjects yet." : "No subjects match \"" + query + "\".",
                    null, null));
        }
        return ViewSupport.section("Your subjects", row);
    }

    private boolean matchesQuery(Course course) {
        if (query.isBlank()) {
            return true;
        }
        String needle = query.toLowerCase(Locale.ROOT);
        String name = course.getName() == null ? "" : course.getName().toLowerCase(Locale.ROOT);
        String code = course.getCode() == null ? "" : course.getCode().toLowerCase(Locale.ROOT);
        return name.contains(needle) || code.contains(needle);
    }

    private com.vaadin.flow.component.Component trendSection(List<AttendanceRecord> records) {
        Map<LocalDate, List<AttendanceRecord>> byDate = new TreeMap<>();
        for (AttendanceRecord record : records) {
            byDate.computeIfAbsent(record.getSessionDate(), key -> new ArrayList<>()).add(record);
        }
        Map<LocalDate, Double> trend = new LinkedHashMap<>();
        byDate.forEach((date, daily) -> trend.put(date, calculator.percentage(daily)));

        Map<AttendanceStatus, Integer> counts = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus status : AttendanceStatus.values()) {
            counts.put(status, 0);
        }
        records.forEach(record -> counts.merge(record.getStatus(), 1, Integer::sum));

        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.getStyle().set("flex-wrap", "wrap");
        row.add(ViewSupport.section("Attendance trend", new LineChart(trend)),
                ViewSupport.section("Status mix", new DonutChart(counts)));
        return row;
    }

    private com.vaadin.flow.component.Component alertSection(List<WarningService.CourseWarning> alertList) {
        if (alertList.isEmpty()) {
            return ViewSupport.section("Risk signals", new EmptyState(VaadinIcon.CHECK_CIRCLE,
                    "All courses are above the warning zone.", null, null));
        }
        Map<String, Double> chartData = new LinkedHashMap<>();
        for (WarningService.CourseWarning warning : alertList) {
            chartData.put(warning.courseName(), warning.percentage());
        }
        return ViewSupport.section("Risk signals", new BarChart(chartData),
                new com.vaadin.flow.component.html.Span(
                        "Lowest course first. Open a subject to see safe-skip and recovery guidance."));
    }

    private com.vaadin.flow.component.Component quickMarkSection(User user) {
        TextField code = new TextField("Six-digit code or QR token");
        code.setPlaceholder("Paste the code shown by your teacher");
        Runnable submit = () -> {
            try {
                attendance.markWithCodeOrToken(user.getId(), code.getValue(), Role.STUDENT);
                Notification.show("Attendance marked.", 3000, Notification.Position.BOTTOM_END);
                render();
            } catch (ValidationException | DuplicateAttendanceException | SessionExpiredException
                     | AttendanceLockedException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
            }
        };
        Button mark = new Button("Mark attendance", event -> submit.run());
        code.addKeyPressListener(Key.ENTER, event -> submit.run());
        mark.addClassName("primary");
        HorizontalLayout row = new HorizontalLayout(code, mark);
        row.setAlignItems(FlexComponent.Alignment.END);
        row.setWidthFull();
        return ViewSupport.section("Quick mark", row);
    }
}
