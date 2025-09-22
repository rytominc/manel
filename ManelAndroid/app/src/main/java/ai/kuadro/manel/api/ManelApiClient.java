package ai.kuadro.manel.api;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.*;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import ai.kuadro.manel.models.ChatMessage;
import ai.kuadro.manel.models.ChatResponse;
import ai.kuadro.manel.models.FileRequest;
import ai.kuadro.manel.models.FileResponse;
import ai.kuadro.manel.models.HealthResponse;
import ai.kuadro.manel.models.SessionInfo;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * MANEL API Client
 * Handles all communication with MANEL backend server
 */
public class ManelApiClient {
    
    private static final String BASE_URL = \"http://10.0.2.2:8001/\"; // Android emulator localhost
    // For real device: \"http://192.168.1.XXX:8001/\" or \"https://omanel.ai/\"
    
    private ManelApiService apiService;
    private Retrofit retrofit;
    
    public ManelApiClient() {
        setupRetrofit();
    }
    
    public ManelApiClient(String baseUrl) {
        setupRetrofit(baseUrl);
    }
    
    private void setupRetrofit() {
        setupRetrofit(BASE_URL);
    }
    
    private void setupRetrofit(String baseUrl) {
        // Logging interceptor for debugging
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        // HTTP client with timeouts
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        
        // Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        
        apiService = retrofit.create(ManelApiService.class);
    }
    
    /**
     * Check backend health
     */
    public void checkHealth(Callback<HealthResponse> callback) {
        apiService.checkHealth().enqueue(callback);
    }
    
    /**
     * Send chat message to MANEL
     */
    public void sendMessage(ChatMessage message, Callback<ChatResponse> callback) {
        apiService.sendMessage(message).enqueue(callback);
    }
    
    /**
     * Get all conversation sessions
     */
    public void getSessions(Callback<List<SessionInfo>> callback) {
        apiService.getSessions().enqueue(callback);
    }
    
    /**
     * Get specific session details
     */
    public void getSession(String sessionId, Callback<SessionInfo> callback) {
        apiService.getSession(sessionId).enqueue(callback);
    }
    
    /**
     * Write file to backend
     */
    public void writeFile(FileRequest fileRequest, Callback<FileResponse> callback) {
        apiService.writeFile(fileRequest).enqueue(callback);
    }
    
    /**
     * Read file from backend
     */
    public void readFile(String filePath, Callback<FileResponse> callback) {
        apiService.readFile(filePath).enqueue(callback);
    }
    
    /**
     * Update base URL for different environments
     */
    public void updateBaseUrl(String newBaseUrl) {
        setupRetrofit(newBaseUrl);
    }
    
    /**
     * Get current base URL
     */
    public String getBaseUrl() {
        return retrofit.baseUrl().toString();
    }
    
    /**
     * Factory methods for different environments
     */
    public static ManelApiClient development() {
        return new ManelApiClient(\"http://10.0.2.2:8001/\");
    }
    
    public static ManelApiClient production() {
        return new ManelApiClient(\"https://omanel.ai/\");
    }
    
    public static ManelApiClient local(String ip) {
        return new ManelApiClient(\"http://\" + ip + \":8001/\");
    }
}

/**
 * Retrofit service interface for MANEL API endpoints
 */
interface ManelApiService {
    
    @GET(\"health\")
    Call<HealthResponse> checkHealth();
    
    @POST(\"chat\")
    Call<ChatResponse> sendMessage(@Body ChatMessage message);
    
    @GET(\"sessions\")
    Call<List<SessionInfo>> getSessions();
    
    @GET(\"sessions/{sessionId}\")
    Call<SessionInfo> getSession(@Path(\"sessionId\") String sessionId);
    
    @POST(\"files/write\")
    Call<FileResponse> writeFile(@Body FileRequest fileRequest);
    
    @GET(\"files/read/{filePath}\")
    Call<FileResponse> readFile(@Path(\"filePath\") String filePath);
}