package com.university.attendance.ui.views;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.security.AuthContext;
import com.university.attendance.security.RoleAllowed;
import com.university.attendance.service.AdminService;
import com.university.attendance.ui.components.Badge;
import com.university.attendance.ui.components.ConfirmDialog;
import com.university.attendance.ui.layout.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Users and courses - Attendance")
@RoleAllowed(Role.ADMIN)
public class AdminUsersView extends Div implements BeforeEnterObserver {
    private final AdminService admin;
    private final AuthContext auth;
    private final TextField userSearch = new TextField("Search users");
    private final Grid<User> userGrid = ViewSupport.grid(new Grid<>(User.class, false));
    private final Grid<Course> courseGrid = ViewSupport.grid(new Grid<>(Course.class, false));
    private final Grid<User> enrolledGrid = ViewSupport.grid(new Grid<>(User.class, false));
    private final Select<User> teacher = new Select<>();
    private final Select<Course> enrollmentCourse = new Select<>();
    private final Select<User> student = new Select<>();

    public AdminUsersView(AdminService admin, AuthContext auth) {
        this.admin = admin;
        this.auth = auth;
        add(ViewSupport.page("Users and courses",
                "Create accounts, assign teachers to courses and control active access.",
                userPanel(), coursePanel(), enrollmentPanel()));
        setWidthFull();
        refreshAll();
    }

    private Component userPanel() {
        TextField username = new TextField("Username");
        TextField fullName = new TextField("Full name");
        TextField email = new TextField("Email");
        TextField extra = new TextField("Department or student code");
        Select<Role> role = new Select<>();
        role.setLabel("Role");
        role.setItems(Role.ADMIN, Role.TEACHER, Role.STUDENT);
        role.setValue(Role.STUDENT);
        Button create = new Button("Create account", event -> createUser(username, fullName, email, extra, role));
        create.addClassName("primary");

        userSearch.setPlaceholder("Name or username");
        userSearch.setClearButtonVisible(true);
        userSearch.addValueChangeListener(event -> refreshUsers());
        HorizontalLayout form = new HorizontalLayout(userSearch, username, fullName, email, extra, role, create);
        form.setAlignItems(FlexComponent.Alignment.END);
        form.setWidthFull();

        userGrid.addColumn(User::getFullName).setHeader("Name");
        userGrid.addColumn(User::getUsername).setHeader("Username");
        userGrid.addColumn(user -> ViewSupport.statusLabel(user.getRole().name())).setHeader("Role");
        userGrid.addColumn(User::getEmail).setHeader("Email");
        userGrid.addComponentColumn(user -> new Badge(user.isActive() ? "Active" : "Disabled",
                user.isActive() ? Badge.Tone.SAFE : Badge.Tone.MUTED)).setHeader("Status");
        userGrid.addComponentColumn(user -> new Button(
                user.isActive() ? "Disable" : "Enable", event -> {
            boolean activate = !user.isActive();
            run(() -> {
                admin.setUserActive(actorId(), user.getId(), activate);
                refreshAll();
                notify(activate ? "Account enabled." : "Account disabled.");
            });
        })).setHeader("Access");
        userGrid.addComponentColumn(user -> new Button("Reset password", event ->
                new ConfirmDialog("Reset password", "Issue a new temporary password for "
                        + user.getFullName() + "? They must change it at the next login.", () -> {
                    String password = runForPassword(() -> admin.resetPassword(actorId(), user.getId()));
                    if (password != null) {
                        showTemporaryPassword(user.getUsername(), password);
                    }
                }).open())).setHeader("Password");
        userGrid.addComponentColumn(user -> new HorizontalLayout(
                new Button("Edit", event -> openUserEditor(user)),
                new Button("Archive", event -> new ConfirmDialog("Archive account",
                        "Archive " + user.getFullName() + "? Their access and enrollments will be removed.",
                        () -> run(() -> {
                            admin.archiveUser(actorId(), user.getId());
                            refreshAll();
                            notify("Account archived.");
                        })).open()))).setHeader("Actions");
        userGrid.setHeight("360px");
        return ViewSupport.section("Accounts", form, userGrid);
    }

    private void createUser(TextField username, TextField fullName, TextField email,
                            TextField extra, Select<Role> role) {
        if (role.getValue() == null) {
            notify("Choose a role.");
            return;
        }
        String usernameValue = username.getValue();
        String password = runForPassword(() -> admin.createUser(actorId(), role.getValue(), usernameValue,
                fullName.getValue(), email.getValue(), extra.getValue()));
        if (password == null) {
            return;
        }
        username.clear();
        fullName.clear();
        email.clear();
        extra.clear();
        refreshAll();
        showTemporaryPassword(usernameValue, password);
    }

    private void openUserEditor(User user) {
        Dialog dialog = new Dialog("Edit account");
        TextField fullName = new TextField("Full name");
        fullName.setValue(user.getFullName() == null ? "" : user.getFullName());
        TextField email = new TextField("Email");
        email.setValue(user.getEmail() == null ? "" : user.getEmail());
        TextField extra = new TextField("Department or student code");
        if (user instanceof com.university.attendance.model.Teacher teacherUser) {
            extra.setValue(teacherUser.getDepartment() == null ? "" : teacherUser.getDepartment());
        } else if (user instanceof com.university.attendance.model.Student studentUser) {
            extra.setValue(studentUser.getStudentCode() == null ? "" : studentUser.getStudentCode());
        }
        extra.setEnabled(user.getRole() != Role.ADMIN);

        Button save = new Button("Save", event -> {
            if (run(() -> {
                admin.updateUser(actorId(), user.getId(), fullName.getValue(), email.getValue(), extra.getValue());
                refreshAll();
                notify("Account updated.");
            })) {
                dialog.close();
            }
        });
        save.addClassName("primary");
        Button cancel = new Button("Cancel", event -> dialog.close());
        HorizontalLayout fields = new HorizontalLayout(fullName, email, extra);
        fields.setAlignItems(FlexComponent.Alignment.END);
        dialog.add(fields);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private Component coursePanel() {
        TextField code = new TextField("Code");
        TextField name = new TextField("Name");
        IntegerField credits = new IntegerField("Credits");
        credits.setValue(3);
        teacher.setLabel("Teacher");
        Button create = new Button("Create course", event -> createCourse(code, name, credits));
        create.addClassName("primary");

        HorizontalLayout form = new HorizontalLayout(code, name, credits, teacher, create);
        form.setAlignItems(FlexComponent.Alignment.END);
        form.setWidthFull();

        courseGrid.addColumn(Course::getCode).setHeader("Code");
        courseGrid.addColumn(Course::getName).setHeader("Course");
        courseGrid.addColumn(course -> String.valueOf(course.getCredits())).setHeader("Credits");
        courseGrid.addColumn(course -> userName(course.getTeacherId())).setHeader("Teacher");
        courseGrid.addComponentColumn(course -> new Badge(course.isActive() ? "Active" : "Archived",
                course.isActive() ? Badge.Tone.SAFE : Badge.Tone.MUTED)).setHeader("Status");
        courseGrid.addComponentColumn(course -> new Button(
                course.isActive() ? "Archive" : "Activate", event -> {
            if (course.isActive()) {
                new ConfirmDialog("Archive course", "Archive " + course.displayName()
                        + "? It will no longer be available for attendance.", () -> run(() -> {
                    admin.setCourseActive(actorId(), course.getId(), false);
                    refreshAll();
                    notify("Course archived.");
                })).open();
            } else {
                run(() -> {
                    admin.setCourseActive(actorId(), course.getId(), true);
                    refreshAll();
                    notify("Course activated.");
                });
            }
        })).setHeader("Lifecycle");
        courseGrid.addComponentColumn(course -> new Button("Edit", event -> openCourseEditor(course)))
                .setHeader("Actions");
        courseGrid.setHeight("320px");
        return ViewSupport.section("Courses", form, courseGrid);
    }

    private void createCourse(TextField code, TextField name, IntegerField credits) {
        Integer value = credits.getValue();
        if (value == null) {
            notify("Credits is required.");
            return;
        }
        run(() -> {
            admin.createCourse(actorId(), code.getValue(), name.getValue(), value,
                    teacher.getValue() == null ? "" : teacher.getValue().getId());
            code.clear();
            name.clear();
            credits.setValue(3);
            refreshAll();
            notify("Course created.");
        });
    }

    private void openCourseEditor(Course course) {
        Dialog dialog = new Dialog("Edit course");
        TextField code = new TextField("Code");
        code.setValue(course.getCode() == null ? "" : course.getCode());
        TextField name = new TextField("Name");
        name.setValue(course.getName() == null ? "" : course.getName());
        IntegerField credits = new IntegerField("Credits");
        credits.setValue(course.getCredits());
        Select<User> dialogTeacher = new Select<>();
        dialogTeacher.setLabel("Teacher");
        refreshTeacherOptions(dialogTeacher, course.getTeacherId());

        Button save = new Button("Save", event -> {
            Integer value = credits.getValue();
            if (value == null) {
                notify("Credits is required.");
                return;
            }
            if (run(() -> {
                admin.updateCourse(actorId(), course.getId(), code.getValue(), name.getValue(), value,
                        dialogTeacher.getValue() == null ? "" : dialogTeacher.getValue().getId());
                refreshAll();
                notify("Course updated.");
            })) {
                dialog.close();
            }
        });
        save.addClassName("primary");
        Button cancel = new Button("Cancel", event -> dialog.close());
        HorizontalLayout fields = new HorizontalLayout(code, name, credits, dialogTeacher);
        fields.setAlignItems(FlexComponent.Alignment.END);
        dialog.add(fields);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private Component enrollmentPanel() {
        enrollmentCourse.setLabel("Course");
        student.setLabel("Student");
        Button add = new Button("Add enrollment", event -> addEnrollment());
        add.addClassName("primary");
        HorizontalLayout form = new HorizontalLayout(enrollmentCourse, student, add);
        form.setAlignItems(FlexComponent.Alignment.END);
        form.setWidthFull();

        enrolledGrid.addColumn(User::getFullName).setHeader("Student");
        enrolledGrid.addColumn(User::getUsername).setHeader("Username");
        enrolledGrid.addColumn(user -> ViewSupport.statusLabel(user.getRole().name())).setHeader("Role");
        enrolledGrid.addComponentColumn(user -> new Button("Remove", event -> {
            Course selectedCourse = enrollmentCourse.getValue();
            if (selectedCourse == null) {
                notify("Choose a course first.");
                return;
            }
            String courseId = selectedCourse.getId();
            new ConfirmDialog("Remove enrollment", "Remove " + user.getFullName() + " from "
                    + selectedCourse.displayName() + "?", () -> run(() -> {
                admin.unenroll(actorId(), user.getId(), courseId);
                refreshEnrolled();
                notify("Enrollment removed.");
            })).open();
        })).setHeader("Actions");
        enrolledGrid.setHeight("260px");
        enrollmentCourse.addValueChangeListener(event -> refreshEnrolled());
        return ViewSupport.section("Enrollments", form, enrolledGrid);
    }

    private void addEnrollment() {
        Course course = enrollmentCourse.getValue();
        User chosen = student.getValue();
        if (course == null) {
            notify("Choose a course first.");
            return;
        }
        if (chosen == null) {
            notify("Choose a student first.");
            return;
        }
        run(() -> {
            admin.enroll(actorId(), chosen.getId(), course.getId());
            refreshEnrolled();
            notify("Student enrolled.");
        });
    }

    private void refreshAll() {
        refreshUsers();
        refreshCourses();
        refreshTeacherOptions(teacher, null);
        refreshCourseOptions();
        refreshStudentOptions();
        refreshEnrolled();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var values = event.getLocation().getQueryParameters().getParameters().get("query");
        userSearch.setValue(values == null || values.isEmpty() ? "" : values.get(0));
    }

    private void refreshUsers() {
        String needle = userSearch.getValue() == null
                ? "" : userSearch.getValue().trim().toLowerCase(Locale.ROOT);
        userGrid.setItems(admin.allUsers().stream()
                .filter(user -> needle.isEmpty()
                        || text(user.getFullName()).contains(needle)
                        || text(user.getUsername()).contains(needle))
                .toList());
    }

    private void refreshCourses() {
        courseGrid.setItems(admin.allCourses());
    }

    private void refreshTeacherOptions(Select<User> selector, String preferredId) {
        String selected = selector.getValue() == null ? preferredId : selector.getValue().getId();
        List<User> teachers = admin.allUsers().stream()
                .filter(user -> user.getRole() == Role.TEACHER && user.isActive())
                .toList();
        selector.setItems(teachers);
        selector.setItemLabelGenerator(User::getFullName);
        if (selected != null) {
            teachers.stream().filter(user -> selected.equals(user.getId())).findFirst().ifPresent(selector::setValue);
        }
    }

    private void refreshStudentOptions() {
        String selected = student.getValue() == null ? null : student.getValue().getId();
        List<User> students = admin.allUsers().stream()
                .filter(user -> user.getRole() == Role.STUDENT && user.isActive())
                .toList();
        student.setItems(students);
        student.setItemLabelGenerator(user -> user.getFullName() + " (" + user.getUsername() + ")");
        if (selected != null) {
            students.stream().filter(user -> selected.equals(user.getId())).findFirst().ifPresent(student::setValue);
        }
    }

    private void refreshCourseOptions() {
        String selected = enrollmentCourse.getValue() == null ? null : enrollmentCourse.getValue().getId();
        List<Course> courses = admin.allCourses().stream().filter(Course::isActive).toList();
        enrollmentCourse.setItems(courses);
        enrollmentCourse.setItemLabelGenerator(Course::displayName);
        if (selected != null) {
            courses.stream().filter(course -> selected.equals(course.getId())).findFirst()
                    .ifPresent(enrollmentCourse::setValue);
        } else if (!courses.isEmpty()) {
            enrollmentCourse.setValue(courses.get(0));
        }
    }

    private void refreshEnrolled() {
        Course course = enrollmentCourse.getValue();
        if (course == null) {
            enrolledGrid.setItems(List.of());
            return;
        }
        Map<String, User> byId = admin.allUsers().stream()
                .collect(Collectors.toMap(User::getId, user -> user, (first, second) -> first));
        List<User> enrolled = admin.enrolledStudentIds(course.getId()).stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
        enrolledGrid.setItems(enrolled);
    }

    private String userName(String userId) {
        if (userId == null || userId.isBlank()) {
            return "Unassigned";
        }
        return admin.allUsers().stream()
                .filter(user -> userId.equals(user.getId()))
                .map(User::getFullName)
                .findFirst()
                .orElse("Unassigned");
    }

    private String actorId() throws ValidationException {
        User actor = auth.currentUser();
        if (actor == null) {
            throw new ValidationException("Your session has ended. Please sign in again.");
        }
        return actor.getId();
    }

    private boolean run(CheckedAction action) {
        try {
            action.execute();
            return true;
        } catch (ValidationException ex) {
            notify(ex.getMessage());
            return false;
        }
    }

    private String runForPassword(CheckedSupplier<String> action) {
        try {
            return action.execute();
        } catch (ValidationException ex) {
            notify(ex.getMessage());
            return null;
        }
    }

    private void showTemporaryPassword(String username, String password) {
        Dialog dialog = new Dialog("Temporary password");
        Span message = new Span("Give this one-time password to " + username
                + ". It will not be shown again and must be changed at the next login.");
        TextField value = new TextField("Password");
        value.setValue(password);
        value.setReadOnly(true);
        value.setWidthFull();
        Button done = new Button("Done", event -> dialog.close());
        done.addClassName("primary");
        dialog.add(message, value);
        dialog.getFooter().add(done);
        dialog.open();
    }

    private static String text(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static void notify(String message) {
        Notification.show(message, 4000, Notification.Position.BOTTOM_END);
    }

    @FunctionalInterface
    private interface CheckedAction {
        void execute() throws ValidationException;
    }

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T execute() throws ValidationException;
    }
}
