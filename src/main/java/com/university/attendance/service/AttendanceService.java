package com.university.attendance.service;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.exception.DuplicateAttendanceException;
import com.university.attendance.exception.SessionExpiredException;
import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Course;
import com.university.attendance.model.LeaveRecord;
import com.university.attendance.model.LeaveType;
import com.university.attendance.model.Role;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.LeaveRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.Validator;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AttendanceService {
    private final AttendanceRecordRepository records;
    private final AttendanceSessionRepository sessions;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AuditRepository audit;
    private final LeaveRepository leaves;
    private final SessionService sessionService;
    private final SettingsService settings;
    private final AppEnvironment environment;

    public AttendanceService(AttendanceRecordRepository records, AttendanceSessionRepository sessions,
                             CourseRepository courses, EnrollmentRepository enrollments, AuditRepository audit,
                             LeaveRepository leaves, SessionService sessionService, SettingsService settings,
                             AppEnvironment environment) {
        this.records = records;
        this.sessions = sessions;
        this.courses = courses;
        this.enrollments = enrollments;
        this.audit = audit;
        this.leaves = leaves;
        this.sessionService = sessionService;
        this.settings = settings;
        this.environment = environment;
    }

    public AttendanceRecord markWithCodeOrToken(String studentId, String input, Role role)
            throws DuplicateAttendanceException, SessionExpiredException, ValidationException, AttendanceLockedException {
        return markWithCodeOrToken(studentId, input, role, null);
    }

    public AttendanceRecord markWithCodeOrToken(String studentId, String input, Role role, String sessionId)
            throws DuplicateAttendanceException, SessionExpiredException, ValidationException, AttendanceLockedException {
        if (role != Role.STUDENT) {
            throw new ValidationException("Only students can mark attendance.");
        }
        AttendanceSession session = (sessionId == null || sessionId.isBlank()
                ? sessionService.findByCodeOrToken(input)
                : sessionService.findByIdAndCodeOrToken(sessionId, input))
                .orElseThrow(() -> new ValidationException("That code or token is not active."));
        return markInSession(studentId, session, role, input.trim());
    }

    public AttendanceRecord markInSession(String studentId, AttendanceSession session, Role role)
            throws DuplicateAttendanceException, SessionExpiredException, ValidationException, AttendanceLockedException {
        return markInSession(studentId, session, role, null);
    }

    public AttendanceRecord markInSession(String studentId, AttendanceSession session, Role role,
                                          String credential)
            throws DuplicateAttendanceException, SessionExpiredException, ValidationException, AttendanceLockedException {
        if (role != Role.STUDENT) {
            throw new ValidationException("Only students can mark attendance.");
        }
        if (!sessionService.isStillValid(session, credential, environment.now())) {
            throw new SessionExpiredException("This session is no longer active.");
        }
        if (session.isExpired(environment.now())) {
            throw new SessionExpiredException("This session has expired.");
        }
        if (!enrollments.isEnrolled(studentId, session.getCourseId())) {
            throw new ValidationException("You are not enrolled in this course.");
        }
        assertEditable(session.getSessionDate(), role);
        AttendanceRecord record = new AttendanceRecord(
                "record-" + UUID.randomUUID(), studentId, session.getCourseId(),
                session.getSessionDate(), AttendanceStatus.PRESENT, studentId,
                environment.now(), "QR", "");
        if (!records.saveIfAbsent(record)) {
            throw new DuplicateAttendanceException("Attendance was already marked for this date.");
        }
        writeAudit(studentId, "MARK_QR", "attendance", record.getId(), "", record.getStatus().name(), "Live session");
        return record;
    }

    public void saveRollCall(String actorId, String courseId, LocalDate date,
                             Map<String, AttendanceStatus> marks, Role role)
            throws AttendanceLockedException, ValidationException {
        assertEditable(date, role);
        assertCanManageCourse(actorId, courseId, role);
        List<AttendanceRecord> changed = new ArrayList<>();
        for (Map.Entry<String, AttendanceStatus> entry : marks.entrySet()) {
            String studentId = entry.getKey();
            if (entry.getValue() == null) {
                continue;
            }
            if (!enrollments.isEnrolled(studentId, courseId)) {
                throw new ValidationException("A selected student is not enrolled in this course.");
            }
            changed.add(new AttendanceRecord("record-" + UUID.randomUUID(), studentId, courseId, date,
                    entry.getValue(), actorId, environment.now(), "MANUAL", ""));
        }
        List<AttendanceRecord> previous = records.upsertAll(changed);
        for (int i = 0; i < changed.size(); i++) {
            AttendanceRecord old = previous.get(i);
            String recordId = old == null ? changed.get(i).getId() : old.getId();
            String oldValue = old == null || old.getStatus() == null ? "" : old.getStatus().name();
            writeAudit(actorId, "ROLL_CALL", "attendance", recordId, oldValue,
                    changed.get(i).getStatus().name(), "Keyboard roll call");
        }
    }

    public void markAllPresent(String actorId, String courseId, LocalDate date, Role role)
            throws AttendanceLockedException, ValidationException {
        assertCanManageCourse(actorId, courseId, role);
        Map<String, AttendanceStatus> allPresent = new java.util.LinkedHashMap<>();
        enrollments.studentIdsFor(courseId).forEach(id -> allPresent.put(id, AttendanceStatus.PRESENT));
        if (allPresent.isEmpty()) {
            throw new ValidationException("No students are enrolled in this course.");
        }
        saveRollCall(actorId, courseId, date, allPresent, role);
    }

    public void editRecord(String actorId, String recordId, AttendanceStatus status, String reason, Role role)
            throws AttendanceLockedException, ValidationException {
        AttendanceRecord record = records.findById(recordId)
                .orElseThrow(() -> new ValidationException("Record not found."));
        assertEditable(record.getSessionDate(), role);
        assertCanManageCourse(actorId, record.getCourseId(), role);
        String cleanReason = Validator.requireText(reason, "Reason");
        if (status == null) {
            throw new ValidationException("Choose a status.");
        }
        String oldValue = record.getStatus() == null ? "" : record.getStatus().name();
        record.setStatus(status);
        record.setMarkedBy(actorId);
        record.setMarkedAt(environment.now());
        record.setSource(role == Role.ADMIN ? "ADMIN_EDIT" : "TEACHER_EDIT");
        record.setReason(cleanReason);
        records.save(record);
        writeAudit(actorId, "EDIT", "attendance", record.getId(), oldValue, status.name(), cleanReason);
    }

    public void applyLeave(String actorId, String studentId, String courseId, LocalDate from,
                            LocalDate to, LeaveType type, String reason, Role role)
            throws ValidationException, AttendanceLockedException {
        if (role == Role.STUDENT) {
            if (!actorId.equals(studentId)) {
                throw new ValidationException("Students can only request leave for themselves.");
            }
        } else {
            assertCanManageCourse(actorId, courseId, role);
        }
        String cleanReason = Validator.requireText(reason, "Reason");
        if (to.isBefore(from)) {
            throw new ValidationException("End date must not be before start date.");
        }
        if (to.isAfter(from.plusDays(89))) {
            throw new ValidationException("Leave cannot span more than 90 days.");
        }
        if (!enrollments.isEnrolled(studentId, courseId)) {
            throw new ValidationException("Student is not enrolled in this course.");
        }
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            assertEditable(cursor, role);
            cursor = cursor.plusDays(1);
        }
        LeaveRecord leave = new LeaveRecord("leave-" + UUID.randomUUID(), studentId, courseId,
                from, to, type, cleanReason, actorId);
        List<String> createdIds = new ArrayList<>();
        cursor = from;
        while (!cursor.isAfter(to)) {
            LocalDate date = cursor;
            if (records.findByUnique(studentId, courseId, date).isEmpty()) {
                AttendanceRecord record = new AttendanceRecord("record-" + UUID.randomUUID(), studentId,
                        courseId, date, AttendanceStatus.EXCUSED, actorId,
                        environment.now(), "LEAVE", cleanReason);
                if (records.saveIfAbsent(record)) {
                    createdIds.add(record.getId());
                    writeAudit(actorId, "LEAVE", "attendance", record.getId(), "",
                            AttendanceStatus.EXCUSED.name(), type.displayName() + ": " + cleanReason);
                }
            }
            cursor = cursor.plusDays(1);
        }
        leave.setAttendanceRecordIds(String.join(",", createdIds));
        leaves.save(leave);
    }

    public void cancelLeave(String actorId, String leaveId, Role role)
            throws ValidationException, AttendanceLockedException {
        LeaveRecord leave = leaves.findById(leaveId)
                .orElseThrow(() -> new ValidationException("Leave record not found."));
        if (role == Role.STUDENT) {
            if (!actorId.equals(leave.getStudentId())) {
                throw new ValidationException("Students can only cancel their own leave.");
            }
        } else {
            assertCanManageCourse(actorId, leave.getCourseId(), role);
        }
        LocalDate cursor = leave.getStartDate();
        while (!cursor.isAfter(leave.getEndDate())) {
            assertEditable(cursor, role);
            cursor = cursor.plusDays(1);
        }
        List<AttendanceRecord> created = records.findByIds(parseIds(leave.getAttendanceRecordIds()));
        if (created.isEmpty()) {
            created = records.findByRange(leave.getStartDate(), leave.getEndDate()).stream()
                    .filter(record -> leave.getStudentId().equals(record.getStudentId()))
                    .filter(record -> leave.getCourseId().equals(record.getCourseId()))
                    .filter(record -> "LEAVE".equals(record.getSource()))
                    .filter(record -> leave.getReason().equals(record.getReason()))
                    .toList();
        }
        records.deleteByIds(created.stream().map(AttendanceRecord::getId).toList());
        created.forEach(record -> writeAudit(actorId, "LEAVE_CANCEL", "attendance", record.getId(),
                AttendanceStatus.EXCUSED.name(), "", "Leave cancelled"));
        leaves.deleteById(leaveId);
    }

    private static List<String> parseIds(String stored) {
        if (stored == null || stored.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(stored.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    public List<AttendanceRecord> recordsForStudent(String studentId) {
        return records.findByStudent(studentId);
    }

    public List<AttendanceRecord> recordsForCourseAndDate(String courseId, LocalDate date) {
        return records.findByCourseAndDate(courseId, date);
    }

    public List<LeaveRecord> leavesForStudent(String studentId) {
        return leaves.findByStudent(studentId);
    }

    public List<LeaveRecord> allLeaves() {
        return leaves.findAll();
    }

    private void assertEditable(LocalDate date, Role role) throws AttendanceLockedException {
        LockRule.assertEditable(date, settings.lockDays(), environment.today(), role);
    }

    private void assertCanManageCourse(String actorId, String courseId, Role role) throws ValidationException {
        if (role == Role.ADMIN) {
            return;
        }
        String teacherId = courses.findById(courseId).map(Course::getTeacherId).orElse("");
        if (!actorId.equals(teacherId)) {
            throw new ValidationException("You do not manage this course.");
        }
    }

    private void writeAudit(String actorId, String action, String entity, String entityId,
                            String oldValue, String newValue, String reason) {
        audit.save(new AuditEntry("audit-" + UUID.randomUUID(), actorId, action, entity,
                entityId, oldValue, newValue, reason, environment.now()));
    }
}
