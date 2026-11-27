package com.university.attendance.ui.views;

import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.SessionService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Route(value = "calendar", layout = MainLayout.class)
@PageTitle("Session calendar - Attendance")
@RoleAllowed({Role.ADMIN, Role.TEACHER, Role.STUDENT})
public class CalendarView extends Div {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final AttendanceSessionRepository sessions;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final SessionService sessionService;
    private final AppEnvironment environment;
    private final String actorId;
    private final Role role;

    private final DatePicker date = new DatePicker("Date");
    private final Grid<AttendanceSession> grid = ViewSupport.grid(new Grid<>(AttendanceSession.class, false));

    public CalendarView(AuthContext auth, AttendanceSessionRepository sessions, CourseRepository courses,
                        EnrollmentRepository enrollments, SessionService sessionService,
                        AppEnvironment environment) {
        this.sessions = sessions;
        this.courses = courses;
        this.enrollments = enrollments;
        this.sessionService = sessionService;
        this.environment = environment;
        User current = auth.currentUser();
        this.actorId = current.getId();
        this.role = current.getRole();

        date.setClearButtonVisible(true);
        date.addValueChangeListener(event -> reload());

        grid.addColumn(session -> courseName(session.getCourseId())).setHeader("Course").setFlexGrow(2);
        grid.addColumn(AttendanceSession::getSessionDate).setHeader("Date");
        grid.addColumn(this::timeRange).setHeader("Time");
        grid.addComponentColumn(this::statusBadge).setHeader("Status");
        grid.addColumn(session -> sessionService.markedCount(session)
                + " / " + sessionService.enrolledCount(session.getCourseId())).setHeader("Marked / enrolled");
        grid.setHeight("520px");

        HorizontalLayout filters = new HorizontalLayout(date);
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.setWidthFull();
        add(ViewSupport.page("Session calendar",
                role == Role.STUDENT
                        ? "Live and past QR sessions for courses you are enrolled in."
                        : role == Role.TEACHER
                                ? "Live and past QR sessions for courses you teach."
                                : "Live and past QR sessions across campus.",
                ViewSupport.section("Filters", filters),
                ViewSupport.section("Sessions", grid)));
        setWidthFull();
        reload();
    }

    private Badge statusBadge(AttendanceSession session) {
        boolean expired = environment.now().isAfter(session.getExpiresAt());
        if (!session.isActive()) {
            return new Badge("Closed", Badge.Tone.MUTED);
        }
        return expired
                ? new Badge("Expired", Badge.Tone.WARNING)
                : new Badge("Active", Badge.Tone.SAFE);
    }

    private String timeRange(AttendanceSession session) {
        if (session.getStartsAt() == null || session.getExpiresAt() == null) {
            return "";
        }
        return TIME.withZone(environment.zoneId()).format(session.getStartsAt())
                + " - " + TIME.withZone(environment.zoneId()).format(session.getExpiresAt());
    }

    private void reload() {
        LocalDate selectedDate = date.getValue();
        Set<String> allowedCourseIds = scopedCourseIds();
        List<AttendanceSession> visible = sessions.findAll().stream()
                .filter(session -> role == Role.ADMIN || allowedCourseIds.contains(session.getCourseId()))
                .filter(session -> selectedDate == null || selectedDate.equals(session.getSessionDate()))
                .sorted(Comparator.comparing(AttendanceSession::getSessionDate)
                        .thenComparing(AttendanceSession::getStartsAt).reversed())
                .toList();
        grid.setItems(visible);
    }

    private Set<String> scopedCourseIds() {
        Set<String> ids = new HashSet<>();
        if (role == Role.TEACHER) {
            for (Course course : courses.findAll()) {
                if (actorId.equals(course.getTeacherId())) {
                    ids.add(course.getId());
                }
            }
        } else if (role == Role.STUDENT) {
            ids.addAll(enrollments.courseIdsFor(actorId));
        }
        return ids;
    }

    private String courseName(String courseId) {
        return courses.findById(courseId).map(Course::displayName).orElse(courseId);
    }
}
