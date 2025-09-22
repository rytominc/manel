package ai.kuadro.manel.models;

import com.google.gson.annotations.SerializedName;

/**
 * Chat message request model for MANEL API
 */
public class ChatMessage {
    
    @SerializedName(\"content\")
    private String content;
    
    @SerializedName(\"session_id\")
    private String sessionId;
    
    @SerializedName(\"project_path\")
    private String projectPath;
    
    public ChatMessage() {}
    
    public ChatMessage(String content, String sessionId, String projectPath) {
        this.content = content;
        this.sessionId = sessionId;
        this.projectPath = projectPath;
    }
    
    // Getters and Setters
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public String getProjectPath() {
        return projectPath;
    }
    
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }
}