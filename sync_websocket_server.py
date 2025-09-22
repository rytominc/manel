"""
MANEL Sync WebSocket Server
Real-time synchronization server for iOS and Android apps
"""
import asyncio
import json
import logging
import uuid
from datetime import datetime
from typing import Dict, Set
import websockets
from websockets.server import WebSocketServerProtocol
from fastapi import FastAPI, WebSocket, WebSocketDisconnect
from fastapi.middleware.cors import CORSMiddleware
import uvicorn

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="MANEL Sync Server", version="1.0.0")

# CORS for web clients
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

class SyncManager:
    """Manages real-time synchronization between connected devices"""
    
    def __init__(self):
        self.connections: Dict[str, WebSocket] = {}
        self.device_info: Dict[str, Dict] = {}
        self.session_subscriptions: Dict[str, Set[str]] = {}  # session_id -> set of device_ids
        
    async def register_device(self, websocket: WebSocket, device_id: str, platform: str):
        """Register a new device connection"""
        self.connections[device_id] = websocket
        self.device_info[device_id] = {
            "platform": platform,
            "connected_at": datetime.now().isoformat(),
            "last_seen": datetime.now().isoformat()
        }
        logger.info(f"Device {device_id} ({platform}) connected")
        
        # Broadcast presence to other devices
        await self.broadcast_event({
            "id": str(uuid.uuid4()),
            "type": "user_presence",
            "deviceId": device_id,
            "timestamp": datetime.now().isoformat(),
            "data": {
                "platform": platform,
                "deviceId": device_id,
                "active": True
            }
        }, exclude_device=device_id)
    
    async def unregister_device(self, device_id: str):
        """Unregister a device connection"""
        if device_id in self.connections:
            platform = self.device_info.get(device_id, {}).get("platform", "unknown")
            del self.connections[device_id]
            del self.device_info[device_id]
            
            # Remove from session subscriptions
            for session_id in list(self.session_subscriptions.keys()):
                self.session_subscriptions[session_id].discard(device_id)
                if not self.session_subscriptions[session_id]:
                    del self.session_subscriptions[session_id]
            
            logger.info(f"Device {device_id} ({platform}) disconnected")
            
            # Broadcast offline presence to other devices
            await self.broadcast_event({
                "id": str(uuid.uuid4()),
                "type": "user_presence",
                "deviceId": device_id,
                "timestamp": datetime.now().isoformat(),
                "data": {
                    "platform": platform,
                    "deviceId": device_id,
                    "active": False
                }
            }, exclude_device=device_id)
    
    async def handle_sync_event(self, device_id: str, event: dict):
        """Process and broadcast sync events"""
        # Update last seen
        if device_id in self.device_info:
            self.device_info[device_id]["last_seen"] = datetime.now().isoformat()
        
        event_type = event.get("type")
        event_data = event.get("data", {})
        
        logger.info(f"Sync event from {device_id}: {event_type}")
        
        # Handle session subscription
        if event_type == "session_updated":
            session_id = event_data.get("sessionId")
            if session_id:
                if session_id not in self.session_subscriptions:
                    self.session_subscriptions[session_id] = set()
                self.session_subscriptions[session_id].add(device_id)
        
        # Broadcast to relevant devices
        if event_type == "message_added":
            # Broadcast to devices in the same session
            session_id = event_data.get("sessionId")
            if session_id and session_id in self.session_subscriptions:
                target_devices = self.session_subscriptions[session_id] - {device_id}
                await self.broadcast_event(event, target_devices=target_devices)
        else:
            # Broadcast to all other devices
            await self.broadcast_event(event, exclude_device=device_id)
    
    async def broadcast_event(self, event: dict, exclude_device: str = None, target_devices: Set[str] = None):
        """Broadcast event to connected devices"""
        if target_devices is None:
            target_devices = set(self.connections.keys())
            if exclude_device:
                target_devices.discard(exclude_device)
        
        message = json.dumps(event)
        disconnected_devices = []
        
        for device_id in target_devices:
            if device_id in self.connections:
                try:
                    await self.connections[device_id].send_text(message)
                except Exception as e:
                    logger.error(f"Failed to send to {device_id}: {e}")
                    disconnected_devices.append(device_id)
        
        # Clean up disconnected devices
        for device_id in disconnected_devices:
            await self.unregister_device(device_id)
    
    def get_connected_devices(self) -> Dict:
        """Get information about all connected devices"""
        return {
            "total_devices": len(self.connections),
            "devices": self.device_info,
            "active_sessions": len(self.session_subscriptions)
        }

# Global sync manager instance
sync_manager = SyncManager()

@app.websocket("/sync")
async def websocket_endpoint(websocket: WebSocket):
    """WebSocket endpoint for real-time sync"""
    await websocket.accept()
    
    # Get device info from headers
    device_id = websocket.headers.get("device-id")
    platform = websocket.headers.get("client-platform", "unknown")
    
    if not device_id:
        device_id = str(uuid.uuid4())
    
    await sync_manager.register_device(websocket, device_id, platform)
    
    try:
        while True:
            # Receive message from client
            data = await websocket.receive_text()
            
            try:
                event = json.loads(data)
                await sync_manager.handle_sync_event(device_id, event)
            except json.JSONDecodeError:
                logger.error(f"Invalid JSON from {device_id}: {data}")
            except Exception as e:
                logger.error(f"Error handling event from {device_id}: {e}")
                
    except WebSocketDisconnect:
        logger.info(f"WebSocket disconnected for {device_id}")
    except Exception as e:
        logger.error(f"WebSocket error for {device_id}: {e}")
    finally:
        await sync_manager.unregister_device(device_id)

@app.get("/sync/status")
async def sync_status():
    """Get sync server status"""
    return {
        "status": "active",
        "server": "MANEL Sync Server",
        "version": "1.0.0",
        "connected_devices": sync_manager.get_connected_devices()
    }

@app.get("/sync/health")
async def sync_health():
    """Health check for sync server"""
    return {"status": "healthy", "service": "MANEL Sync Server"}

@app.post("/sync/broadcast")
async def broadcast_message(event: dict):
    """Manual broadcast endpoint for testing"""
    await sync_manager.broadcast_event(event)
    return {"status": "broadcasted", "event": event}

if __name__ == "__main__":
    import argparse
    
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, default=8002, help="Port for sync server")
    parser.add_argument("--host", default="0.0.0.0", help="Host for sync server")
    args = parser.parse_args()
    
    print(f"""
🔄 MANEL Sync Server Starting...
📱 iOS & Android Real-time Synchronization
🌐 WebSocket: ws://{args.host}:{args.port}/sync
📊 Status: http://{args.host}:{args.port}/sync/status
""")
    
    uvicorn.run(app, host=args.host, port=args.port)