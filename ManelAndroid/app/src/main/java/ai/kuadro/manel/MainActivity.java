package ai.kuadro.manel;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import ai.kuadro.manel.auth.AuthManager;
import ai.kuadro.manel.utils.SharedPrefsManager;

/**
 * MANEL Android - Main entry point
 * Handles authentication flow and navigation
 */
public class MainActivity extends AppCompatActivity {
    
    private AuthManager authManager;
    private SharedPrefsManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize managers
        prefsManager = new SharedPrefsManager(this);
        authManager = new AuthManager(this, prefsManager);
        
        // Check authentication status
        if (authManager.isUserLoggedIn()) {
            // User is already authenticated, go to chat
            startChatActivity();
        } else {
            // Show login screen
            startLoginActivity();
        }
        
        // Close this activity
        finish();
    }
    
    private void startLoginActivity() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }
    
    private void startChatActivity() {
        Intent intent = new Intent(this, ChatActivity.class);
        startActivity(intent);
    }
}