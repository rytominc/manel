package ai.kuadro.manel.sync;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.gson.Gson;
import okhttp3.*;
import java.util.concurrent.TimeUnit;
import ai.kuadro.manel.models.SyncEvent;
import ai.kuadro.manel.utils.NetworkUtils;

/**
 * MANEL Sync Manager for Android
 * Real-time synchronization with iOS and other Android devices
 */
public class SyncManager {
    
    public static final String ACTION_SYNC_EVENT = "ai.kuadro.manel.SYNC_EVENT";
    public static final String ACTION_MESSAGE_RECEIVED = "ai.kuadro.manel.MESSAGE_RECEIVED";
    public static final String ACTION_PRESENCE_CHANGED = "ai.kuadro.manel.PRESENCE_CHANGED";
    public static final String ACTION_PROJECT_CHANGED = "ai.kuadro.manel.PROJECT_CHANGED";
    
    public static final String EXTRA_SYNC_EVENT = "sync_event";
    public static final String EXTRA_MESSAGE_DATA = "message_data";
    public static final String EXTRA_PRESENCE_DATA = "presence_data";
    public static final String EXTRA_PROJECT_PATH = "project_path";
    
    private static SyncManager instance;
    private Context context;
    private OkHttpClient client;
    private WebSocket webSocket;
    private Gson gson;
    private String deviceId;
    private String syncEndpoint;
    private boolean isConnected = false;
    private Handler mainHandler;
    private LocalBroadcastManager broadcastManager;
    
    private SyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new Gson();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.broadcastManager = LocalBroadcastManager.getInstance(context);
        this.deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        this.syncEndpoint = "ws://10.0.2.2:8001/sync"; // Android emulator localhost
        
        setupHttpClient();
    }
    
    public static synchronized SyncManager getInstance(Context context) {
        if (instance == null) {
            instance = new SyncManager(context);
        }
        return instance;
    }
    
    private void setupHttpClient() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    // MARK: - WebSocket Connection
    
    public void connect() {
        if (isConnected || !NetworkUtils.isNetworkAvailable(context)) {
            return;
        }
        
        Request request = new Request.Builder()
                .url(syncEndpoint)
                .addHeader("Client-Platform", "android")
                .addHeader("Device-ID", deviceId)
                .build();
        
        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                mainHandler.post(() -> {
                    isConnected = true;
                    sendPresence();
                });
            }
            
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                handleWebSocketMessage(text);
            }
            
            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                mainHandler.post(() -> {
                    isConnected = false;
                    // Reconnect after delay
                    mainHandler.postDelayed(() -> connect(), 5000);
                });
            }
            
            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                mainHandler.post(() -> {
                    isConnected = false;
                });
            }
        });
    }
    
    public void disconnect() {
        if (webSocket != null) {
            webSocket.close(1000, "Client disconnect");
            webSocket = null;
        }
        isConnected = false;
    }
    
    private void handleWebSocketMessage(String message) {
        try {
            SyncEvent syncEvent = gson.fromJson(message, SyncEvent.class);
            mainHandler.post(() -> processSyncEvent(syncEvent));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // MARK: - Sync Event Processing
    
    private void processSyncEvent(SyncEvent event) {
        // Broadcast general sync event
        Intent intent = new Intent(ACTION_SYNC_EVENT);
        intent.putExtra(EXTRA_SYNC_EVENT, gson.toJson(event));
        broadcastManager.sendBroadcast(intent);
        
        // Handle specific event types
        switch (event.getType()) {
            case "session_updated":
                handleSessionUpdate(event);
                break;
            case "message_added":
                handleMessageUpdate(event);
                break;
            case "user_presence":
                handleUserPresence(event);
                break;
            case "project_changed":
                handleProjectChange(event);
                break;
        }
    }
    
    private void handleSessionUpdate(SyncEvent event) {
        // Refresh session data if it matches current session
        String sessionId = event.getData().get("sessionId");
        if (sessionId != null) {
            // Broadcast session update
            Intent intent = new Intent(ACTION_SYNC_EVENT);
            intent.putExtra("session_id", sessionId);
            intent.putExtra("action", "session_updated");
            broadcastManager.sendBroadcast(intent);
        }
    }
    
    private void handleMessageUpdate(SyncEvent event) {
        // Update conversation view if on same session
        Intent intent = new Intent(ACTION_MESSAGE_RECEIVED);
        intent.putExtra(EXTRA_MESSAGE_DATA, gson.toJson(event.getData()));
        broadcastManager.sendBroadcast(intent);
    }
    
    private void handleUserPresence(SyncEvent event) {
        // Show presence indicator for other devices
        String platform = event.getData().get("platform");
        String eventDeviceId = event.getData().get("deviceId");
        
        if (!deviceId.equals(eventDeviceId)) {
            Intent intent = new Intent(ACTION_PRESENCE_CHANGED);
            intent.putExtra("platform", platform);
            intent.putExtra("active", true);
            broadcastManager.sendBroadcast(intent);
        }
    }
    
    private void handleProjectChange(SyncEvent event) {
        // Sync project selection across devices
        String projectPath = event.getData().get("projectPath");
        if (projectPath != null) {
            Intent intent = new Intent(ACTION_PROJECT_CHANGED);
            intent.putExtra(EXTRA_PROJECT_PATH, projectPath);
            broadcastManager.sendBroadcast(intent);
        }
    }
    
    // MARK: - Send Events
    
    private void sendSyncEvent(SyncEvent event) {
        if (!isConnected || webSocket == null) {
            return;
        }
        
        String json = gson.toJson(event);
        webSocket.send(json);
    }
    
    public void sendPresence() {
        SyncEvent event = new SyncEvent();
        event.setType("user_presence");
        event.setDeviceId(deviceId);
        event.setTimestamp(System.currentTimeMillis());
        
        event.getData().put("platform", "android");
        event.getData().put("deviceId", deviceId);
        event.getData().put("active", "true");
        
        sendSyncEvent(event);
    }
    
    public void sendSessionUpdate(String sessionId) {
        SyncEvent event = new SyncEvent();
        event.setType("session_updated");
        event.setDeviceId(deviceId);
        event.setTimestamp(System.currentTimeMillis());
        
        event.getData().put("sessionId", sessionId);
        event.getData().put("platform", "android");
        
        sendSyncEvent(event);
    }
    
    public void sendMessageAdded(String sessionId, String message, boolean isUser) {
        SyncEvent event = new SyncEvent();
        event.setType("message_added");
        event.setDeviceId(deviceId);
        event.setTimestamp(System.currentTimeMillis());
        
        event.getData().put("sessionId", sessionId);
        event.getData().put("message", message);
        event.getData().put("isUser", String.valueOf(isUser));
        event.getData().put("platform", "android");
        
        sendSyncEvent(event);
    }
    
    public void sendProjectChange(String projectPath) {
        SyncEvent event = new SyncEvent();
        event.setType("project_changed");
        event.setDeviceId(deviceId);
        event.setTimestamp(System.currentTimeMillis());
        
        event.getData().put("projectPath", projectPath);
        event.getData().put("platform", "android");
        
        sendSyncEvent(event);
    }
    
    // MARK: - Connection Status
    
    public boolean isConnected() {
        return isConnected;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void updateSyncEndpoint(String endpoint) {
        this.syncEndpoint = endpoint;
        // Reconnect with new endpoint
        disconnect();
        connect();
    }
    
    // MARK: - Lifecycle
    
    public void onAppForegrounded() {
        if (!isConnected && NetworkUtils.isNetworkAvailable(context)) {
            connect();
        }
        sendPresence();
    }
    
    public void onAppBackgrounded() {
        // Keep connection alive but reduce activity
    }
    
    public void onAppDestroyed() {
        disconnect();
    }
}