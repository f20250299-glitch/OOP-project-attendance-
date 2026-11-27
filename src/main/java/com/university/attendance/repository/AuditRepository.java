package com.university.attendance.repository;

import com.university.attendance.model.AuditEntry;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** CSV repository for the attendance audit trail. */
@Component
public class AuditRepository extends CsvRepository<AuditEntry> {
    public AuditRepository(DataStore store) {
        super(store, CsvFile.AUDIT);
    }

    /** Returns audit entries newest first. */
    public List<AuditEntry> findRecentFirst() {
        return findAll().stream()
                .sorted(Comparator.comparing(AuditEntry::getTimestamp).reversed())
                .toList();
    }

    @Override
    protected String idOf(AuditEntry entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(AuditEntry entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("actorId", entity.getActorId());
        row.put("action", entity.getAction());
        row.put("entity", entity.getEntity());
        row.put("entityId", entity.getEntityId());
        row.put("oldValue", valueOrEmpty(entity.getOldValue()));
        row.put("newValue", valueOrEmpty(entity.getNewValue()));
        row.put("reason", valueOrEmpty(entity.getReason()));
        row.put("timestamp", String.valueOf(entity.getTimestamp().toEpochMilli()));
        return row;
    }

    @Override
    protected AuditEntry fromRow(Map<String, String> row) {
        return new AuditEntry(row.get("id"), row.get("actorId"), row.get("action"), row.get("entity"),
                row.get("entityId"), row.get("oldValue"), row.get("newValue"), row.get("reason"),
                Instant.ofEpochMilli(Long.parseLong(row.get("timestamp"))));
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
