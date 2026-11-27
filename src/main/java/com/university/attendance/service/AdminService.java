package com.university.attendance.service;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Admin;
import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.Student;
import com.university.attendance.model.Teacher;
import com.university.attendance.model.User;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.PasswordUtil;
import com.university.attendance.util.UserFactory;
import com.university.attendance.util.Validator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminService {
    private final UserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AuditRepository audit;
    private final SettingsService settings;
    private final AppEnvironment environment;

    public AdminService(UserRepository users, CourseRepository courses, EnrollmentRepository enrollments,
                        AuditRepository audit, SettingsService settings, AppEnvironment environment) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.audit = audit;
        this.settings = settings;
        this.environment = environment;
    }

    public String createUser(String actorId, Role role, String username, String fullName,
                             String email, String extra) throws ValidationException {
        String cleanUsername = Validator.username(username);
        if (users.findByUsername(cleanUsername).isPresent()) {
            throw new ValidationException("That username is already in use.");
        }
        String temporaryPassword = PasswordUtil.temporaryPassword();
        User user = UserFactory.create(role, "user-" + UUID.randomUUID(), cleanUsername,
                PasswordUtil.hash(temporaryPassword),
                Validator.requireText(fullName, "Full name"), Validator.email(email),
                true, true, extra == null ? "" : extra.trim());
        users.save(user);
        writeAudit(actorId, "USER_CREATE", "user", user.getId(), "", role.name(), user.getUsername());
        return temporaryPassword;
    }

    public void updateUser(String actorId, String userId, String fullName, String email, String extra)
            throws ValidationException {
        User user = users.findById(userId).orElseThrow(() -> new ValidationException("Account not found."));
        String oldValue = user.getFullName();
        user.setFullName(Validator.requireText(fullName, "Full name"));
        user.setEmail(Validator.email(email));
        applyExtra(user, extra);
        users.save(user);
        writeAudit(actorId, "USER_UPDATE", "user", user.getId(), oldValue, user.getFullName(), "Account edited");
    }

    public void setUserActive(String actorId, String userId, boolean active) throws ValidationException {
        User user = users.findById(userId).orElseThrow(() -> new ValidationException("Account not found."));
        if (!active && user.getRole() == Role.ADMIN) {
            long activeAdmins = users.findAll().stream()
                    .filter(account -> account.getRole() == Role.ADMIN && account.isActive()).count();
            if (activeAdmins <= 1) {
                throw new ValidationException("At least one administrator must stay active.");
            }
        }
        user.setActive(active);
        users.save(user);
        writeAudit(actorId, active ? "USER_ENABLE" : "USER_DISABLE", "user", user.getId(),
                String.valueOf(!active), String.valueOf(active), "Access changed");
    }

    public String resetPassword(String actorId, String userId) throws ValidationException {
        User user = users.findById(userId).orElseThrow(() -> new ValidationException("Account not found."));
        String temporaryPassword = PasswordUtil.temporaryPassword();
        user.setPasswordHash(PasswordUtil.hash(temporaryPassword));
        user.setMustChangePassword(true);
        users.save(user);
        writeAudit(actorId, "USER_PASSWORD_RESET", "user", user.getId(), "", "",
                "Temporary password issued; change required at next login");
        return temporaryPassword;
    }

    public void archiveUser(String actorId, String userId) throws ValidationException {
        User user = users.findById(userId).orElseThrow(() -> new ValidationException("Account not found."));
        if (user.getRole() == Role.ADMIN) {
            throw new ValidationException("Administrators cannot be archived.");
        }
        user.setActive(false);
        users.save(user);
        if (user.getRole() == Role.STUDENT) {
            enrollments.deleteStudent(userId);
        } else {
            courses.findByTeacher(userId).forEach(course -> {
                course.setTeacherId("");
                courses.save(course);
            });
        }
        writeAudit(actorId, "USER_ARCHIVE", "user", userId, "Active", "Archived", "Account archived");
    }

    public Course createCourse(String actorId, String code, String name, Integer credits, String teacherId)
            throws ValidationException {
        String cleanCode = Validator.requireText(code, "Course code").toUpperCase();
        if (courses.findByCode(cleanCode).isPresent()) {
            throw new ValidationException("That course code already exists.");
        }
        int value = credits == null ? 3 : credits;
        if (value < 1 || value > 12) {
            throw new ValidationException("Credits must be between 1 and 12.");
        }
        Course course = new Course("course-" + UUID.randomUUID(), cleanCode,
                Validator.requireText(name, "Course name"), value,
                teacherId == null ? "" : teacherId, true);
        courses.save(course);
        writeAudit(actorId, "COURSE_CREATE", "course", course.getId(), "", course.getCode(), "Course created");
        return course;
    }

    public void updateCourse(String actorId, String courseId, String code, String name,
                             Integer credits, String teacherId) throws ValidationException {
        Course course = courses.findById(courseId).orElseThrow(() -> new ValidationException("Course not found."));
        int value = credits == null ? course.getCredits() : credits;
        if (value < 1 || value > 12) {
            throw new ValidationException("Credits must be between 1 and 12.");
        }
        String cleanCode = Validator.requireText(code, "Course code").toUpperCase();
        Course duplicate = courses.findByCode(cleanCode).orElse(null);
        if (duplicate != null && !duplicate.getId().equals(courseId)) {
            throw new ValidationException("That course code already exists.");
        }
        String oldValue = course.displayName();
        course.setCode(cleanCode);
        course.setName(Validator.requireText(name, "Course name"));
        course.setCredits(value);
        course.setTeacherId(teacherId == null ? "" : teacherId);
        courses.save(course);
        writeAudit(actorId, "COURSE_UPDATE", "course", course.getId(), oldValue, course.displayName(), "Course edited");
    }

    public void setCourseActive(String actorId, String courseId, boolean active) throws ValidationException {
        Course course = courses.findById(courseId).orElseThrow(() -> new ValidationException("Course not found."));
        course.setActive(active);
        courses.save(course);
        writeAudit(actorId, active ? "COURSE_ACTIVATE" : "COURSE_ARCHIVE", "course", course.getId(),
                String.valueOf(!active), String.valueOf(active), "Lifecycle changed");
    }

    public void enroll(String actorId, String studentId, String courseId) throws ValidationException {
        requireStudent(studentId);
        requireCourse(courseId, true);
        if (enrollments.findPair(studentId, courseId).isPresent()) {
            throw new ValidationException("Student is already enrolled in this course.");
        }
        enrollments.save(new com.university.attendance.model.Enrollment(studentId, courseId));
        writeAudit(actorId, "ENROLL", "enrollment", EnrollmentRepository.key(studentId, courseId),
                "", " enrolled", "Enrollment added");
    }

    public void unenroll(String actorId, String studentId, String courseId) throws ValidationException {
        requireStudent(studentId);
        requireCourse(courseId, false);
        if (enrollments.findPair(studentId, courseId).isEmpty()) {
            throw new ValidationException("Student is not enrolled in this course.");
        }
        enrollments.deletePair(studentId, courseId);
        writeAudit(actorId, "UNENROLL", "enrollment", EnrollmentRepository.key(studentId, courseId),
                " enrolled", "", "Enrollment removed");
    }

    public void updateSettings(String actorId, Map<String, String> values) throws ValidationException {
        settings.updateAll(values);
        values.forEach((key, value) ->
                writeAudit(actorId, "SETTING_UPDATE", "setting", key, "", value, "Policy updated"));
    }

    public List<User> allUsers() {
        return users.findAll();
    }

    public List<Course> allCourses() {
        return courses.findAll();
    }

    public List<String> enrolledStudentIds(String courseId) {
        return enrollments.studentIdsFor(courseId);
    }

    private User requireStudent(String studentId) throws ValidationException {
        User student = users.findById(studentId)
                .orElseThrow(() -> new ValidationException("Student account not found."));
        if (student.getRole() != Role.STUDENT || !student.isActive()) {
            throw new ValidationException("Choose an active student account.");
        }
        return student;
    }

    private Course requireCourse(String courseId, boolean activeOnly) throws ValidationException {
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new ValidationException("Course not found."));
        if (activeOnly && !course.isActive()) {
            throw new ValidationException("Archived courses cannot accept new enrollments.");
        }
        return course;
    }

    private void applyExtra(User user, String extra) {
        String value = extra == null ? "" : extra.trim();
        if (user instanceof Student student) {
            student.setStudentCode(value);
        } else if (user instanceof Teacher teacher) {
            teacher.setDepartment(value);
        } else if (user instanceof Admin) {
            return;
        }
    }

    private void writeAudit(String actorId, String action, String entity, String entityId,
                            String oldValue, String newValue, String reason) {
        audit.save(new AuditEntry("audit-" + UUID.randomUUID(), actorId, action, entity,
                entityId, oldValue, newValue, reason, environment.now()));
    }
}
