package com.university.attendance.ui.views;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.DuplicateAttendanceException;
import com.university.attendance.exception.SessionExpiredException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AttendanceService;
import com.university.attendance.service.SessionService;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.Theme;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

@Route(value = "mark", layout = MainLayout.class)
@PageTitle("Mark attendance - Attendance")
@RoleAllowed(Role.STUDENT)
public class MarkAttendanceView extends Div implements BeforeEnterObserver {
    private final AuthContext auth;
    private final AttendanceService attendance;
    private final SessionService sessions;
    private final CourseRepository courses;
    private final TextField input = new TextField("Six-digit code or QR token");
    private final Paragraph sessionInfo = new Paragraph();
    private String sessionId = "";

    public MarkAttendanceView(AuthContext auth, AttendanceService attendance,
                              SessionService sessions, CourseRepository courses) {
        this.auth = auth;
        this.attendance = attendance;
        this.sessions = sessions;
        this.courses = courses;

        input.setWidthFull();
        input.setPlaceholder("Paste the code or token shown by your teacher");
        input.addKeyPressListener(Key.ENTER, event -> mark());
        Button mark = new Button("Mark my attendance", event -> mark());
        mark.addClassName("primary");
        Button back = new Button("Back to dashboard", event -> UI.getCurrent().navigate("student/dashboard"));
        back.addClassName("tertiary");
        HorizontalLayout actions = new HorizontalLayout(mark, back);
        actions.setAlignItems(FlexComponent.Alignment.END);

        sessionInfo.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));
        Paragraph note = new Paragraph(
                "Scan the teacher's QR code with your device camera, then paste what it shows here. "
                        + "This app accepts pasted codes and tokens; it does not scan with an in-app camera. "
                        + "Tokens rotate every 30 seconds and the previous token stays valid for five seconds. "
                        + "Each student/course/date can be marked only once.");
        note.getStyle().set("color", Theme.color(UI.getCurrent(), Theme.Color.MUTED));

        Div card = new Div();
        card.getStyle().set("background", Theme.color(UI.getCurrent(), Theme.Color.CARD));
        card.getStyle().set("border", "1px solid " + Theme.color(UI.getCurrent(), Theme.Color.BORDER));
        card.getStyle().set("border-radius", Theme.RADIUS_CARD);
        card.getStyle().set("padding", Theme.SPACE_3);
        card.getStyle().set("max-width", "560px");
        card.getStyle().set("display", "flex");
        card.getStyle().set("flex-direction", "column");
        card.getStyle().set("gap", Theme.SPACE_2);
        card.add(ViewSupport.section("Enter a live code", input, sessionInfo, actions), note);
        add(ViewSupport.page("Mark today's class", "Your mark is written once and cannot be duplicated.", card));
        setWidthFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Map<String, List<String>> params = event.getLocation().getQueryParameters().getParameters();
        sessionId = first(params.get("session"));
        String token = first(params.get("token"));
        if (!token.isBlank()) {
            input.setValue(token);
        }
        if (!sessionId.isBlank()) {
            sessions.findByIdAndCodeOrToken(sessionId, token).ifPresentOrElse(session -> {
                String courseName = courses.findById(session.getCourseId())
                        .map(Course::displayName).orElse("your course");
                sessionInfo.setText("QR link for " + courseName + ". Paste the current code or token to mark.");
            }, () -> {
                input.clear();
                sessionInfo.setText(
                        "This QR token is no longer active. Ask your teacher for the current code and paste it below.");
            });
        } else {
            String courseId = first(params.get("course"));
            if (!courseId.isBlank()) {
                courses.findById(courseId).ifPresent(course ->
                        sessionInfo.setText("Marking attendance for " + course.displayName() + "."));
            }
        }
        input.focus();
    }

    private void mark() {
        User user = auth.currentUser();
        if (user == null) {
            UI.getCurrent().navigate("login");
            return;
        }
        try {
            if (sessionId.isBlank()) {
                attendance.markWithCodeOrToken(user.getId(), input.getValue(), Role.STUDENT);
            } else {
                attendance.markWithCodeOrToken(user.getId(), input.getValue(), Role.STUDENT, sessionId);
            }
            Notification.show("Attendance marked successfully.", 3000, Notification.Position.BOTTOM_END);
            UI.getCurrent().navigate("student/dashboard");
        } catch (ValidationException | DuplicateAttendanceException | SessionExpiredException
                 | AttendanceLockedException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }

    private static String first(List<String> values) {
        return values == null || values.isEmpty() ? "" : values.get(0);
    }
}
