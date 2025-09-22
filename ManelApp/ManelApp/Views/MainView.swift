import SwiftUI
import Speech

struct MainView: View {
    @EnvironmentObject var authManager: AuthenticationManager
    @StateObject private var apiClient = ManelAPIClient.shared
    @StateObject private var voiceManager = VoiceManager()
    @StateObject private var syncManager = SyncManager.shared
    
    @State private var messageText = ""
    @State private var messages: [ConversationMessage] = []
    @State private var isLoading = false
    @State private var showingSettings = false
    @State private var selectedProjectPath: String?
    
    var body: some View {
        NavigationView {
            VStack(spacing: 0) {
                // Header
                headerView
                
                // Connection Status
                if !apiClient.isConnected {
                    connectionStatusBar
                }
                
                // Chat Messages
                ScrollViewReader { proxy in
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            // Welcome Message
                            if messages.isEmpty {
                                welcomeMessage
                            }
                            
                            // Conversation Messages
                            ForEach(messages) { message in
                                MessageBubble(message: message)
                            }
                            
                            // Loading Indicator
                            if isLoading {
                                HStack {
                                    ProgressView()
                                        .scaleEffect(0.8)
                                    Text("MANEL está a pensar...")
                                        .font(.caption)
                                        .foregroundColor(.secondary)
                                }
                                .padding()
                                .id("loading")
                            }
                        }
                        .padding(.horizontal)
                        .padding(.bottom, 100) // Space for input bar
                    }
                    .onChange(of: messages.count) { _ in
                        withAnimation {
                            proxy.scrollTo(messages.last?.id ?? "loading", anchor: .bottom)
                        }
                    }
                    .onChange(of: isLoading) { _ in
                        if isLoading {
                            withAnimation {
                                proxy.scrollTo("loading", anchor: .bottom)
                            }
                        }
                    }
                }
                
                Spacer()
                
                // Input Area
                inputArea
            }
            .background(Color(.systemGroupedBackground))
            .navigationBarHidden(true)
        }
        .sheet(isPresented: $showingSettings) {
            SettingsView()
        }
        .onAppear {
            apiClient.checkHealth()
            voiceManager.requestPermissions()
            syncManager.connect()
            setupSyncListeners()
        }
        .onDisappear {
            syncManager.disconnect()
        }
    }
    
    // MARK: - Header
    
    private var headerView: some View {
        VStack(spacing: 0) {
            HStack {
                // User Avatar
                AsyncImage(url: URL(string: authManager.currentUser?.avatarURL ?? "")) { image in
                    image
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                } placeholder: {
                    Circle()
                        .fill(LinearGradient(
                            gradient: Gradient(colors: [Color.blue, Color.purple]),
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ))
                        .overlay(
                            Text(authManager.currentUser?.name.prefix(1) ?? "M")
                                .font(.headline)
                                .fontWeight(.bold)
                                .foregroundColor(.white)
                        )
                }
                .frame(width: 40, height: 40)
                .clipShape(Circle())
                
                VStack(alignment: .leading, spacing: 2) {
                    Text("Olá, \(authManager.currentUser?.name.components(separatedBy: " ").first ?? "Developer")! 👋")
                        .font(.headline)
                        .foregroundColor(.primary)
                    
                    HStack(spacing: 4) {
                        Circle()
                            .fill(apiClient.isConnected ? Color.green : Color.red)
                            .frame(width: 8, height: 8)
                        Text(apiClient.isConnected ? "MANEL Online" : "Offline")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                
                Spacer()
                
                // Settings Button
                Button(action: { showingSettings = true }) {
                    Image(systemName: "gearshape")
                        .font(.title2)
                        .foregroundColor(.secondary)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
            
            Divider()
        }
        .background(Color(.systemBackground))
    }
    
    // MARK: - Connection Status
    
    private var connectionStatusBar: some View {
        HStack {
            Image(systemName: "wifi.slash")
                .foregroundColor(.orange)
            Text("Sem ligação ao servidor MANEL")
                .font(.caption)
                .foregroundColor(.orange)
            Spacer()
            Button("Tentar novamente") {
                apiClient.checkHealth()
            }
            .font(.caption)
            .foregroundColor(.blue)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 8)
        .background(Color.orange.opacity(0.1))
    }
    
    // MARK: - Welcome Message
    
    private var welcomeMessage: some View {
        VStack(spacing: 16) {
            Text("🚀")
                .font(.system(size: 50))
            
            VStack(spacing: 8) {
                Text("Ah então! Sou o MANEL!")
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(.primary)
                
                Text("O teu assistente de código móvel está pronto para ajudar. Podes falar ou escrever - estou aqui para tornar o desenvolvimento mais fácil e produtivo!")
                    .font(.body)
                    .foregroundColor(.secondary)
                    .multilineTextAlignment(.center)
                    .lineLimit(nil)
            }
            
            // Quick Actions
            LazyVGrid(columns: [
                GridItem(.flexible()),
                GridItem(.flexible())
            ], spacing: 12) {
                QuickActionButton(
                    icon: "doc.text",
                    title: "Ler código",
                    subtitle: "Analisa ficheiros"
                ) {
                    messageText = "Ajuda-me a perceber este código"
                }
                
                QuickActionButton(
                    icon: "hammer",
                    title: "Debugging",
                    subtitle: "Resolve bugs"
                ) {
                    messageText = "Tenho um bug no meu código, podes ajudar?"
                }
                
                QuickActionButton(
                    icon: "plus.circle",
                    title: "Nova feature",
                    subtitle: "Cria funcionalidades"
                ) {
                    messageText = "Quero adicionar uma nova funcionalidade"
                }
                
                QuickActionButton(
                    icon: "arrow.triangle.2.circlepath",
                    title: "Refactor",
                    subtitle: "Melhora código"
                ) {
                    messageText = "Como posso melhorar este código?"
                }
            }
            .padding(.top)
        }
        .padding(24)
        .background(Color(.systemBackground))
        .cornerRadius(16)
        .shadow(color: Color.black.opacity(0.05), radius: 8, x: 0, y: 2)
        .padding(.top, 20)
    }
    
    // MARK: - Input Area
    
    private var inputArea: some View {
        VStack(spacing: 0) {
            Divider()
            
            VStack(spacing: 12) {
                // Project Context Picker
                if let projectPath = selectedProjectPath {
                    HStack {
                        Image(systemName: "folder")
                            .foregroundColor(.blue)
                        Text("Projeto: \(URL(fileURLWithPath: projectPath).lastPathComponent)")
                            .font(.caption)
                            .foregroundColor(.secondary)
                        Spacer()
                        Button("Remover") {
                            selectedProjectPath = nil
                        }
                        .font(.caption)
                        .foregroundColor(.red)
                    }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 8)
                    .background(Color.blue.opacity(0.1))
                    .cornerRadius(8)
                }
                
                // Input Row
                HStack(spacing: 12) {
                    // Project Button
                    Button(action: {
                        // TODO: Implement document picker
                    }) {
                        Image(systemName: "folder.badge.plus")
                            .font(.title2)
                            .foregroundColor(.blue)
                            .frame(width: 44, height: 44)
                            .background(Color.blue.opacity(0.1))
                            .cornerRadius(22)
                    }
                    
                    // Text Input
                    HStack {
                        TextField("Pergunta algo ao MANEL...", text: $messageText, axis: .vertical)
                            .textFieldStyle(PlainTextFieldStyle())
                            .lineLimit(1...4)
                        
                        // Voice Button
                        Button(action: {
                            if voiceManager.isRecording {
                                voiceManager.stopRecording()
                            } else {
                                voiceManager.startRecording { text in
                                    messageText = text
                                }
                            }
                        }) {
                            Image(systemName: voiceManager.isRecording ? "stop.circle.fill" : "mic.circle")
                                .font(.title2)
                                .foregroundColor(voiceManager.isRecording ? .red : .blue)
                                .scaleEffect(voiceManager.isRecording ? 1.2 : 1.0)
                                .animation(.easeInOut(duration: 0.1), value: voiceManager.isRecording)
                        }
                        .disabled(!voiceManager.hasPermission)
                    }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .background(Color(.systemGray6))
                    .cornerRadius(25)
                    
                    // Send Button
                    Button(action: sendMessage) {
                        Image(systemName: "arrow.up.circle.fill")
                            .font(.title)
                            .foregroundColor(messageText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? .gray : .blue)
                    }
                    .disabled(messageText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || isLoading)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(Color(.systemBackground))
    }
    
    // MARK: - Actions
    
    private func sendMessage() {
        let trimmedMessage = messageText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedMessage.isEmpty && !isLoading else { return }
        
        // Add user message
        let userMessage = ConversationMessage(
            content: trimmedMessage,
            isFromUser: true,
            timestamp: Date()
        )
        messages.append(userMessage)
        
        // Clear input
        messageText = ""
        isLoading = true
        
        // Send to API
        Task {
            do {
                let response = try await apiClient.sendMessage(trimmedMessage, projectPath: selectedProjectPath)
                
                await MainActor.run {
                    let assistantMessage = ConversationMessage(
                        content: response.response,
                        isFromUser: false,
                        timestamp: Date()
                    )
                    messages.append(assistantMessage)
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    let errorMessage = ConversationMessage(
                        content: "Desculpa, ocorreu um erro: \(error.localizedDescription)",
                        isFromUser: false,
                        timestamp: Date(),
                        isError: true
                    )
                    messages.append(errorMessage)
                    isLoading = false
                }
            }
        }
    }
}

// MARK: - Supporting Views

struct QuickActionButton: View {
    let icon: String
    let title: String
    let subtitle: String
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            VStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.title2)
                    .foregroundColor(.blue)
                
                VStack(spacing: 2) {
                    Text(title)
                        .font(.caption)
                        .fontWeight(.medium)
                        .foregroundColor(.primary)
                    
                    Text(subtitle)
                        .font(.caption2)
                        .foregroundColor(.secondary)
                }
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .background(Color(.systemGray6))
            .cornerRadius(12)
        }
    }
}

struct MessageBubble: View {
    let message: ConversationMessage
    
    var body: some View {
        HStack {
            if message.isFromUser {
                Spacer(minLength: 50)
            }
            
            VStack(alignment: message.isFromUser ? .trailing : .leading, spacing: 4) {
                Text(message.content)
                    .font(.body)
                    .foregroundColor(message.isFromUser ? .white : (message.isError ? .red : .primary))
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .background(
                        message.isFromUser ? Color.blue :
                        message.isError ? Color.red.opacity(0.1) : Color(.systemGray6)
                    )
                    .cornerRadius(18)
                
                Text(message.timestamp, style: .time)
                    .font(.caption2)
                    .foregroundColor(.secondary)
                    .padding(.horizontal, 4)
            }
            
            if !message.isFromUser {
                Spacer(minLength: 50)
            }
        }
    }
}

struct ConversationMessage: Identifiable {
    let id = UUID()
    let content: String
    let isFromUser: Bool
    let timestamp: Date
    let isError: Bool
    
    init(content: String, isFromUser: Bool, timestamp: Date, isError: Bool = false) {
        self.content = content
        self.isFromUser = isFromUser
        self.timestamp = timestamp
        self.isError = isError
    }
}

// MARK: - Settings View

struct SettingsView: View {
    @EnvironmentObject var authManager: AuthenticationManager
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        NavigationView {
            List {
                Section {
                    HStack {
                        AsyncImage(url: URL(string: authManager.currentUser?.avatarURL ?? "")) { image in
                            image
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                        } placeholder: {
                            Circle()
                                .fill(LinearGradient(
                                    gradient: Gradient(colors: [Color.blue, Color.purple]),
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                ))
                                .overlay(
                                    Text(authManager.currentUser?.name.prefix(1) ?? "M")
                                        .font(.title)
                                        .fontWeight(.bold)
                                        .foregroundColor(.white)
                                )
                        }
                        .frame(width: 60, height: 60)
                        .clipShape(Circle())
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text(authManager.currentUser?.name ?? "Utilizador")
                                .font(.headline)
                            Text(authManager.currentUser?.email ?? "")
                                .font(.caption)
                                .foregroundColor(.secondary)
                            Text("Via \(authManager.currentUser?.provider.capitalized ?? "Demo")")
                                .font(.caption2)
                                .foregroundColor(.blue)
                        }
                        
                        Spacer()
                    }
                    .padding(.vertical, 8)
                }
                
                Section("MANEL") {
                    Label("Versão 1.0", systemImage: "info.circle")
                    Label("omanel.ai", systemImage: "globe")
                    Label("KUADRO.AI", systemImage: "cube")
                }
                
                Section {
                    Button(action: {
                        authManager.signOut()
                        dismiss()
                    }) {
                        Label("Terminar Sessão", systemImage: "rectangle.portrait.and.arrow.right")
                            .foregroundColor(.red)
                    }
                }
            }
            .navigationTitle("Definições")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Fechar") {
                        dismiss()
                    }
                }
            }
        }
    }
}

#Preview {
    MainView()
        .environmentObject(AuthenticationManager())
}