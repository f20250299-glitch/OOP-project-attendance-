package com.university.attendance.service;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.Course;
import com.university.attendance.model.User;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.BackupService;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.LeaveRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.CsvExporter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Generates browser-downloadable CSV reports and full data backups. */
@Service
public class ReportService implements Exportable, Reportable {
    private static final List<String> STUDENT_HEADERS =
            List.of("id", "username", "fullName", "email", "studentCode");
    private static final List<String> ATTENDANCE_HEADERS =
            List.of("Student", "Course", "Date", "Status", "Source");

    private final UserRepository users;
    private final CourseRepository courses;
    private final AttendanceRecordRepository records;
    private final CalculatorService calculator;
    private final SettingsService settings;
    private final BackupService backups;
    private final AuditRepository audit;
    private final LeaveRepository leaves;
    private final AttendanceSessionRepository sessions;
    private final EnrollmentRepository enrollments;

    public ReportService(UserRepository users, CourseRepository courses, AttendanceRecordRepository records,
                         CalculatorService calculator, SettingsService settings, BackupService backups,
                         AuditRepository audit, LeaveRepository leaves, AttendanceSessionRepository sessions,
                         EnrollmentRepository enrollments) {
        this.users = users;
        this.courses = courses;
        this.records = records;
        this.calculator = calculator;
        this.settings = settings;
        this.backups = backups;
        this.audit = audit;
        this.leaves = leaves;
        this.sessions = sessions;
        this.enrollments = enrollments;
    }

    @Override
    public List<String> columnHeaders() {
        return ATTENDANCE_HEADERS;
    }

    @Override
    public String toCsv() {
        List<List<String>> rows = records.findAll().stream()
                .map(record -> List.of(
                        CsvExporter.cell(record.getStudentId()),
                        CsvExporter.cell(courses.findById(record.getCourseId())
                                .map(Course::getCode).orElse(record.getCourseId())),
                        dateText(record.getSessionDate()),
                        CsvExporter.cell(record.getStatus() == null ? "" : record.getStatus().name()),
                        CsvExporter.cell(record.getSource())))
                .toList();
        return CsvExporter.toCsv(ATTENDANCE_HEADERS, rows);
    }

    /** Exports all student accounts. */
    public String studentsCsv() {
        List<List<String>> rows = users.findAll().stream()
                .filter(user -> user.getRole() == com.university.attendance.model.Role.STUDENT)
                .map(user -> List.of(CsvExporter.cell(user.getId()), CsvExporter.cell(user.getUsername()),
                        CsvExporter.cell(user.getFullName()), CsvExporter.cell(user.getEmail()),
                        CsvExporter.cell(((com.university.attendance.model.Student) user).getStudentCode())))
                .toList();
        return CsvExporter.toCsv(STUDENT_HEADERS, rows);
    }

    /** Exports all teacher accounts. */
    public String teachersCsv() {
        List<List<String>> rows = users.findAll().stream()
                .filter(user -> user.getRole() == com.university.attendance.model.Role.TEACHER)
                .map(user -> List.of(CsvExporter.cell(user.getId()), CsvExporter.cell(user.getUsername()),
                        CsvExporter.cell(user.getFullName()), CsvExporter.cell(user.getEmail()),
                        CsvExporter.cell(((com.university.attendance.model.Teacher) user).getDepartment())))
                .toList();
        return CsvExporter.toCsv(List.of("id", "username", "fullName", "email", "department"), rows);
    }

    /** Exports attendance for one course inside a date range. */
    public String courseAttendanceCsv(String courseId, LocalDate from, LocalDate to) {
        List<List<String>> rows = new ArrayList<>();
        for (AttendanceRecord record : records.findByRange(from, to)) {
            if (!courseId.equals(record.getCourseId())) {
                continue;
            }
            rows.add(List.of(CsvExporter.cell(record.getStudentId()),
                    CsvExporter.cell(courses.findById(courseId)
                            .map(Course::getCode).orElse(courseId)),
                    record.getSessionDate().toString(), record.getStatus().name(),
                    CsvExporter.cell(record.getSource())));
        }
        return CsvExporter.toCsv(ATTENDANCE_HEADERS, rows);
    }

    /** Exports students below threshold using only records in the selected range. */
    public String defaultersCsv(LocalDate from, LocalDate to) {
        List<List<String>> rows = new ArrayList<>();
        List<AttendanceRecord> ranged = records.findByRange(from, to);
        for (Course course : courses.findAll()) {
            for (User user : users.findAll()) {
                if (user.getRole() != com.university.attendance.model.Role.STUDENT) {
                    continue;
                }
                if (!enrollments.isEnrolled(user.getId(), course.getId())) {
                    continue;
                }
                List<AttendanceRecord> subset = ranged.stream()
                        .filter(record -> user.getId().equals(record.getStudentId()))
                        .filter(record -> course.getId().equals(record.getCourseId()))
                        .toList();
                if (subset.isEmpty()) {
                    continue;
                }
                double percentage = calculator.percentage(subset);
                if (percentage < settings.thresholdPercent()) {
                    rows.add(List.of(CsvExporter.cell(user.getFullName()),
                            CsvExporter.cell(course.getCode()),
                            String.format(Locale.US, "%.1f", percentage)));
                }
            }
        }
        return CsvExporter.toCsv(List.of("student", "course", "percentage"), rows);
    }

    public String auditCsv() {
        List<List<String>> rows = audit.findRecentFirst().stream()
                .map(entry -> List.of(
                        CsvExporter.cell(entry.getId()),
                        CsvExporter.cell(entry.getActorId()),
                        CsvExporter.cell(entry.getAction()),
                        CsvExporter.cell(entry.getEntity()),
                        CsvExporter.cell(entry.getEntityId()),
                        CsvExporter.cell(entry.getOldValue()),
                        CsvExporter.cell(entry.getNewValue()),
                        CsvExporter.cell(entry.getReason()),
                        timeText(entry.getTimestamp())))
                .toList();
        return CsvExporter.toCsv(
                List.of("id", "actorId", "action", "entity", "entityId", "oldValue", "newValue",
                        "reason", "timestamp"), rows);
    }

    public String leavesCsv() {
        List<List<String>> rows = leaves.findAll().stream()
                .map(leave -> List.of(
                        CsvExporter.cell(leave.getId()),
                        CsvExporter.cell(leave.getStudentId()),
                        CsvExporter.cell(leave.getCourseId()),
                        dateText(leave.getStartDate()),
                        dateText(leave.getEndDate()),
                        CsvExporter.cell(leave.getLeaveType() == null ? "" : leave.getLeaveType().name()),
                        CsvExporter.cell(leave.getReason()),
                        CsvExporter.cell(leave.getCreatedBy())))
                .toList();
        return CsvExporter.toCsv(
                List.of("id", "studentId", "courseId", "startDate", "endDate", "leaveType",
                        "reason", "createdBy"), rows);
    }

    public String sessionsCsv() {
        List<List<String>> rows = sessions.findAll().stream()
                .map(session -> {
                    long marked = records.findByCourseAndDate(session.getCourseId(), session.getSessionDate())
                            .stream()
                            .filter(record -> "QR".equals(record.getSource()))
                            .filter(record -> !record.getMarkedAt().isBefore(session.getStartsAt()))
                            .filter(record -> !record.getMarkedAt().isAfter(session.getExpiresAt()))
                            .count();
                    int enrolled = enrollments.studentIdsFor(session.getCourseId()).size();
                    return List.of(
                            CsvExporter.cell(session.getId()),
                            CsvExporter.cell(session.getCourseId()),
                            dateText(session.getSessionDate()),
                            timeText(session.getStartsAt()),
                            timeText(session.getExpiresAt()),
                            CsvExporter.cell(session.getCode()),
                            CsvExporter.cell(session.getCreatedBy()),
                            String.valueOf(session.isActive()),
                            String.valueOf(marked),
                            String.valueOf(enrolled));
                })
                .toList();
        return CsvExporter.toCsv(
                List.of("id", "courseId", "sessionDate", "startsAt", "expiresAt", "code",
                        "createdBy", "active", "marked", "enrolled"), rows);
    }

    public String studentCsv(String studentId, LocalDate from, LocalDate to) {
        List<List<String>> rows = records.findByRange(from, to).stream()
                .filter(record -> studentId.equals(record.getStudentId()))
                .map(record -> List.of(
                        CsvExporter.cell(record.getStudentId()),
                        CsvExporter.cell(courses.findById(record.getCourseId())
                                .map(Course::getCode).orElse(record.getCourseId())),
                        dateText(record.getSessionDate()),
                        CsvExporter.cell(record.getStatus() == null ? "" : record.getStatus().name()),
                        CsvExporter.cell(record.getSource())))
                .toList();
        return CsvExporter.toCsv(ATTENDANCE_HEADERS, rows);
    }

    /** Creates a zip archive of every CSV file. */
    public byte[] fullBackupZip() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        backups.createZip(output);
        return output.toByteArray();
    }

    private static String dateText(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private static String timeText(Instant value) {
        return value == null ? "" : value.toString();
    }
}
