import SwiftUI
import AuthenticationServices
import Combine

enum OAuthProvider: String, CaseIterable {
    case google = "google"
    case facebook = "facebook"
    case github = "github"
    
    var displayName: String {
        switch self {
        case .google: return "Google"
        case .facebook: return "Facebook"
        case .github: return "GitHub"
        }
    }
    
    var iconName: String {
        switch self {
        case .google: return "g.circle"
        case .facebook: return "f.circle"
        case .github: return "globe"
        }
    }
    
    var backgroundColor: Color {
        switch self {
        case .google: return Color.white
        case .facebook: return Color.blue
        case .github: return Color.black
        }
    }
    
    var textColor: Color {
        switch self {
        case .google: return Color.black
        case .facebook: return Color.white
        case .github: return Color.white
        }
    }
}

struct User {
    let id: String
    let email: String
    let name: String
    let provider: String
    let avatarURL: String?
}

@MainActor
class AuthenticationManager: ObservableObject {
    @Published var isAuthenticated = false
    @Published var currentUser: User?
    @Published var isLoading = false
    
    private let userDefaults = UserDefaults.standard
    private let userKey = "manel_current_user"
    
    init() {
        checkExistingAuth()
    }
    
    // MARK: - Authentication State Management
    
    private func checkExistingAuth() {
        if let userData = userDefaults.data(forKey: userKey),
           let user = try? JSONDecoder().decode(User.self, forKey: userKey) {
            currentUser = user
            isAuthenticated = true
        }
    }
    
    private func saveUser(_ user: User) {
        if let encoded = try? JSONEncoder().encode(user) {
            userDefaults.set(encoded, forKey: userKey)
        }
        currentUser = user
        isAuthenticated = true
    }
    
    func signOut() {
        userDefaults.removeObject(forKey: userKey)
        currentUser = nil
        isAuthenticated = false
    }
    
    // MARK: - Apple Sign In
    
    func signInWithApple(credential: ASAuthorizationAppleIDCredential) {
        isLoading = true
        
        let userID = credential.user
        let email = credential.email ?? "unknown@apple.com"
        let name = credential.fullName?.formatted() ?? "Apple User"
        
        let user = User(
            id: userID,
            email: email,
            name: name,
            provider: "apple",
            avatarURL: nil
        )
        
        // Simulate API call delay
        DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
            self.saveUser(user)
            self.isLoading = false
        }
    }
    
    // MARK: - OAuth Sign In (Google, Facebook, GitHub)
    
    func signInWithOAuth(provider: OAuthProvider, completion: @escaping () -> Void) {
        isLoading = true
        
        // This is a simplified implementation
        // In a real app, you would:
        // 1. Open OAuth flow in Safari/ASWebAuthenticationSession
        // 2. Handle the callback URL
        // 3. Exchange code for tokens
        // 4. Get user info from the provider
        // 5. Send to your backend for verification
        
        print("Starting OAuth flow for \(provider.displayName)")
        
        // Simulate OAuth flow
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
            let user = User(
                id: UUID().uuidString,
                email: "\(provider.rawValue)@example.com",
                name: "\(provider.displayName) User",
                provider: provider.rawValue,
                avatarURL: "https://via.placeholder.com/150"
            )
            
            self.saveUser(user)
            self.isLoading = false
            completion()
        }
    }
    
    // MARK: - Demo Mode
    
    func signInDemo() {
        let demoUser = User(
            id: "demo_user",
            email: "demo@omanel.ai",
            name: "Manuel Demo",
            provider: "demo",
            avatarURL: nil
        )
        
        saveUser(demoUser)
    }
}

// MARK: - User Codable Extension

extension User: Codable {
    enum CodingKeys: String, CodingKey {
        case id, email, name, provider, avatarURL
    }
}

// MARK: - Real OAuth Implementation Helpers

extension AuthenticationManager {
    
    // Google OAuth Implementation
    private func authenticateWithGoogle() {
        // Implementation would use GoogleSignIn SDK
        // 1. Configure Google Sign In with your client ID
        // 2. Present sign-in flow
        // 3. Handle result and exchange for user info
        
        /*
        guard let presentingViewController = UIApplication.shared.windows.first?.rootViewController else {
            return
        }
        
        GIDSignIn.sharedInstance.signIn(withPresenting: presentingViewController) { result, error in
            if let error = error {
                print("Google Sign In error: \(error)")
                return
            }
            
            guard let user = result?.user,
                  let idToken = user.idToken?.tokenString else {
                return
            }
            
            // Send to your backend for verification
            self.verifyGoogleToken(idToken)
        }
        */
    }
    
    // Facebook OAuth Implementation
    private func authenticateWithFacebook() {
        // Implementation would use FacebookLogin SDK
        // 1. Configure Facebook SDK with your app ID
        // 2. Present login manager
        // 3. Handle result and get user info
        
        /*
        let loginManager = LoginManager()
        loginManager.logIn(permissions: ["email", "public_profile"], from: nil) { result, error in
            if let error = error {
                print("Facebook Login error: \(error)")
                return
            }
            
            guard let result = result, !result.isCancelled else {
                return
            }
            
            // Get user info and send to backend
            self.getFacebookUserInfo()
        }
        */
    }
    
    // GitHub OAuth Implementation
    private func authenticateWithGitHub() {
        // Implementation would use ASWebAuthenticationSession
        // 1. Construct GitHub OAuth URL
        // 2. Present web authentication session
        // 3. Handle callback and exchange code for token
        
        /*
        let clientID = "your_github_client_id"
        let redirectURI = "ai.kuadro.manel://oauth/github"
        let scope = "user:email"
        
        let authURL = URL(string: "https://github.com/login/oauth/authorize?client_id=\(clientID)&redirect_uri=\(redirectURI)&scope=\(scope)")!
        
        let session = ASWebAuthenticationSession(url: authURL, callbackURLScheme: "ai.kuadro.manel") { url, error in
            if let error = error {
                print("GitHub OAuth error: \(error)")
                return
            }
            
            guard let url = url,
                  let code = URLComponents(url: url, resolvingAgainstBaseURL: false)?.queryItems?.first(where: { $0.name == "code" })?.value else {
                return
            }
            
            // Exchange code for access token
            self.exchangeGitHubCode(code)
        }
        
        session.presentationContextProvider = self
        session.start()
        */
    }
}