package ai.kuadro.manel.models;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

/**
 * Chat response model from MANEL API
 */
public class ChatResponse {
    
    @SerializedName(\"response\")
    private String response;
    
    @SerializedName(\"session_id\")
    private String sessionId;
    
    @SerializedName(\"metadata\")
    private Map<String, String> metadata;
    
    public ChatResponse() {}
    
    public ChatResponse(String response, String sessionId, Map<String, String> metadata) {
        this.response = response;
        this.sessionId = sessionId;
        this.metadata = metadata;
    }
    
    // Getters and Setters
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public Map<String, String> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }
}