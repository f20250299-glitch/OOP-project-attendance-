package com.university.attendance;

import com.university.attendance.repository.DataStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {
    private final DataStore store;

    public HealthController(DataStore store) {
        this.store = store;
    }

    @GetMapping("/actuator/health")
    public Map<String, String> health() {
        Map<String, String> result = new LinkedHashMap<>();
        boolean storageReady = store.files().stream().allMatch(file -> store.pathOf(file).toFile().isFile());
        result.put("status", storageReady ? "UP" : "DOWN");
        result.put("storage", storageReady ? "UP" : "DOWN");
        return result;
    }
}
