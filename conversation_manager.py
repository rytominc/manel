"""
Conversation Manager - Persistent conversation state management
Handles session creation, message storage, and conversation history
"""
import uuid
import json
import os
from typing import List, Dict, Any, Optional
from datetime import datetime
import aiofiles


class ConversationManager:
    """Manages conversation sessions and persistence"""
    
    def __init__(self, storage_dir: str = "./conversations"):
        self.storage_dir = storage_dir
        self.sessions = {}  # In-memory cache
        
        # Create storage directory if it doesn't exist
        os.makedirs(storage_dir, exist_ok=True)
        
        # Load existing sessions on startup
        self._load_sessions()
    
    def create_session(self) -> str:
        """Create a new conversation session"""
        session_id = str(uuid.uuid4())
        
        session_data = {
            "id": session_id,
            "created_at": datetime.now().isoformat(),
            "updated_at": datetime.now().isoformat(),
            "messages": []
        }
        
        self.sessions[session_id] = session_data
        self._save_session(session_id)
        
        return session_id
    
    def add_message(self, session_id: str, user_message: str, assistant_response: str):
        """Add a message pair to the conversation"""
        if session_id not in self.sessions:
            # Create session if it doesn't exist
            self.sessions[session_id] = {
                "id": session_id,
                "created_at": datetime.now().isoformat(),
                "updated_at": datetime.now().isoformat(),
                "messages": []
            }
        
        message_entry = {
            "timestamp": datetime.now().isoformat(),
            "user": user_message,
            "assistant": assistant_response
        }
        
        self.sessions[session_id]["messages"].append(message_entry)
        self.sessions[session_id]["updated_at"] = datetime.now().isoformat()
        
        # Save to disk
        self._save_session(session_id)
    
    def get_conversation(self, session_id: str) -> List[Dict[str, Any]]:
        """Get conversation history for a session"""
        if session_id not in self.sessions:
            return []
        
        return self.sessions[session_id]["messages"]
    
    def list_sessions(self) -> List[Dict[str, Any]]:
        """List all active sessions with metadata"""
        return [
            {
                "id": session["id"],
                "created_at": session["created_at"],
                "updated_at": session["updated_at"],
                "message_count": len(session["messages"]),
                "last_message": session["messages"][-1]["user"][:100] + "..." if session["messages"] else None
            }
            for session in self.sessions.values()
        ]
    
    def delete_session(self, session_id: str) -> bool:
        """Delete a conversation session"""
        if session_id not in self.sessions:
            return False
        
        # Remove from memory
        del self.sessions[session_id]
        
        # Remove from disk
        session_file = os.path.join(self.storage_dir, f"{session_id}.json")
        if os.path.exists(session_file):
            os.remove(session_file)
        
        return True
    
    def _save_session(self, session_id: str):
        """Save session to disk"""
        session_file = os.path.join(self.storage_dir, f"{session_id}.json")
        
        try:
            with open(session_file, 'w') as f:
                json.dump(self.sessions[session_id], f, indent=2)
        except Exception as e:
            print(f"Error saving session {session_id}: {e}")
    
    def _load_sessions(self):
        """Load all sessions from disk on startup"""
        if not os.path.exists(self.storage_dir):
            return
        
        for filename in os.listdir(self.storage_dir):
            if filename.endswith('.json'):
                session_id = filename[:-5]  # Remove .json extension
                session_file = os.path.join(self.storage_dir, filename)
                
                try:
                    with open(session_file, 'r') as f:
                        session_data = json.load(f)
                        self.sessions[session_id] = session_data
                except Exception as e:
                    print(f"Error loading session {session_id}: {e}")
    
    def get_recent_sessions(self, limit: int = 10) -> List[Dict[str, Any]]:
        """Get the most recently updated sessions"""
        sessions = list(self.sessions.values())
        sessions.sort(key=lambda x: x["updated_at"], reverse=True)
        return sessions[:limit]
    
    def cleanup_old_sessions(self, max_age_days: int = 30):
        """Clean up sessions older than specified days"""
        cutoff_date = datetime.now().timestamp() - (max_age_days * 24 * 60 * 60)
        
        sessions_to_delete = []
        for session_id, session in self.sessions.items():
            session_date = datetime.fromisoformat(session["updated_at"]).timestamp()
            if session_date < cutoff_date:
                sessions_to_delete.append(session_id)
        
        for session_id in sessions_to_delete:
            self.delete_session(session_id)