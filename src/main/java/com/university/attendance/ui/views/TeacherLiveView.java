package com.university.attendance.ui.views;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.SessionService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.components.ConfirmDialog;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.AppLogger;
import com.university.attendance.util.QRGenerator;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Route(value = "teacher/live", layout = MainLayout.class)
@PageTitle("Live QR - Attendance")
@RoleAllowed(Role.TEACHER)
public class TeacherLiveView extends Div {
    private final String actorId;
    private final CourseRepository courses;
    private final AttendanceSessionRepository sessions;
    private final SessionService sessionService;
    private final AppEnvironment environment;
    private final Select<Course> courseSelect = new Select<>();
    private final IntegerField duration = new IntegerField("Duration (minutes)");
    private final Image qr = new Image();
    private final Span code = new Span("------");
    private final Span countdown = new Span("--s");
    private final Span counts = new Span("0 of 0 marked");
    private final Button start = new Button("Start session");
    private final Button replace = new Button("Replace session");
    private final Button stop = new Button("Stop session");
    private final UI ui = UI.getCurrent();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "attendance-qr-refresh");
        thread.setDaemon(true);
        return thread;
    });
    private String currentSessionId;
    private String renderedToken;

    public TeacherLiveView(AuthContext auth, CourseRepository courses,
                           AttendanceSessionRepository sessions, SessionService sessionService,
                           AppEnvironment environment) {
        User user = auth.currentUser();
        this.actorId = user.getId();
        this.courses = courses;
        this.sessions = sessions;
        this.sessionService = sessionService;
        this.environment = environment;

        List<Course> owned = courses.findByTeacher(actorId);
        courseSelect.setLabel("Course");
        courseSelect.setItems(owned);
        courseSelect.setItemLabelGenerator(Course::displayName);
        if (!owned.isEmpty()) {
            courseSelect.setValue(owned.get(0));
        }
        duration.setValue(30);
        duration.setMin(1);
        duration.setMax(120);

        start.addClassName("primary");
        start.addClickListener(event -> startSession());
        replace.addClassName("tertiary");
        replace.addClickListener(event -> startSession());
        stop.addClickListener(event -> stopSession());
        stop.setEnabled(false);
        replace.setEnabled(false);

        HorizontalLayout controls = new HorizontalLayout(courseSelect, duration, start, replace, stop);
        controls.setAlignItems(FlexComponent.Alignment.END);
        controls.setWidthFull();

        qr.setWidth("260px");
        qr.setHeight("260px");
        qr.getStyle().set("object-fit", "contain");
        qr.setAlt("Live attendance QR code");
        qr.setVisible(false);

        code.getStyle().set("font", "600 34px/1.2 " + Theme.FONT_STACK);
        code.getStyle().set("letter-spacing", "6px");
        code.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.PRIMARY));
        countdown.getStyle().set("font", Theme.CAPTION);
        countdown.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        counts.getStyle().set("font", Theme.BODY);
        counts.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));

        Div display = new Div();
        display.getStyle().set("display", "flex");
        display.getStyle().set("align-items", "center");
        display.getStyle().set("gap", Theme.SPACE_3);
        display.getStyle().set("flex-wrap", "wrap");
        display.add(qr, new Div(code, countdown, counts,
                new Badge("Rotating token", Badge.Tone.PRIMARY)));

        add(ViewSupport.page("Run a live attendance session",
                "The QR token rotates every 30 seconds. Students can also enter the six-digit code.",
                ViewSupport.section("Session controls", controls),
                ViewSupport.section("Live QR", display)));
        setWidthFull();

        restoreActiveSession(user.getId());
        scheduler.scheduleAtFixedRate(this::refreshSafely, 1, 1, TimeUnit.SECONDS);
        addDetachListener(event -> scheduler.shutdownNow());
    }

    private void restoreActiveSession(String teacherId) {
        sessions.findActive().stream()
                .filter(session -> teacherId.equals(session.getCreatedBy()))
                .findFirst()
                .ifPresent(session -> currentSessionId = session.getId());
        refresh();
    }

    private void startSession() {
        if (courseSelect.getValue() == null) {
            Notification.show("Choose a course first.", 3000, Notification.Position.BOTTOM_END);
            return;
        }
        String activeId = currentSessionId;
        if (activeId != null) {
            new ConfirmDialog("Replace active session",
                    "Starting a new session will stop the current one. Continue?",
                    () -> replaceSession(activeId)).open();
            return;
        }
        launchSession();
    }

    private void replaceSession(String activeId) {
        try {
            sessionService.stop(activeId, actorId, Role.TEACHER);
        } catch (ValidationException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
            return;
        }
        currentSessionId = null;
        launchSession();
    }

    private void launchSession() {
        try {
            AttendanceSession session = sessionService.startSession(actorId,
                    courseSelect.getValue().getId(), duration.getValue() == null ? 30 : duration.getValue());
            currentSessionId = session.getId();
            refresh();
            Notification.show("Session started. Show the QR code to your class.", 3000,
                    Notification.Position.BOTTOM_END);
        } catch (ValidationException ex) {
            refresh();
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }

    private void stopSession() {
        if (currentSessionId != null) {
            String sessionId = currentSessionId;
            try {
                sessionService.stop(sessionId, actorId, Role.TEACHER);
            } catch (ValidationException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
                return;
            }
            currentSessionId = null;
            refresh();
            Notification.show("Session stopped.", 3000, Notification.Position.BOTTOM_END);
        }
    }

    private void refreshSafely() {
        if (ui == null || !ui.isAttached()) {
            return;
        }
        try {
            ui.access(() -> {
                try {
                    refresh();
                } catch (RuntimeException ex) {
                    AppLogger.warn("Live QR refresh failed: " + ex.getMessage());
                }
            });
        } catch (RuntimeException ex) {
            AppLogger.warn("Live QR refresh tick skipped: " + ex.getMessage());
        }
    }

    private void refresh() {
        AttendanceSession session = currentSessionId == null
                ? null : sessions.findById(currentSessionId).orElse(null);
        if (session == null || !session.isActive() || session.isExpired(environment.now())) {
            currentSessionId = null;
            renderedToken = null;
            qr.setVisible(false);
            code.setText("------");
            countdown.setText("--s");
            counts.setText("No active session");
            start.setEnabled(true);
            replace.setEnabled(false);
            stop.setEnabled(false);
            return;
        }
        String token = session.getCurrentToken();
        if (!Objects.equals(token, renderedToken)) {
            qr.setSrc(QRGenerator.dataUri(sessionService.qrUrl(session), 260));
            renderedToken = token;
        }
        qr.setVisible(true);
        code.setText(session.getCode());
        countdown.setText(sessionService.secondsToRotation(session) + "s to next token");
        counts.setText(sessionService.markedCount(session) + " of "
                + sessionService.enrolledCount(session.getCourseId()) + " marked");
        start.setEnabled(false);
        replace.setEnabled(true);
        stop.setEnabled(true);
    }
}
