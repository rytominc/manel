package ai.kuadro.manel;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ai.kuadro.manel.adapters.MessageAdapter;
import ai.kuadro.manel.api.ManelApiClient;
import ai.kuadro.manel.auth.AuthManager;
import ai.kuadro.manel.auth.User;
import ai.kuadro.manel.databinding.ActivityChatBinding;
import ai.kuadro.manel.models.ChatMessage;
import ai.kuadro.manel.models.ChatResponse;
import ai.kuadro.manel.models.Message;
import ai.kuadro.manel.utils.NetworkUtils;
import ai.kuadro.manel.utils.SharedPrefsManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MANEL Chat Activity - Main coding assistant interface
 * Features: Voice input, real-time chat, project context, connection status
 */
public class ChatActivity extends AppCompatActivity implements RecognitionListener {
    
    private static final int PERMISSION_REQUEST_RECORD_AUDIO = 1001;
    
    private ActivityChatBinding binding;
    private AuthManager authManager;
    private SharedPrefsManager prefsManager;
    private ManelApiClient apiClient;
    private MessageAdapter messageAdapter;
    private List<Message> messages;
    private SpeechRecognizer speechRecognizer;
    private boolean isRecording = false;
    private boolean isLoading = false;
    private String currentSessionId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize components
        initializeManagers();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        setupSpeechRecognizer();
        setupSwipeRefresh();
        
        // Check network and update UI
        checkConnectionStatus();
        updateUserInfo();
        
        // Show welcome message if first time
        if (messages.isEmpty()) {
            showWelcomeMessage();
        }
    }
    
    private void initializeManagers() {
        prefsManager = new SharedPrefsManager(this);
        authManager = new AuthManager(this, prefsManager);
        apiClient = new ManelApiClient();
        
        messages = new ArrayList<>();
        messageAdapter = new MessageAdapter(messages);
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(\"MANEL\");
            getSupportActionBar().setSubtitle(\"O teu assistente de código\");
        }
    }
    
    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.recyclerMessages.setLayoutManager(layoutManager);
        binding.recyclerMessages.setAdapter(messageAdapter);
    }
    
    private void setupClickListeners() {
        // Send button
        binding.btnSend.setOnClickListener(v -> sendMessage());
        
        // Voice button
        binding.btnVoice.setOnClickListener(v -> toggleVoiceRecording());
        
        // Project button
        binding.btnProject.setOnClickListener(v -> selectProject());
        
        // Quick action buttons
        binding.btnQuickDebug.setOnClickListener(v -> 
            setMessageText(\"Tenho um bug no meu código, podes ajudar?\"));
        
        binding.btnQuickCode.setOnClickListener(v -> 
            setMessageText(\"Ajuda-me a escrever uma função\"));
        
        binding.btnQuickReview.setOnClickListener(v -> 
            setMessageText(\"Podes fazer review a este código?\"));
        
        binding.btnQuickRefactor.setOnClickListener(v -> 
            setMessageText(\"Como posso melhorar este código?\"));
    }
    
    private void setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(this);
        } else {
            binding.btnVoice.setVisibility(View.GONE);
        }
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                checkConnectionStatus();
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }
    
    private void updateUserInfo() {
        User user = authManager.getCurrentUser();
        if (user != null) {
            binding.textUserName.setText(\"Olá, \" + user.getName().split(\" \")[0] + \"! 👋\");
            
            // Load user avatar if available
            if (user.getAvatarUrl() != null) {
                // TODO: Load avatar with Glide
                // Glide.with(this).load(user.getAvatarUrl()).into(binding.imageUserAvatar);
            }
        }
    }
    
    private void checkConnectionStatus() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            apiClient.checkHealth(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    updateConnectionStatus(response.isSuccessful());
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    updateConnectionStatus(false);
                }
            });
        } else {
            updateConnectionStatus(false);
        }
    }
    
    private void updateConnectionStatus(boolean connected) {
        runOnUiThread(() -> {
            if (connected) {
                binding.connectionStatus.setVisibility(View.GONE);
            } else {
                binding.connectionStatus.setVisibility(View.VISIBLE);
                binding.textConnectionStatus.setText(\"Sem ligação ao servidor MANEL\");
            }
        });
    }
    
    private void showWelcomeMessage() {
        Message welcomeMessage = new Message(
            \"Ah então! Sou o MANEL!\\n\\n\" +
            \"O teu assistente de código móvel está pronto para ajudar. \" +
            \"Podes falar ou escrever - estou aqui para tornar o desenvolvimento \" +
            \"mais fácil e produtivo!\\n\\n\" +
            \"🚀 Experimenta os botões abaixo para começar!\",
            false,
            System.currentTimeMillis()
        );
        
        messages.add(welcomeMessage);
        messageAdapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }
    
    private void sendMessage() {
        String messageText = binding.editMessage.getText().toString().trim();
        if (TextUtils.isEmpty(messageText) || isLoading) {
            return;
        }
        
        // Clear input
        binding.editMessage.setText(\"\");
        
        // Add user message
        Message userMessage = new Message(messageText, true, System.currentTimeMillis());
        messages.add(userMessage);
        messageAdapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
        
        // Show loading
        setLoading(true);
        
        // Send to API
        ChatMessage chatMessage = new ChatMessage(messageText, currentSessionId, null);
        apiClient.sendMessage(chatMessage, new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                runOnUiThread(() -> {
                    setLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ChatResponse chatResponse = response.body();
                        currentSessionId = chatResponse.getSessionId();
                        
                        // Add assistant response
                        Message assistantMessage = new Message(
                            chatResponse.getResponse(),
                            false,
                            System.currentTimeMillis()
                        );
                        messages.add(assistantMessage);
                        messageAdapter.notifyItemInserted(messages.size() - 1);
                        scrollToBottom();
                    } else {
                        showErrorMessage(\"Erro ao comunicar com MANEL\");
                    }
                });
            }
            
            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                runOnUiThread(() -> {
                    setLoading(false);
                    showErrorMessage(\"Erro de rede: \" + t.getMessage());
                });
            }
        });
    }
    
    private void toggleVoiceRecording() {
        if (isRecording) {
            stopVoiceRecording();
        } else {
            startVoiceRecording();
        }
    }
    
    private void startVoiceRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.RECORD_AUDIO}, 
                PERMISSION_REQUEST_RECORD_AUDIO);
            return;
        }
        
        Intent intent = new RecognizerIntent();
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, 
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, \"pt-PT\");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        
        speechRecognizer.startListening(intent);
        isRecording = true;
        updateVoiceButton();
    }
    
    private void stopVoiceRecording() {
        speechRecognizer.stopListening();
        isRecording = false;
        updateVoiceButton();
    }
    
    private void updateVoiceButton() {
        if (isRecording) {
            binding.btnVoice.setImageResource(R.drawable.ic_mic_off);
            binding.btnVoice.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_voice_recording));
        } else {
            binding.btnVoice.setImageResource(R.drawable.ic_mic);
            binding.btnVoice.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_voice_normal));
        }
    }
    
    private void setMessageText(String text) {
        binding.editMessage.setText(text);
        binding.editMessage.setSelection(text.length());
    }
    
    private void selectProject() {
        // TODO: Implement file/folder picker
        Toast.makeText(this, \"Selecionador de projeto em breve!\", Toast.LENGTH_SHORT).show();
    }
    
    private void setLoading(boolean loading) {
        isLoading = loading;
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSend.setEnabled(!loading);
    }
    
    private void showErrorMessage(String error) {
        Message errorMessage = new Message(
            \"Desculpa, ocorreu um erro: \" + error,
            false,
            System.currentTimeMillis(),
            true
        );
        messages.add(errorMessage);
        messageAdapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }
    
    private void scrollToBottom() {
        if (messages.size() > 0) {
            binding.recyclerMessages.smoothScrollToPosition(messages.size() - 1);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_chat, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_settings) {
            // TODO: Open settings
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.action_new_session) {
            startNewSession();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void logout() {
        authManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void startNewSession() {
        currentSessionId = null;
        messages.clear();
        messageAdapter.notifyDataSetChanged();
        showWelcomeMessage();
        Toast.makeText(this, \"Nova sessão iniciada\", Toast.LENGTH_SHORT).show();
    }
    
    // Speech Recognition Callbacks
    @Override
    public void onReadyForSpeech(Bundle params) {}
    
    @Override
    public void onBeginningOfSpeech() {}
    
    @Override
    public void onRmsChanged(float rmsdB) {}
    
    @Override
    public void onBufferReceived(byte[] buffer) {}
    
    @Override
    public void onEndOfSpeech() {
        isRecording = false;
        updateVoiceButton();
    }
    
    @Override
    public void onError(int error) {
        isRecording = false;
        updateVoiceButton();
        
        String errorMessage = \"Erro no reconhecimento de voz\";
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO:
                errorMessage = \"Erro de áudio\";
                break;
            case SpeechRecognizer.ERROR_CLIENT:
                errorMessage = \"Erro do cliente\";
                break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                errorMessage = \"Permissões insuficientes\";
                break;
            case SpeechRecognizer.ERROR_NETWORK:
                errorMessage = \"Erro de rede\";
                break;
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                errorMessage = \"Timeout de rede\";
                break;
            case SpeechRecognizer.ERROR_NO_MATCH:
                errorMessage = \"Não foi possível entender\";
                break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                errorMessage = \"Reconhecedor ocupado\";
                break;
            case SpeechRecognizer.ERROR_SERVER:
                errorMessage = \"Erro do servidor\";
                break;
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                errorMessage = \"Timeout - fala novamente\";
                break;
        }
        
        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onResults(Bundle results) {
        ArrayList<String> data = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (data != null && !data.isEmpty()) {
            String recognizedText = data.get(0);
            setMessageText(recognizedText);
        }
    }
    
    @Override
    public void onPartialResults(Bundle partialResults) {
        ArrayList<String> data = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (data != null && !data.isEmpty()) {
            String partialText = data.get(0);
            binding.editMessage.setHint(\"🎤 \" + partialText);
        }
    }
    
    @Override
    public void onEvent(int eventType, Bundle params) {}
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSION_REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceRecording();
            } else {
                Toast.makeText(this, \"Permissão de microfone necessária para comandos de voz\", 
                    Toast.LENGTH_LONG).show();
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }
}