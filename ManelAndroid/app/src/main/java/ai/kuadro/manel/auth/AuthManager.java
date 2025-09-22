package ai.kuadro.manel.auth;

import android.content.Context;
import com.google.gson.Gson;
import ai.kuadro.manel.utils.SharedPrefsManager;

/**
 * MANEL Authentication Manager
 * Handles user authentication state and session management
 */
public class AuthManager {
    
    private static final String KEY_USER = \"manel_current_user\";
    private static final String KEY_IS_LOGGED_IN = \"manel_is_logged_in\";
    
    private Context context;
    private SharedPrefsManager prefsManager;
    private Gson gson;
    private User currentUser;
    
    public AuthManager(Context context, SharedPrefsManager prefsManager) {
        this.context = context;
        this.prefsManager = prefsManager;
        this.gson = new Gson();
        loadCurrentUser();
    }
    
    /**
     * Check if user is currently logged in
     */
    public boolean isUserLoggedIn() {
        return prefsManager.getBoolean(KEY_IS_LOGGED_IN, false) && currentUser != null;
    }
    
    /**
     * Get current logged in user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Save user after successful authentication
     */
    public void saveUser(User user) {
        this.currentUser = user;
        
        String userJson = gson.toJson(user);
        prefsManager.putString(KEY_USER, userJson);
        prefsManager.putBoolean(KEY_IS_LOGGED_IN, true);
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        this.currentUser = null;
        prefsManager.remove(KEY_USER);
        prefsManager.putBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Load current user from shared preferences
     */
    private void loadCurrentUser() {
        String userJson = prefsManager.getString(KEY_USER, null);
        if (userJson != null) {
            try {
                currentUser = gson.fromJson(userJson, User.class);
            } catch (Exception e) {
                // Invalid user data, clear it
                logout();
            }
        }
    }
    
    /**
     * Update user information
     */
    public void updateUser(User user) {
        if (currentUser != null && currentUser.getId().equals(user.getId())) {
            saveUser(user);
        }
    }
    
    /**
     * Get user display name (first name only)
     */
    public String getUserDisplayName() {
        if (currentUser != null && currentUser.getName() != null) {
            String[] parts = currentUser.getName().split(\" \");
            return parts[0];
        }
        return \"Developer\";
    }
    
    /**
     * Get authentication provider name
     */
    public String getAuthProvider() {
        return currentUser != null ? currentUser.getProvider() : \"unknown\";
    }
    
    /**
     * Check if user is demo user
     */
    public boolean isDemoUser() {
        return currentUser != null && \"demo\".equals(currentUser.getProvider());
    }
}