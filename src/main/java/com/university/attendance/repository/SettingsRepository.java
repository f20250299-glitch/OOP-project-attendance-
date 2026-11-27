package com.university.attendance.repository;

import com.university.attendance.model.Setting;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** CSV repository for key/value settings. */
@Component
public class SettingsRepository extends CsvRepository<Setting> {
    public SettingsRepository(DataStore store) {
        super(store, CsvFile.SETTINGS);
    }

    /** Reads one setting value. */
    public Optional<String> value(String key) {
        return findById(key).map(Setting::getValue);
    }

    /** Writes one setting value. */
    public void setValue(String key, String value) {
        save(new Setting(key, value));
    }

    /** Writes several setting values in one atomic CSV update. */
    public void setValues(Map<String, String> values) {
        updateRows(current -> {
            values.forEach((key, value) -> {
                current.removeIf(row -> key.equals(row.get("key")));
                Map<String, String> row = new LinkedHashMap<>();
                row.put("key", key);
                row.put("value", value);
                current.add(row);
            });
            return current;
        });
    }

    @Override
    protected String idOf(Setting entity) {
        return entity.getKey();
    }

    @Override
    protected Map<String, String> toRow(Setting entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("key", entity.getKey());
        row.put("value", entity.getValue());
        return row;
    }

    @Override
    protected Setting fromRow(Map<String, String> row) {
        return new Setting(row.get("key"), row.get("value"));
    }
}
