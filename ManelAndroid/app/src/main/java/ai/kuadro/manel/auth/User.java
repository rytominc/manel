package ai.kuadro.manel.auth;

/**
 * MANEL User model
 * Represents authenticated user information
 */
public class User {
    
    private String id;
    private String email;
    private String name;
    private String provider;
    private String avatarUrl;
    
    public User() {
        // Default constructor for Gson
    }
    
    public User(String id, String email, String name, String provider, String avatarUrl) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.provider = provider;
        this.avatarUrl = avatarUrl;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getName() {
        return name;
    }
    
    public String getProvider() {
        return provider;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    // Setters
    public void setId(String id) {
        this.id = id;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setProvider(String provider) {
        this.provider = provider;
    }
    
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    /**
     * Get user initials for avatar
     */
    public String getInitials() {
        if (name == null || name.trim().isEmpty()) {
            return \"M\";
        }
        
        String[] parts = name.trim().split(\" \");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + \"\" + parts[1].charAt(0)).toUpperCase();
        } else {
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        }
    }
    
    /**
     * Get first name only
     */
    public String getFirstName() {
        if (name == null || name.trim().isEmpty()) {
            return \"Developer\";
        }
        
        String[] parts = name.trim().split(\" \");
        return parts[0];
    }
    
    /**
     * Get provider display name
     */
    public String getProviderDisplayName() {
        switch (provider.toLowerCase()) {
            case \"google\":
                return \"Google\";
            case \"facebook\":
                return \"Facebook\";
            case \"github\":
                return \"GitHub\";
            case \"apple\":
                return \"Apple\";
            case \"demo\":
                return \"Demo\";
            default:
                return provider;
        }
    }
    
    @Override
    public String toString() {
        return \"User{\" +
                \"id='\" + id + '\\'' +
                \", email='\" + email + '\\'' +
                \", name='\" + name + '\\'' +
                \", provider='\" + provider + '\\'' +
                \", avatarUrl='\" + avatarUrl + '\\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        User user = (User) o;
        return id != null ? id.equals(user.id) : user.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}