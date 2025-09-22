# MANEL Cross-Platform Sync System 🔄

**Real-time synchronization between iOS and Android MANEL apps**

---

## 🚀 What's Included

**✅ Complete Postman Collection**
- All MANEL API endpoints with tests
- Health checks, chat, sessions, file operations
- Portuguese voice command examples
- Ready to import and test

**✅ Full Android Java App**
- Native Android implementation matching iOS features
- OAuth login (Google, Facebook, GitHub, Demo)
- Voice recognition and chat interface
- Material Design with MANEL branding

**✅ Real-Time Sync System**
- WebSocket-based synchronization server
- Cross-platform message sync (iOS ↔ Android)
- Session state synchronization
- Device presence indicators
- Project context sharing

---

## 📱 How the Sync Works

### Real-Time Features
```
iOS Device         →  Sync Server  ←  Android Device
   |                      |               |
   | Send message         |               |
   |------------------→   |               |
   |                      |   Broadcast   |
   |                      |------------→  |
   |                      |               | Show message
   |                      |               | with 📱 indicator
```

### Sync Events
- **Messages**: Real-time chat sync across devices
- **Sessions**: Shared conversation state
- **Presence**: Know when other devices are active
- **Projects**: Synchronized project context

### Visual Indicators
- 📱 Cross-platform message indicators
- 🍎 iOS device presence
- 🤖 Android device presence
- ✅ Connection status in both apps

---

## 🏗️ Architecture

### Backend Components
1. **MANEL API Server** (port 8001) - Main coding assistant
2. **Sync WebSocket Server** (port 8002) - Real-time sync
3. **Persistent Storage** - Conversation management

### Client Components
1. **iOS Swift App** - Native iOS with SwiftUI
2. **Android Java App** - Native Android with Material Design
3. **Sync Managers** - Real-time event handling

---

## 🚀 Quick Start

### 1. Start the Backend
```bash
# Main MANEL server
python main.py --port 8001

# Sync server (new terminal)
python sync_websocket_server.py --port 8002
```

### 2. Test with Postman
```bash
# Import collection
curl -X GET http://localhost:8001/health
# Should return: {"status": "healthy", "service": "KUADRO.AI MANEL"}
```

### 3. Run iOS App
```bash
cd ManelApp
open ManelApp.xcodeproj
# Build and run on iOS simulator or device
```

### 4. Run Android App
```bash
cd ManelAndroid
# Open in Android Studio
# Build and run on Android emulator or device
```

### 5. Test Sync
1. Login on both devices (Demo mode works)
2. Start a conversation on iOS
3. Watch messages appear on Android with 📱 indicator
4. Send from Android, see on iOS
5. Switch projects - syncs across devices

---

## 🔧 Configuration

### iOS App Config
```swift
// In SyncManager.swift
let syncEndpoint = "ws://localhost:8002/sync"  // Development
let syncEndpoint = "wss://your-domain.com/sync"  // Production
```

### Android App Config
```java
// In SyncManager.java
private String syncEndpoint = "ws://10.0.2.2:8002/sync";  // Emulator
private String syncEndpoint = "ws://192.168.1.XXX:8002/sync";  // Real device
```

### Backend Config
```python
# In sync_websocket_server.py
python sync_websocket_server.py --host 0.0.0.0 --port 8002
```

---

## 🎯 Sync Events Reference

### Message Sync
```json
{
  "type": "message_added",
  "deviceId": "ios_device_123",
  "data": {
    "sessionId": "session_uuid",
    "message": "Help me debug this Python code",
    "isUser": true,
    "platform": "ios"
  }
}
```

### Presence Sync
```json
{
  "type": "user_presence", 
  "deviceId": "android_device_456",
  "data": {
    "platform": "android",
    "active": true
  }
}
```

### Project Sync
```json
{
  "type": "project_changed",
  "deviceId": "ios_device_123", 
  "data": {
    "projectPath": "/Users/dev/my-project",
    "platform": "ios"
  }
}
```

---

## 📊 Monitoring

### Sync Server Status
```bash
curl http://localhost:8002/sync/status
```

### Connected Devices
```json
{
  "status": "active",
  "connected_devices": {
    "total_devices": 2,
    "devices": {
      "ios_device_123": {
        "platform": "ios",
        "connected_at": "2025-01-21T...",
        "last_seen": "2025-01-21T..."
      },
      "android_device_456": {
        "platform": "android", 
        "connected_at": "2025-01-21T...",
        "last_seen": "2025-01-21T..."
      }
    },
    "active_sessions": 1
  }
}
```

---

## 🔒 Security Features

### Device Authentication
- Unique device IDs for each client
- Platform identification (iOS/Android)
- Session-based message filtering

### Data Privacy
- Messages only sync within same session
- No permanent message storage in sync server
- Local device storage remains private

### Network Security
- WebSocket connections with reconnection logic
- Network monitoring and automatic reconnection
- Graceful handling of connection drops

---

## 🎨 User Experience

### iOS Experience
- SwiftUI native interface
- Voice-first design with Portuguese support
- Real-time sync with visual indicators
- Seamless session management

### Android Experience
- Material Design interface
- Native Android voice recognition
- Cross-platform message indicators
- Same feature parity as iOS

### Cross-Platform Magic
- Type on iPhone → see on Android instantly 📱
- Voice command on Android → appears on iPhone 🎤
- Switch projects on any device → syncs everywhere 📁
- True "code anywhere, continue anywhere" experience

---

## 🚀 The Vision Realized

**This isn't just app sync - it's the foundation for spatial computing:**

1. **Today**: iPhone ↔ Android real-time sync
2. **Tomorrow**: Add voice-only Apple Watch app  
3. **Future**: Holographic Vision Pro integration
4. **Beyond**: Multi-user collaborative coding sessions

**MANEL now delivers true mobile-first development with seamless cross-platform continuity!**

---

*🔄 MANEL Sync System - Code anywhere, continue everywhere, on any device*