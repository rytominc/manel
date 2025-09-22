import Foundation
import Combine

struct ChatMessage: Codable {
    let content: String
    let sessionId: String?
    let projectPath: String?
    
    enum CodingKeys: String, CodingKey {
        case content
        case sessionId = "session_id"
        case projectPath = "project_path"
    }
}

struct ChatResponse: Codable {
    let response: String
    let sessionId: String
    let metadata: [String: String]
    
    enum CodingKeys: String, CodingKey {
        case response
        case sessionId = "session_id"
        case metadata
    }
}

struct SessionInfo: Codable {
    let id: String
    let createdAt: String
    let updatedAt: String
    let messageCount: Int
    let lastMessage: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case createdAt = "created_at"
        case updatedAt = "updated_at"
        case messageCount = "message_count"
        case lastMessage = "last_message"
    }
}

struct APIError: Error, Codable {
    let detail: String
}

@MainActor
class ManelAPIClient: ObservableObject {
    static let shared = ManelAPIClient()
    
    private let baseURL: String
    private let session: URLSession
    private var cancellables = Set<AnyCancellable>()
    
    @Published var isConnected = false
    @Published var currentSessionId: String?
    
    init(baseURL: String = "http://localhost:8001") {
        self.baseURL = baseURL
        self.session = URLSession.shared
        checkHealth()
    }
    
    // MARK: - Health Check
    
    func checkHealth() {
        guard let url = URL(string: "\(baseURL)/health") else { return }
        
        session.dataTaskPublisher(for: url)
            .map(\.response)
            .map { response in
                (response as? HTTPURLResponse)?.statusCode == 200
            }
            .replaceError(with: false)
            .receive(on: DispatchQueue.main)
            .assign(to: \.isConnected, on: self)
            .store(in: &cancellables)
    }
    
    // MARK: - Chat API
    
    func sendMessage(_ content: String, projectPath: String? = nil) async throws -> ChatResponse {
        guard let url = URL(string: "\(baseURL)/chat") else {
            throw URLError(.badURL)
        }
        
        let message = ChatMessage(
            content: content,
            sessionId: currentSessionId,
            projectPath: projectPath
        )
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(message)
        
        let (data, response) = try await session.data(for: request)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        
        if httpResponse.statusCode == 200 {
            let chatResponse = try JSONDecoder().decode(ChatResponse.self, from: data)
            currentSessionId = chatResponse.sessionId
            return chatResponse
        } else {
            let error = try JSONDecoder().decode(APIError.self, from: data)
            throw NSError(domain: "ManelAPI", code: httpResponse.statusCode, userInfo: [NSLocalizedDescriptionKey: error.detail])
        }
    }
    
    // MARK: - Session Management
    
    func listSessions() async throws -> [SessionInfo] {
        guard let url = URL(string: "\(baseURL)/sessions") else {
            throw URLError(.badURL)
        }
        
        let (data, response) = try await session.data(from: url)
        
        guard let httpResponse = response as? HTTPURLResponse,
              httpResponse.statusCode == 200 else {
            throw URLError(.badServerResponse)
        }
        
        return try JSONDecoder().decode([SessionInfo].self, from: data)
    }
    
    func createNewSession() {
        currentSessionId = nil
    }
    
    func switchToSession(_ sessionId: String) {
        currentSessionId = sessionId
    }
    
    // MARK: - File Operations
    
    func writeFile(path: String, content: String) async throws -> Bool {
        guard let url = URL(string: "\(baseURL)/files/write") else {
            throw URLError(.badURL)
        }
        
        let fileRequest = [
            "file_path": path,
            "content": content
        ]
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONSerialization.data(withJSONObject: fileRequest)
        
        let (data, response) = try await session.data(for: request)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        
        if httpResponse.statusCode == 200 {
            let result = try JSONSerialization.jsonObject(with: data) as? [String: Any]
            return result?["success"] as? Bool ?? false
        } else {
            let error = try JSONDecoder().decode(APIError.self, from: data)
            throw NSError(domain: "ManelAPI", code: httpResponse.statusCode, userInfo: [NSLocalizedDescriptionKey: error.detail])
        }
    }
    
    func readFile(path: String) async throws -> String {
        guard let url = URL(string: "\(baseURL)/files/read/\(path.addingPercentEncoding(withAllowedCharacters: .urlPathAllowed) ?? path)") else {
            throw URLError(.badURL)
        }
        
        let (data, response) = try await session.data(from: url)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        
        if httpResponse.statusCode == 200 {
            let result = try JSONSerialization.jsonObject(with: data) as? [String: Any]
            return result?["content"] as? String ?? ""
        } else {
            let error = try JSONDecoder().decode(APIError.self, from: data)
            throw NSError(domain: "ManelAPI", code: httpResponse.statusCode, userInfo: [NSLocalizedDescriptionKey: error.detail])
        }
    }
}

// MARK: - Configuration

extension ManelAPIClient {
    func updateBaseURL(_ newURL: String) {
        // In a real app, you might want to persist this
        // For now, we'll just restart with the new URL
        // You could implement this by recreating the client
    }
    
    static func production() -> ManelAPIClient {
        return ManelAPIClient(baseURL: "https://omanel.ai")
    }
    
    static func development() -> ManelAPIClient {
        return ManelAPIClient(baseURL: "http://localhost:8001")
    }
}