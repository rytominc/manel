package ai.kuadro.manel.models;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sync event model for real-time synchronization between devices
 */
public class SyncEvent {
    
    private String id;
    private String type;
    private String deviceId;
    private long timestamp;
    private Map<String, String> data;
    
    public SyncEvent() {
        this.id = UUID.randomUUID().toString();
        this.data = new HashMap<>();
    }
    
    public SyncEvent(String type, String deviceId, long timestamp) {
        this();
        this.type = type;
        this.deviceId = deviceId;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public Map<String, String> getData() {
        return data;
    }
    
    public void setData(Map<String, String> data) {
        this.data = data;
    }
    
    /**
     * Helper method to add data
     */
    public void addData(String key, String value) {
        if (data == null) {
            data = new HashMap<>();
        }
        data.put(key, value);
    }
    
    /**
     * Helper method to get data value
     */
    public String getDataValue(String key) {
        return data != null ? data.get(key) : null;
    }
    
    /**
     * Check if this is a user presence event
     */
    public boolean isPresenceEvent() {
        return "user_presence".equals(type);
    }
    
    /**
     * Check if this is a message event
     */
    public boolean isMessageEvent() {
        return "message_added".equals(type);
    }
    
    /**
     * Check if this is a session event
     */
    public boolean isSessionEvent() {
        return "session_updated".equals(type);
    }
    
    /**
     * Check if this is a project event
     */
    public boolean isProjectEvent() {
        return "project_changed".equals(type);
    }
    
    @Override
    public String toString() {
        return "SyncEvent{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", timestamp=" + timestamp +
                ", data=" + data +
                '}';
    }
}