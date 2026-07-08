package cn.study_room.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SystemConfigService {

    private final Map<String, Object> config = new ConcurrentHashMap<>();

    public SystemConfigService() {
        config.put("signCodeIntervalMinutes", 180);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, T defaultValue) {
        return (T) config.getOrDefault(key, defaultValue);
    }

    public void set(String key, Object value) {
        config.put(key, value);
    }
}
