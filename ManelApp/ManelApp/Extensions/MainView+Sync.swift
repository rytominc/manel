import SwiftUI
import Foundation

extension MainView {
    
    // MARK: - Sync Setup
    
    func setupSyncListeners() {
        // Listen for new messages from other devices
        NotificationCenter.default.addObserver(
            forName: .manelNewMessageReceived,
            object: nil,
            queue: .main
        ) { notification in
            if let messageData = notification.object as? [String: Any] {
                handleRemoteMessage(messageData)
            }
        }
        
        // Listen for device presence changes
        NotificationCenter.default.addObserver(
            forName: .manelDevicePresenceChanged,
            object: nil,
            queue: .main
        ) { notification in
            if let presenceData = notification.object as? [String: Any] {
                handleDevicePresence(presenceData)
            }
        }
        
        // Listen for project changes
        NotificationCenter.default.addObserver(
            forName: .manelProjectChanged,
            object: nil,
            queue: .main
        ) { notification in
            if let projectPath = notification.object as? String {
                selectedProjectPath = projectPath
            }
        }
    }
    
    // MARK: - Sync Handlers
    
    private func handleRemoteMessage(_ messageData: [String: Any]) {
        guard let content = messageData["message"] as? String,
              let isUserString = messageData["isUser"] as? String,
              let isUser = Bool(isUserString),
              let sessionId = messageData["sessionId"] as? String else {
            return
        }
        
        // Only add if it's for the current session and not from this device
        if sessionId == apiClient.currentSessionId {
            let message = ConversationMessage(
                content: content,
                isFromUser: isUser,
                timestamp: Date()
            )
            
            // Add visual indicator that it's from another device
            if !isUser {
                let syncedMessage = ConversationMessage(
                    content: "📱 " + content,
                    isFromUser: false,
                    timestamp: Date()
                )
                messages.append(syncedMessage)
            } else {
                messages.append(message)
            }
        }
    }
    
    private func handleDevicePresence(_ presenceData: [String: Any]) {
        guard let platform = presenceData["platform"] as? String,
              let active = presenceData["active"] as? Bool else {
            return
        }
        
        if active {
            // Show temporary toast that another device is active
            let deviceEmoji = platform == "android" ? "🤖" : "🍎"
            // You could show a toast here or update UI to indicate cross-platform activity
            print("📱 Another device is active: \(deviceEmoji) \(platform)")
        }
    }
    
    // MARK: - Sync Broadcasting
    
    func broadcastMessage(_ content: String, isUser: Bool) {
        guard let sessionId = apiClient.currentSessionId else { return }
        syncManager.sendMessageAdded(sessionId: sessionId, message: content, isUser: isUser)
    }
    
    func broadcastSessionUpdate() {
        guard let sessionId = apiClient.currentSessionId else { return }
        syncManager.sendSessionUpdate(sessionId: sessionId)
    }
    
    func broadcastProjectChange(_ projectPath: String) {
        syncManager.sendProjectChange(projectPath: projectPath)
        selectedProjectPath = projectPath
    }
}

// MARK: - Enhanced Send Message with Sync

extension MainView {
    
    func sendMessageWithSync() {
        let trimmedMessage = messageText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedMessage.isEmpty && !isLoading else { return }
        
        // Add user message locally
        let userMessage = ConversationMessage(
            content: trimmedMessage,
            isFromUser: true,
            timestamp: Date()
        )
        messages.append(userMessage)
        
        // Broadcast to other devices immediately
        broadcastMessage(trimmedMessage, isUser: true)
        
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
                    
                    // Broadcast assistant response to other devices
                    broadcastMessage(response.response, isUser: false)
                    
                    // Update session if changed
                    if apiClient.currentSessionId != response.sessionId {
                        apiClient.currentSessionId = response.sessionId
                        broadcastSessionUpdate()
                    }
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