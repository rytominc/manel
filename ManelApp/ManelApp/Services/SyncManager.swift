import Foundation
import Combine
import Network

/**
 * MANEL Sync Manager - Real-time synchronization between iOS and Android
 * Uses WebSocket for real-time updates and REST API for state sync
 */
@MainActor
class SyncManager: ObservableObject {
    static let shared = SyncManager()
    
    @Published var isConnected = false
    @Published var lastSyncTime: Date?
    @Published var syncEvents: [SyncEvent] = []
    
    private var webSocketTask: URLSessionWebSocketTask?
    private var urlSession: URLSession
    private let syncEndpoint: String
    private let deviceId: String
    private var cancellables = Set<AnyCancellable>()
    private let monitor = NWPathMonitor()
    
    init(baseURL: String = "ws://localhost:8001") {
        self.syncEndpoint = "\(baseURL)/sync"
        self.deviceId = UIDevice.current.identifierForVendor?.uuidString ?? UUID().uuidString
        self.urlSession = URLSession(configuration: .default)
        
        setupNetworkMonitoring()
    }
    
    // MARK: - WebSocket Connection
    
    func connect() {
        guard let url = URL(string: syncEndpoint) else { return }
        
        var request = URLRequest(url: url)
        request.setValue("ios", forHTTPHeaderField: "Client-Platform")
        request.setValue(deviceId, forHTTPHeaderField: "Device-ID")
        
        webSocketTask = urlSession.webSocketTask(with: request)
        webSocketTask?.resume()
        
        isConnected = true
        receiveMessage()
        
        // Send initial presence
        sendPresence()
    }
    
    func disconnect() {
        webSocketTask?.cancel(with: .goingAway, reason: nil)
        webSocketTask = nil
        isConnected = false
    }
    
    private func receiveMessage() {
        webSocketTask?.receive { [weak self] result in
            switch result {
            case .success(let message):
                self?.handleWebSocketMessage(message)
                self?.receiveMessage() // Continue listening
            case .failure(let error):
                print("WebSocket receive error: \(error)")
                DispatchQueue.main.asyncAfter(deadline: .now() + 5) {
                    self?.reconnect()
                }
            }
        }
    }
    
    private func handleWebSocketMessage(_ message: URLSessionWebSocketTask.Message) {
        switch message {
        case .string(let text):
            if let data = text.data(using: .utf8),
               let syncEvent = try? JSONDecoder().decode(SyncEvent.self, from: data) {
                DispatchQueue.main.async {
                    self.processSyncEvent(syncEvent)
                }
            }
        case .data(let data):
            if let syncEvent = try? JSONDecoder().decode(SyncEvent.self, from: data) {
                DispatchQueue.main.async {
                    self.processSyncEvent(syncEvent)
                }
            }
        @unknown default:
            break
        }
    }
    
    private func reconnect() {
        guard !isConnected else { return }
        connect()
    }
    
    // MARK: - Sync Events
    
    private func processSyncEvent(_ event: SyncEvent) {
        syncEvents.append(event)
        lastSyncTime = Date()
        
        // Notify relevant components
        NotificationCenter.default.post(
            name: .manelSyncEventReceived,
            object: event
        )
        
        // Handle specific event types
        switch event.type {
        case .sessionUpdated:
            handleSessionUpdate(event)
        case .messageAdded:
            handleMessageUpdate(event)
        case .userPresence:
            handleUserPresence(event)
        case .projectChanged:
            handleProjectChange(event)
        }
    }
    
    private func handleSessionUpdate(_ event: SyncEvent) {
        // Update local session if it matches current session
        if let sessionId = event.data["sessionId"] as? String,
           sessionId == ManelAPIClient.shared.currentSessionId {
            // Refresh session data
            Task {
                try? await ManelAPIClient.shared.listSessions()
            }
        }
    }
    
    private func handleMessageUpdate(_ event: SyncEvent) {
        // Update conversation view if on same session
        if let sessionId = event.data["sessionId"] as? String,
           sessionId == ManelAPIClient.shared.currentSessionId {
            // Post notification to update chat view
            NotificationCenter.default.post(
                name: .manelNewMessageReceived,
                object: event.data
            )
        }
    }
    
    private func handleUserPresence(_ event: SyncEvent) {
        // Show presence indicator
        if let platform = event.data["platform"] as? String,
           let deviceId = event.data["deviceId"] as? String,
           deviceId != self.deviceId {
            // Another device is active
            NotificationCenter.default.post(
                name: .manelDevicePresenceChanged,
                object: ["platform": platform, "active": true]
            )
        }
    }
    
    private func handleProjectChange(_ event: SyncEvent) {
        // Sync project selection across devices
        if let projectPath = event.data["projectPath"] as? String {
            NotificationCenter.default.post(
                name: .manelProjectChanged,
                object: projectPath
            )
        }
    }
    
    // MARK: - Send Events
    
    func sendSyncEvent(_ event: SyncEvent) {
        guard let data = try? JSONEncoder().encode(event),
              let string = String(data: data, encoding: .utf8) else { return }
        
        webSocketTask?.send(.string(string)) { error in
            if let error = error {
                print("WebSocket send error: \(error)")
            }
        }
    }
    
    func sendPresence() {
        let event = SyncEvent(
            type: .userPresence,
            deviceId: deviceId,
            timestamp: Date(),
            data: [
                "platform": "ios",
                "deviceId": deviceId,
                "active": true
            ]
        )
        sendSyncEvent(event)
    }
    
    func sendSessionUpdate(sessionId: String) {
        let event = SyncEvent(
            type: .sessionUpdated,
            deviceId: deviceId,
            timestamp: Date(),
            data: [
                "sessionId": sessionId,
                "platform": "ios"
            ]
        )
        sendSyncEvent(event)
    }
    
    func sendMessageAdded(sessionId: String, message: String, isUser: Bool) {
        let event = SyncEvent(
            type: .messageAdded,
            deviceId: deviceId,
            timestamp: Date(),
            data: [
                "sessionId": sessionId,
                "message": message,
                "isUser": isUser,
                "platform": "ios"
            ]
        )
        sendSyncEvent(event)
    }
    
    func sendProjectChange(projectPath: String) {
        let event = SyncEvent(
            type: .projectChanged,
            deviceId: deviceId,
            timestamp: Date(),
            data: [
                "projectPath": projectPath,
                "platform": "ios"
            ]
        )
        sendSyncEvent(event)
    }
    
    // MARK: - Network Monitoring
    
    private func setupNetworkMonitoring() {
        monitor.pathUpdateHandler = { [weak self] path in
            DispatchQueue.main.async {
                if path.status == .satisfied && !self!.isConnected {
                    self?.connect()
                } else if path.status != .satisfied && self!.isConnected {
                    self?.disconnect()
                }
            }
        }
        
        let queue = DispatchQueue(label: "NetworkMonitor")
        monitor.start(queue: queue)
    }
}

// MARK: - Sync Event Model

struct SyncEvent: Codable {
    let id: String
    let type: SyncEventType
    let deviceId: String
    let timestamp: Date
    let data: [String: Any]
    
    init(type: SyncEventType, deviceId: String, timestamp: Date, data: [String: Any]) {
        self.id = UUID().uuidString
        self.type = type
        self.deviceId = deviceId
        self.timestamp = timestamp
        self.data = data
    }
    
    // Custom Codable implementation for Any type
    enum CodingKeys: String, CodingKey {
        case id, type, deviceId, timestamp, data
    }
    
    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        id = try container.decode(String.self, forKey: .id)
        type = try container.decode(SyncEventType.self, forKey: .type)
        deviceId = try container.decode(String.self, forKey: .deviceId)
        timestamp = try container.decode(Date.self, forKey: .timestamp)
        
        // Decode data as JSON
        let dataContainer = try container.nestedContainer(keyedBy: AnyCodingKey.self, forKey: .data)
        var dataDict: [String: Any] = [:]
        for key in dataContainer.allKeys {
            if let stringValue = try? dataContainer.decode(String.self, forKey: key) {
                dataDict[key.stringValue] = stringValue
            } else if let boolValue = try? dataContainer.decode(Bool.self, forKey: key) {
                dataDict[key.stringValue] = boolValue
            } else if let intValue = try? dataContainer.decode(Int.self, forKey: key) {
                dataDict[key.stringValue] = intValue
            }
        }
        data = dataDict
    }
    
    func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(id, forKey: .id)
        try container.encode(type, forKey: .type)
        try container.encode(deviceId, forKey: .deviceId)
        try container.encode(timestamp, forKey: .timestamp)
        
        // Encode data as JSON
        var dataContainer = container.nestedContainer(keyedBy: AnyCodingKey.self, forKey: .data)
        for (key, value) in data {
            let codingKey = AnyCodingKey(stringValue: key)!
            if let stringValue = value as? String {
                try dataContainer.encode(stringValue, forKey: codingKey)
            } else if let boolValue = value as? Bool {
                try dataContainer.encode(boolValue, forKey: codingKey)
            } else if let intValue = value as? Int {
                try dataContainer.encode(intValue, forKey: codingKey)
            }
        }
    }
}

enum SyncEventType: String, Codable {
    case sessionUpdated = "session_updated"
    case messageAdded = "message_added"
    case userPresence = "user_presence"
    case projectChanged = "project_changed"
}

struct AnyCodingKey: CodingKey {
    var stringValue: String
    var intValue: Int?
    
    init?(stringValue: String) {
        self.stringValue = stringValue
        self.intValue = nil
    }
    
    init?(intValue: Int) {
        self.stringValue = String(intValue)
        self.intValue = intValue
    }
}

// MARK: - Notification Names

extension Notification.Name {
    static let manelSyncEventReceived = Notification.Name("manelSyncEventReceived")
    static let manelNewMessageReceived = Notification.Name("manelNewMessageReceived")
    static let manelDevicePresenceChanged = Notification.Name("manelDevicePresenceChanged")
    static let manelProjectChanged = Notification.Name("manelProjectChanged")
}