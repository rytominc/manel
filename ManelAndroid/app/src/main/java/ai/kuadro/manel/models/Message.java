package ai.kuadro.manel.models;

/**
 * Local message model for chat UI
 */
public class Message {
    
    private String content;
    private boolean isFromUser;
    private long timestamp;
    private boolean isError;
    
    public Message() {}
    
    public Message(String content, boolean isFromUser, long timestamp) {
        this.content = content;
        this.isFromUser = isFromUser;
        this.timestamp = timestamp;
        this.isError = false;
    }
    
    public Message(String content, boolean isFromUser, long timestamp, boolean isError) {
        this.content = content;
        this.isFromUser = isFromUser;
        this.timestamp = timestamp;
        this.isError = isError;
    }
    
    // Getters and Setters
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public boolean isFromUser() {
        return isFromUser;
    }
    
    public void setFromUser(boolean fromUser) {
        isFromUser = fromUser;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean isError() {
        return isError;
    }
    
    public void setError(boolean error) {
        isError = error;
    }
    
    /**
     * Get formatted time string
     */
    public String getFormattedTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(\"HH:mm\", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }
}