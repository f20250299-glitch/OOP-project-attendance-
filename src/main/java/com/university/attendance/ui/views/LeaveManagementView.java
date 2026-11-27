package com.university.attendance.ui.views;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Course;
import com.university.attendance.model.LeaveRecord;
import com.university.attendance.model.LeaveType;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AttendanceService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.layout.MainLayout;
import com.university.attendance.util.AppEnvironment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Route(value = "leaves", layout = MainLayout.class)
@PageTitle("Leave management - Attendance")
@RoleAllowed({Role.ADMIN, Role.TEACHER, Role.STUDENT})
public class LeaveManagementView extends Div implements BeforeEnterObserver {
    private final AuthContext auth;
    private final AttendanceService attendance;
    private final CourseRepository courses;
    private final UserRepository users;
    private final EnrollmentRepository enrollments;
    private final User currentUser;
    private final String actorId;
    private final Role role;
    private final List<User> studentItems;

    private final Select<User> student = new Select<>();
    private final Select<Course> course = new Select<>();
    private final DatePicker from = new DatePicker("From");
    private final DatePicker to = new DatePicker("To");
    private final Select<LeaveType> type = new Select<>();
    private final TextArea reason = new TextArea("Reason");
    private final Grid<LeaveRecord> grid = ViewSupport.grid(new Grid<>(LeaveRecord.class, false));

    public LeaveManagementView(AuthContext auth, AttendanceService attendance, CourseRepository courses,
                               UserRepository users, EnrollmentRepository enrollments,
                               AppEnvironment environment) {
        this.auth = auth;
        this.attendance = attendance;
        this.courses = courses;
        this.users = users;
        this.enrollments = enrollments;
        this.currentUser = auth.currentUser();
        this.actorId = currentUser.getId();
        this.role = currentUser.getRole();

        this.studentItems = users.findAll().stream()
                .filter(user -> user.getRole() == Role.STUDENT)
                .toList();
        student.setLabel("Student");
        student.setItems(studentItems);
        student.setItemLabelGenerator(user -> user.getFullName() + " (" + user.getUsername() + ")");
        student.setVisible(role != Role.STUDENT);
        if (role != Role.STUDENT && !studentItems.isEmpty()) {
            student.setValue(studentItems.get(0));
        }
        student.addValueChangeListener(event -> {
            refreshCourses();
            reloadLeaves();
        });

        course.setLabel("Course");
        course.setEmptySelectionAllowed(true);
        course.setEmptySelectionCaption("Choose a course");
        course.setItemLabelGenerator(Course::displayName);

        from.setValue(environment.today());
        to.setValue(environment.today());
        type.setLabel("Leave type");
        type.setItems(LeaveType.values());
        type.setItemLabelGenerator(LeaveType::displayName);
        type.setValue(LeaveType.EXCUSED);
        reason.setWidthFull();
        reason.setRequiredIndicatorVisible(true);

        Button apply = new Button("Apply leave", event -> applyLeave());
        apply.addClassName("primary");
        HorizontalLayout fields = new HorizontalLayout(student, course, from, to, type, apply);
        fields.setAlignItems(FlexComponent.Alignment.END);
        fields.setWidthFull();

        grid.addColumn(leave -> userName(leave.getStudentId())).setHeader("Student").setFlexGrow(2);
        grid.addColumn(leave -> courseName(leave.getCourseId())).setHeader("Course");
        grid.addColumn(LeaveRecord::getStartDate).setHeader("From");
        grid.addColumn(LeaveRecord::getEndDate).setHeader("To");
        grid.addComponentColumn(leave -> new Badge(
                leave.getLeaveType() == null ? "" : leave.getLeaveType().displayName(), Badge.Tone.INFO))
                .setHeader("Type");
        grid.addColumn(leave -> leave.getReason() == null ? "" : leave.getReason())
                .setHeader("Reason").setFlexGrow(2);
        grid.addComponentColumn(leave -> role == Role.STUDENT ? new Span("") : cancelButton(leave))
                .setHeader("Action");
        grid.setHeight("420px");

        add(ViewSupport.page("Leave management",
                role == Role.STUDENT
                        ? "Apply for an authorised absence in a course you are enrolled in."
                        : "Apply for a student, review recorded leave and cancel it when needed.",
                ViewSupport.section("New leave", fields, reason),
                ViewSupport.section("Recorded leave", grid)));
        setWidthFull();
        refreshCourses();
        reloadLeaves();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("student").ifPresent(id -> {
            if (role != Role.STUDENT) {
                User preselected = studentItems.stream()
                        .filter(user -> user.getId().equals(id))
                        .findFirst()
                        .orElse(null);
                if (preselected != null) {
                    student.setValue(preselected);
                }
            }
        });
        reloadLeaves();
    }

    private Button cancelButton(LeaveRecord leave) {
        Button cancel = new Button("Cancel", event -> cancelLeave(leave));
        cancel.addClassName("tertiary");
        return cancel;
    }

    private void applyLeave() {
        User selectedStudent = role == Role.STUDENT ? currentUser : student.getValue();
        Course selectedCourse = course.getValue();
        if (selectedStudent == null) {
            Notification.show("Choose a student first.", 3000, Notification.Position.BOTTOM_END);
            return;
        }
        if (selectedCourse == null || from.getValue() == null || to.getValue() == null
                || type.getValue() == null) {
            Notification.show("Choose a course, date range and leave type.", 3000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        if (to.getValue().isBefore(from.getValue())) {
            Notification.show("End date must not be before start date.", 3000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        if (!enrollments.isEnrolled(selectedStudent.getId(), selectedCourse.getId())) {
            Notification.show("Student is not enrolled in this course.", 3000,
                    Notification.Position.BOTTOM_END);
            return;
        }
        try {
            applyLeave(selectedStudent, selectedCourse, role);
            leaveApplied();
        } catch (ValidationException | AttendanceLockedException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }

    private void applyLeave(User selectedStudent, Course selectedCourse, Role serviceRole)
            throws ValidationException, AttendanceLockedException {
        attendance.applyLeave(actorId, selectedStudent.getId(), selectedCourse.getId(),
                from.getValue(), to.getValue(), type.getValue(), reason.getValue(), serviceRole);
    }

    private void leaveApplied() {
        reason.clear();
        reloadLeaves();
        Notification.show("Leave recorded.", 3000, Notification.Position.BOTTOM_END);
    }

    private void cancelLeave(LeaveRecord leave) {
        try {
            attendance.cancelLeave(actorId, leave.getId(), role);
            reloadLeaves();
            Notification.show("Leave cancelled.", 3000, Notification.Position.BOTTOM_END);
        } catch (ValidationException | AttendanceLockedException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_END);
        }
    }

    private void refreshCourses() {
        List<Course> options = courseOptions();
        course.setItems(options);
        Course current = course.getValue();
        if (current != null) {
            Course matching = options.stream()
                    .filter(option -> option.getId().equals(current.getId()))
                    .findFirst()
                    .orElse(null);
            if (matching != null) {
                course.setValue(matching);
                return;
            }
        }
        course.setValue(options.isEmpty() ? null : options.get(0));
    }

    private List<Course> courseOptions() {
        List<Course> manageable = manageableCourses();
        User selectedStudent = role == Role.STUDENT ? currentUser : student.getValue();
        if (selectedStudent == null) {
            return manageable;
        }
        Set<String> enrolled = new HashSet<>(enrollments.courseIdsFor(selectedStudent.getId()));
        return manageable.stream()
                .filter(option -> enrolled.contains(option.getId()))
                .toList();
    }

    private List<Course> manageableCourses() {
        if (role == Role.STUDENT) {
            Set<String> enrolled = new HashSet<>(enrollments.courseIdsFor(actorId));
            return courses.findAll().stream()
                    .filter(option -> enrolled.contains(option.getId()))
                    .toList();
        }
        if (role == Role.TEACHER) {
            return courses.findAll().stream()
                    .filter(option -> actorId.equals(option.getTeacherId()))
                    .toList();
        }
        return courses.findAll();
    }

    private void reloadLeaves() {
        Set<String> managedCourseIds = new HashSet<>();
        if (role == Role.TEACHER) {
            for (Course option : courses.findAll()) {
                if (actorId.equals(option.getTeacherId())) {
                    managedCourseIds.add(option.getId());
                }
            }
        }
        List<LeaveRecord> visible = attendance.allLeaves().stream()
                .filter(leave -> switch (role) {
                    case STUDENT -> actorId.equals(leave.getStudentId());
                    case TEACHER -> managedCourseIds.contains(leave.getCourseId());
                    case ADMIN -> true;
                })
                .sorted(Comparator.comparing(LeaveRecord::getEndDate).reversed())
                .toList();
        grid.setItems(visible);
    }

    private String userName(String userId) {
        return users.findById(userId).map(User::getFullName).orElse(userId);
    }

    private String courseName(String courseId) {
        return courses.findById(courseId).map(Course::displayName).orElse(courseId);
    }
}
