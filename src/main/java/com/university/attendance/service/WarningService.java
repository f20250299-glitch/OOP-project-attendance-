package com.university.attendance.service;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.Course;
import com.university.attendance.model.HealthStatus;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Builds low-attendance and at-risk lists for students and professors. */
@Service
public class WarningService {
    public record CourseWarning(String courseId, String courseName, double percentage,
                                HealthStatus health, int safeSkip, int recovery) {
    }

    public record Defaulter(String studentId, String studentName, String courseId,
                            String courseName, double percentage) {
    }

    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final AttendanceRecordRepository records;
    private final UserRepository users;
    private final CalculatorService calculator;
    private final SettingsService settings;

    public WarningService(EnrollmentRepository enrollments, CourseRepository courses,
                          AttendanceRecordRepository records, UserRepository users,
                          CalculatorService calculator, SettingsService settings) {
        this.enrollments = enrollments;
        this.courses = courses;
        this.records = records;
        this.users = users;
        this.calculator = calculator;
        this.settings = settings;
    }

    /** Returns warning cards for courses below or near the threshold. */
    public List<CourseWarning> studentWarnings(String studentId) {
        List<CourseWarning> result = new ArrayList<>();
        for (String courseId : enrollments.courseIdsFor(studentId)) {
            Course course = courses.findById(courseId).orElse(null);
            if (course == null || !course.isActive()) {
                continue;
            }
            List<AttendanceRecord> courseRecords = records.findByStudentAndCourse(studentId, courseId);
            double percentage = calculator.percentage(courseRecords);
            HealthStatus health = calculator.status(percentage);
            if (health != HealthStatus.SAFE) {
                long attended = calculator.attendedCount(courseRecords);
                result.add(new CourseWarning(courseId, course.displayName(), percentage, health,
                        calculator.safeSkip((int) attended, courseRecords.size()),
                        calculator.recovery((int) attended, courseRecords.size())));
            }
        }
        return result;
    }

    /** Returns defaulters across a professor's courses, worst first. */
    public List<Defaulter> professorDefaulters(String teacherId) {
        List<Defaulter> result = new ArrayList<>();
        for (Course course : courses.findByTeacher(teacherId)) {
            for (String studentId : enrollments.studentIdsFor(course.getId())) {
                List<AttendanceRecord> studentRecords =
                        records.findByStudentAndCourse(studentId, course.getId());
                double percentage = calculator.percentage(studentRecords);
                if (percentage < settings.thresholdPercent()) {
                    String name = users.findById(studentId).map(User::getFullName).orElse(studentId);
                    result.add(new Defaulter(studentId, name, course.getId(),
                            course.displayName(), percentage));
                }
            }
        }
        result.sort(Comparator.comparingDouble(Defaulter::percentage));
        return result;
    }
}
