package ai.kuadro.manel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import ai.kuadro.manel.auth.AuthManager;
import ai.kuadro.manel.auth.User;
import ai.kuadro.manel.databinding.ActivityLoginBinding;
import ai.kuadro.manel.utils.SharedPrefsManager;

/**
 * MANEL Login Activity - Beautiful OAuth login screen
 * Supports Google, Facebook, GitHub, and Demo mode
 */
public class LoginActivity extends AppCompatActivity {
    
    private static final int RC_GOOGLE_SIGN_IN = 1001;
    
    private ActivityLoginBinding binding;
    private AuthManager authManager;
    private SharedPrefsManager prefsManager;
    private GoogleSignInClient googleSignInClient;
    private CallbackManager facebookCallbackManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize managers
        prefsManager = new SharedPrefsManager(this);
        authManager = new AuthManager(this, prefsManager);
        
        setupGoogleSignIn();
        setupFacebookSignIn();
        setupClickListeners();
        setupAnimations();
    }
    
    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .build();
        
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }
    
    private void setupFacebookSignIn() {
        facebookCallbackManager = CallbackManager.Factory.create();
        
        LoginButton facebookButton = binding.btnFacebook;
        facebookButton.setPermissions(\"email\", \"public_profile\");
        
        facebookButton.registerCallback(facebookCallbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                handleFacebookLoginSuccess(loginResult);
            }
            
            @Override
            public void onCancel() {
                showToast(\"Login cancelado\");
            }
            
            @Override
            public void onError(FacebookException exception) {
                showToast(\"Erro no Facebook: \" + exception.getMessage());
            }
        });
    }
    
    private void setupClickListeners() {
        // Google Sign In
        binding.btnGoogle.setOnClickListener(v -> {
            showLoading(true);
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
        });
        
        // GitHub Sign In
        binding.btnGithub.setOnClickListener(v -> {
            showLoading(true);
            // TODO: Implement GitHub OAuth with WebView
            // For now, simulate GitHub login
            simulateGitHubLogin();
        });
        
        // Demo Mode
        binding.btnDemo.setOnClickListener(v -> {
            showLoading(true);
            loginWithDemo();
        });
    }
    
    private void setupAnimations() {
        // Logo animation
        binding.logoContainer.setAlpha(0f);
        binding.logoContainer.setScaleX(0.8f);
        binding.logoContainer.setScaleY(0.8f);
        
        binding.logoContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setStartDelay(200)
                .start();
        
        // Buttons animation
        animateButtonsIn();
    }
    
    private void animateButtonsIn() {
        View[] buttons = {
            binding.btnGoogle,
            binding.btnFacebook,
            binding.btnGithub,
            binding.btnDemo
        };
        
        for (int i = 0; i < buttons.length; i++) {
            View button = buttons[i];
            button.setAlpha(0f);
            button.setTranslationY(50f);
            
            button.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(600 + (i * 100))
                    .start();
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        // Facebook callback
        facebookCallbackManager.onActivityResult(requestCode, resultCode, data);
        
        // Google Sign In
        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleGoogleSignInResult(task);
        }
    }
    
    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            
            User user = new User(
                account.getId(),
                account.getEmail(),
                account.getDisplayName(),
                \"google\",
                account.getPhotoUrl() != null ? account.getPhotoUrl().toString() : null
            );
            
            authManager.saveUser(user);
            navigateToChat();
            
        } catch (ApiException e) {
            showToast(\"Google Sign In falhou: \" + e.getMessage());
            showLoading(false);
        }
    }
    
    private void handleFacebookLoginSuccess(LoginResult loginResult) {
        // In a real app, you would get user info from Facebook Graph API
        User user = new User(
            loginResult.getAccessToken().getUserId(),
            \"facebook@example.com\",
            \"Facebook User\",
            \"facebook\",
            null
        );
        
        authManager.saveUser(user);
        navigateToChat();
    }
    
    private void simulateGitHubLogin() {
        // Simulate GitHub OAuth flow
        // In real implementation, use WebView or Chrome Custom Tabs
        new android.os.Handler().postDelayed(() -> {
            User user = new User(
                \"github_\" + System.currentTimeMillis(),
                \"github@example.com\",
                \"GitHub Developer\",
                \"github\",
                null
            );
            
            authManager.saveUser(user);
            navigateToChat();
        }, 1500);
    }
    
    private void loginWithDemo() {
        new android.os.Handler().postDelayed(() -> {
            User user = new User(
                \"demo_user\",
                \"demo@omanel.ai\",
                \"Manuel Demo\",
                \"demo\",
                null
            );
            
            authManager.saveUser(user);
            navigateToChat();
        }, 1000);
    }
    
    private void navigateToChat() {
        showLoading(false);
        Intent intent = new Intent(this, ChatActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnGoogle.setEnabled(!show);
        binding.btnFacebook.setEnabled(!show);
        binding.btnGithub.setEnabled(!show);
        binding.btnDemo.setEnabled(!show);
    }
    
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}