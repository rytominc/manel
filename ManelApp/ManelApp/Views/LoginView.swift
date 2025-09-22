import SwiftUI
import AuthenticationServices

struct LoginView: View {
    @EnvironmentObject var authManager: AuthenticationManager
    @State private var isLoading = false
    
    var body: some View {
        GeometryReader { geometry in
            ScrollView {
                VStack(spacing: 40) {
                    Spacer()
                    
                    // MANEL Logo and Branding
                    VStack(spacing: 20) {
                        // Logo placeholder - you can add your custom logo here
                        Circle()
                            .fill(LinearGradient(
                                gradient: Gradient(colors: [Color.blue, Color.purple]),
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            ))
                            .frame(width: 120, height: 120)
                            .overlay(
                                Text("M")
                                    .font(.largeTitle)
                                    .fontWeight(.bold)
                                    .foregroundColor(.white)
                            )
                        
                        VStack(spacing: 8) {
                            Text("MANEL")
                                .font(.largeTitle)
                                .fontWeight(.bold)
                                .foregroundColor(.primary)
                            
                            Text("O teu assistente de código móvel")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.center)
                            
                            Text("Code anywhere, anytime")
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .italic()
                        }
                    }
                    
                    // Authentication Options
                    VStack(spacing: 16) {
                        Text("Escolhe como entrar")
                            .font(.headline)
                            .foregroundColor(.primary)
                        
                        // Apple Sign In
                        SignInWithAppleButton(
                            onRequest: { request in
                                request.requestedScopes = [.fullName, .email]
                            },
                            onCompletion: { result in
                                handleAppleSignIn(result)
                            }
                        )
                        .signInWithAppleButtonStyle(.black)
                        .frame(height: 50)
                        .cornerRadius(25)
                        
                        // Google Sign In
                        OAuthButton(
                            provider: .google,
                            action: {
                                signInWithProvider(.google)
                            }
                        )
                        
                        // GitHub Sign In
                        OAuthButton(
                            provider: .github,
                            action: {
                                signInWithProvider(.github)
                            }
                        )
                        
                        // Facebook Sign In
                        OAuthButton(
                            provider: .facebook,
                            action: {
                                signInWithProvider(.facebook)
                            }
                        )
                        
                        // Demo Mode
                        Button(action: {
                            authManager.signInDemo()
                        }) {
                            HStack {
                                Image(systemName: "play.circle")
                                Text("Demo Mode")
                            }
                            .frame(maxWidth: .infinity)
                            .frame(height: 50)
                            .background(Color.orange.opacity(0.1))
                            .foregroundColor(.orange)
                            .cornerRadius(25)
                            .overlay(
                                RoundedRectangle(cornerRadius: 25)
                                    .stroke(Color.orange, lineWidth: 1)
                            )
                        }
                    }
                    .padding(.horizontal, 40)
                    
                    Spacer()
                    
                    // Footer
                    VStack(spacing: 8) {
                        Text("KUADRO.AI - Spatial Computing for Developers")
                            .font(.caption)
                            .foregroundColor(.secondary)
                        
                        Text("omanel.ai")
                            .font(.caption)
                            .foregroundColor(.blue)
                    }
                    .padding(.bottom, 20)
                }
                .frame(minHeight: geometry.size.height)
            }
        }
        .background(
            LinearGradient(
                gradient: Gradient(colors: [
                    Color(.systemBackground),
                    Color.blue.opacity(0.05)
                ]),
                startPoint: .top,
                endPoint: .bottom
            )
        )
        .overlay(
            Group {
                if isLoading {
                    Color.black.opacity(0.3)
                        .ignoresSafeArea()
                    
                    VStack {
                        ProgressView()
                            .scaleEffect(1.5)
                        Text("Entrando...")
                            .font(.headline)
                            .foregroundColor(.white)
                            .padding(.top)
                    }
                }
            }
        )
    }
    
    private func handleAppleSignIn(_ result: Result<ASAuthorization, Error>) {
        isLoading = true
        
        switch result {
        case .success(let authorization):
            if let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential {
                authManager.signInWithApple(credential: appleIDCredential)
            }
        case .failure(let error):
            print("Apple Sign In failed: \(error.localizedDescription)")
        }
        
        isLoading = false
    }
    
    private func signInWithProvider(_ provider: OAuthProvider) {
        isLoading = true
        authManager.signInWithOAuth(provider: provider) {
            isLoading = false
        }
    }
}

struct OAuthButton: View {
    let provider: OAuthProvider
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack {
                Image(systemName: provider.iconName)
                    .frame(width: 20)
                Text("Continuar com \(provider.displayName)")
            }
            .frame(maxWidth: .infinity)
            .frame(height: 50)
            .background(provider.backgroundColor)
            .foregroundColor(provider.textColor)
            .cornerRadius(25)
        }
    }
}

#Preview {
    LoginView()
        .environmentObject(AuthenticationManager())
}