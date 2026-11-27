package com.university.attendance.repository;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Enrollment;
import com.university.attendance.model.Role;
import com.university.attendance.model.Setting;
import com.university.attendance.model.Student;
import com.university.attendance.model.Teacher;
import com.university.attendance.model.User;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.AppLogger;
import com.university.attendance.util.PasswordUtil;
import com.university.attendance.util.UserFactory;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Seeds a realistic demo dataset on the first run only. */
@Component
public class DataSeeder {
    private final DataStore store;
    private final UserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository attendance;
    private final SettingsRepository settings;
    private final AppEnvironment environment;

    public DataSeeder(DataStore store, UserRepository users, CourseRepository courses,
                      EnrollmentRepository enrollments, AttendanceSessionRepository sessions,
                      AttendanceRecordRepository attendance, SettingsRepository settings,
                      AppEnvironment environment) {
        this.store = store;
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.sessions = sessions;
        this.attendance = attendance;
        this.settings = settings;
        this.environment = environment;
    }

    /** Creates settings, accounts, courses, enrollments and four weeks of attendance. */
    public void seedIfEmpty() {
        if (!store.isFresh()) {
            return;
        }
        seedSettings();
        List<User> allUsers = seedUsers();
        List<Course> allCourses = seedCourses();
        List<Enrollment> allEnrollments = seedEnrollments(allUsers, allCourses);
        seedSessionsAndAttendance(allUsers, allCourses);
        String warning = "Default demo accounts are active (admin/admin123, teacher1/teacher123, "
                + "student1/student123). Change these passwords before production use.";
        System.out.println("WARNING: " + warning);
        AppLogger.warn(warning);
    }

    private void seedSettings() {
        settings.saveAll(List.of(
                new Setting("thresholdPercent", "75"),
                new Setting("lockDays", "14"),
                new Setting("lateCounts", "true"),
                new Setting("excusedCounts", "true")));
    }

    private List<User> seedUsers() {
        List<User> result = new ArrayList<>();
        result.add(UserFactory.create(Role.ADMIN, "user-admin", "admin",
                PasswordUtil.hash("admin123"), "Campus Administrator", "admin@university.edu", true, true, ""));
        String[] teacherNames = {"Dr. Sara Ahmed", "Prof. Khalid Hassan", "Dr. Meera Nair"};
        for (int i = 0; i < teacherNames.length; i++) {
            result.add(UserFactory.create(Role.TEACHER, "user-teacher-" + (i + 1),
                    "teacher" + (i + 1), PasswordUtil.hash("teacher123"), teacherNames[i],
                    "teacher" + (i + 1) + "@university.edu", true, false, "Computer Science"));
        }
        String[] studentNames = {
                "Aisha Khan", "Omar Farouk", "Lina Haddad", "Reza Ali", "Maya Singh",
                "Noor Hassan", "Yousef Saleh", "Hana Ismail", "Karan Mehta", "Fatima Zahra",
                "Dina Samir", "Arjun Rao", "Sara Mahmoud", "Bilal Ahmed", "Nadia Hassan"
        };
        for (int i = 0; i < studentNames.length; i++) {
            result.add(UserFactory.create(Role.STUDENT, "user-student-" + (i + 1),
                    "student" + (i + 1), PasswordUtil.hash("student123"), studentNames[i],
                    "student" + (i + 1) + "@university.edu", true, false, "STU-" + (1001 + i)));
        }
        users.saveAll(result);
        return result;
    }

    private List<Course> seedCourses() {
        String[][] data = {
                {"CS201", "Data Structures", "3", "user-teacher-1"},
                {"CS213", "Object Oriented Programming", "3", "user-teacher-2"},
                {"CS221", "Database Systems", "3", "user-teacher-3"},
                {"CS231", "Operating Systems", "4", "user-teacher-1"},
                {"CS241", "Computer Networks", "4", "user-teacher-2"}
        };
        List<Course> result = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            result.add(new Course("course-" + (i + 1), data[i][0], data[i][1],
                    Integer.parseInt(data[i][2]), data[i][3], true));
        }
        courses.saveAll(result);
        return result;
    }

    private List<Enrollment> seedEnrollments(List<User> allUsers, List<Course> allCourses) {
        List<Enrollment> result = new ArrayList<>();
        for (User user : allUsers) {
            if (user instanceof Student student) {
                for (Course course : allCourses) {
                    result.add(new Enrollment(student.getId(), course.getId()));
                }
            }
        }
        enrollments.saveAll(result);
        return result;
    }

    private void seedSessionsAndAttendance(List<User> allUsers, List<Course> allCourses) {
        List<Student> students = allUsers.stream().filter(Student.class::isInstance)
                .map(Student.class::cast).toList();
        List<LocalDate> dates = weekdays();
        List<AttendanceSession> sessionRows = new ArrayList<>();
        List<AttendanceRecord> recordRows = new ArrayList<>();

        for (int courseIndex = 0; courseIndex < allCourses.size(); courseIndex++) {
            Course course = allCourses.get(courseIndex);
            for (int dayIndex = 0; dayIndex < dates.size(); dayIndex++) {
                LocalDate date = dates.get(dayIndex);
                String sessionId = "session-" + (courseIndex + 1) + "-" + date;
                Instant start = date.atStartOfDay(environment.zoneId()).toInstant();
                Instant end = date.atTime(23, 59).atZone(environment.zoneId()).toInstant();
                String token = UUID.randomUUID().toString().replace("-", "");
                String code = String.format("%06d", (courseIndex * 1000 + dayIndex * 37 + 12345) % 1000000);
                sessionRows.add(new AttendanceSession(sessionId, course.getId(), date, start, end,
                        token, null, start, code, course.getTeacherId(), false));

                for (int studentIndex = 0; studentIndex < students.size(); studentIndex++) {
                    Student student = students.get(studentIndex);
                    AttendanceStatus status = seededStatus(studentIndex, courseIndex, dayIndex);
                    recordRows.add(new AttendanceRecord(
                            "record-" + studentIndex + "-" + courseIndex + "-" + date,
                            student.getId(), course.getId(), date, status, "seed", start, "SEED", ""));
                }
            }
        }
        sessions.saveAll(sessionRows);
        attendance.saveAll(recordRows);
    }

    private AttendanceStatus seededStatus(int studentIndex, int courseIndex, int dayIndex) {
        int value = Math.abs(studentIndex * 17 + courseIndex * 29 + dayIndex * 11) % 100;
        if (studentIndex < 3) {
            return value < 48 ? AttendanceStatus.ABSENT : AttendanceStatus.PRESENT;
        }
        if (studentIndex < 5) {
            return value < 24 ? AttendanceStatus.ABSENT : AttendanceStatus.PRESENT;
        }
        if (value < 10) {
            return AttendanceStatus.ABSENT;
        }
        if (value < 17) {
            return AttendanceStatus.LATE;
        }
        if (value < 21) {
            return AttendanceStatus.EXCUSED;
        }
        return AttendanceStatus.PRESENT;
    }

    private List<LocalDate> weekdays() {
        LocalDate cursor = environment.today().minusDays(28);
        LocalDate today = environment.today();
        List<LocalDate> result = new ArrayList<>();
        while (!cursor.isAfter(today)) {
            DayOfWeek day = cursor.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                result.add(cursor);
            }
            cursor = cursor.plusDays(1);
        }
        return result;
    }
}
