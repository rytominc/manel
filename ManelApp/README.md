# MANEL iOS App 📱

**The mobile-first coding assistant that brings the power of KUADRO.AI to your iPhone and iPad.**

---

## 🚀 What is MANEL Mobile?

MANEL Mobile is the iOS companion to the KUADRO.AI MANEL backend - the world's first mobile-first coding assistant. Built with Swift and SwiftUI, it delivers Claude Code-like functionality optimized for touch, voice, and spatial computing interfaces.

**Key Features:**
- 🎤 **Voice-First Coding**: Talk to code while driving, walking, or anywhere
- 📱 **Mobile-Native UI**: Touch-optimized interface built for iOS
- 🔄 **Persistent Sessions**: Never lose your coding conversations
- 🗂️ **Project Context**: Full codebase awareness like Claude Code
- 🔐 **Multi-Auth**: Apple, Google, Facebook, GitHub sign-in
- 🌐 **Backend Agnostic**: Works with OpenAI, Azure, or local LLMs

---

## 📋 Requirements

- **iOS 17.0+** or **iPadOS 17.0+**
- **Xcode 15.0+**
- **Swift 5.9+**
- **MANEL Backend** running (see main project README)

---

## 🏗️ Project Structure

```
ManelApp/
├── ManelApp.xcodeproj          # Xcode project file
└── ManelApp/
    ├── ManelAppApp.swift       # App entry point
    ├── ContentView.swift       # Root view controller
    ├── Info.plist             # App configuration & permissions
    ├── Assets.xcassets/        # App icons & colors
    ├── Views/
    │   ├── LoginView.swift     # OAuth login screen
    │   └── MainView.swift      # Main chat interface
    ├── Services/
    │   ├── AuthenticationManager.swift  # User auth & session
    │   ├── ManelAPIClient.swift         # Backend communication
    │   └── VoiceManager.swift           # Speech recognition
    └── Preview Content/        # SwiftUI previews
```

---

## 🚀 Quick Start

### 1. Open in Xcode
```bash
cd ManelApp
open ManelApp.xcodeproj
```

### 2. Configure Backend
Make sure your MANEL backend is running:
```bash
# In the main project directory
python main.py --port 8001
```

### 3. Build & Run
- Select your target device (iPhone/iPad or Simulator)
- Press **⌘+R** to build and run
- Grant microphone and speech permissions when prompted

### 4. Test Authentication
- Try **Demo Mode** for instant access
- Or configure OAuth providers (see Configuration section)

---

## 🔧 Configuration

### Backend Connection
The app defaults to `http://localhost:8001`. To change:

```swift
// In ManelAPIClient.swift
let baseURL = "https://your-manel-server.com"
```

### OAuth Setup

#### Apple Sign In
✅ **Ready to use** - No additional setup required

#### Google OAuth
1. Get Google OAuth client ID from [Google Cloud Console](https://console.cloud.google.com)
2. Add to `Info.plist`:
```xml
<key>GIDClientID</key>
<string>YOUR_GOOGLE_CLIENT_ID</string>
```

#### Facebook Login
1. Get Facebook App ID from [Facebook Developers](https://developers.facebook.com)
2. Add to `Info.plist`:
```xml
<key>FacebookAppID</key>
<string>YOUR_FACEBOOK_APP_ID</string>
```

#### GitHub OAuth
1. Create OAuth app in [GitHub Developer Settings](https://github.com/settings/developers)
2. Set redirect URI: `ai.kuadro.manel://oauth/github`
3. Update `AuthenticationManager.swift` with your client ID

---

## 🎤 Voice Features

MANEL Mobile includes advanced voice capabilities:

**Permissions Required:**
- **Microphone**: For voice input
- **Speech Recognition**: For converting speech to text

**Languages Supported:**
- Portuguese (pt-PT) - Primary
- Portuguese Brazil (pt-BR) - Fallback
- More languages coming soon

**Voice Commands:**
- Tap and hold mic button to record
- Release to send transcribed text
- Voice feedback with text-to-speech responses

---

## 🔐 Authentication Flow

```
Launch App → Login Screen → OAuth Provider → Backend Verification → Main Interface
```

**Supported Providers:**
1. **Apple Sign In** - Native iOS integration
2. **Google** - OAuth 2.0 flow
3. **Facebook** - Facebook Login SDK
4. **GitHub** - Web authentication session
5. **Demo Mode** - No auth required for testing

**Session Persistence:**
- User sessions stored in UserDefaults
- Automatic re-authentication on app launch
- Secure token management

---

## 🌐 API Integration

### Chat Endpoint
```swift
let response = try await apiClient.sendMessage(
    "Help me debug this Python function",
    projectPath: "/path/to/project"
)
```

### Session Management
```swift
let sessions = try await apiClient.listSessions()
apiClient.switchToSession("session-uuid")
```

### File Operations
```swift
let content = try await apiClient.readFile(path: "main.py")
let success = try await apiClient.writeFile(path: "new.py", content: code)
```

---

## 🎨 UI/UX Features

### Login Screen
- Beautiful gradient background
- OAuth provider buttons
- Demo mode for testing
- Portuguese/English interface

### Main Interface
- Chat-style conversation view
- Voice input with visual feedback
- Project context picker
- Quick action buttons
- Real-time connection status

### Design Philosophy
- **Mobile-First**: Every interaction optimized for touch
- **Voice-Native**: Microphone always accessible
- **Context-Aware**: Project integration throughout
- **Future-Ready**: Built for spatial computing

---

## 📱 Platform Support

### iPhone
- **Portrait**: Primary orientation
- **Landscape**: Supported for typing
- **Voice**: Optimized for one-handed use

### iPad
- **All Orientations**: Full rotation support
- **Split View**: Compatible with multitasking
- **Keyboard**: External keyboard support

### Future Platforms
- **visionOS**: Spatial computing ready
- **macOS**: Catalyst compatibility planned
- **watchOS**: Voice-only companion planned

---

## 🐛 Troubleshooting

### Common Issues

**"Cannot connect to MANEL backend"**
- Ensure backend is running on correct port
- Check network connectivity
- Verify API endpoint URL

**"Microphone permission denied"**
- Go to Settings > Privacy & Security > Microphone
- Enable permission for MANEL

**"Speech recognition not working"**
- Check language settings (Portuguese required)
- Ensure internet connectivity for speech processing
- Grant Speech Recognition permission

**OAuth login fails**
- Verify provider configuration
- Check redirect URIs match
- Ensure proper client IDs/secrets

### Debug Mode
Enable additional logging by setting:
```swift
#if DEBUG
print("Debug info here")
#endif
```

---

## 🔮 Roadmap

### Phase 1: Core Functionality ✅
- Basic chat interface
- Voice input/output
- Authentication system
- Backend API integration

### Phase 2: Enhanced Features 🚧
- File browser integration
- Syntax highlighting
- Voice commands (Hey MANEL)
- Offline conversation cache

### Phase 3: Pro Features 📋
- Multi-project workspace
- AI voice cloning
- Collaborative sessions
- Advanced debugging tools

### Phase 4: Spatial Computing 🌌
- visionOS native app
- Hand gesture controls
- 3D code visualization
- Holographic interfaces

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push branch: `git push origin feature/amazing-feature`
5. Open Pull Request

---

## 📄 License

Part of the KUADRO.AI MANEL project. See main repository for license details.

---

## 🌟 The Vision

MANEL Mobile isn't just another coding app—it's the foundation for how developers will work in the next decade. From voice-driven mobile coding today to holographic spatial programming tomorrow.

**"Code anywhere, anytime, with any interface."**

Welcome to the future of mobile development! 🚀

---

*OMANEL.AI - O Manel que te ajuda a programar em qualquer lugar.*