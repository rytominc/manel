"""
KUADRO.AI MANEL - Mobile-First Coding Assistant
Backend API Server
"""
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional, Dict, Any
import uvicorn

from llm_provider import LLMProvider
from conversation_manager import ConversationManager
from file_manager import FileManager

app = FastAPI(
    title="KUADRO.AI MANEL",
    description="Mobile-first coding assistant with LLM backend",
    version="1.0.0"
)

# CORS for mobile clients
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Configure for production
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Core components
llm_provider = LLMProvider()
conversation_manager = ConversationManager()
file_manager = FileManager()


class ChatMessage(BaseModel):
    content: str
    session_id: Optional[str] = None
    project_path: Optional[str] = None


class ChatResponse(BaseModel):
    response: str
    session_id: str
    metadata: Dict[str, Any] = {}


class FileRequest(BaseModel):
    file_path: str
    content: str


class FileResponse(BaseModel):
    success: bool
    message: str
    file_path: str


@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {"status": "healthy", "service": "KUADRO.AI MANEL"}


@app.post("/chat", response_model=ChatResponse)
async def chat_endpoint(message: ChatMessage):
    """Main chat endpoint - like CC's core functionality"""
    try:
        # Get or create session
        session_id = message.session_id or conversation_manager.create_session()
        
        # Get project context if provided
        project_context = None
        if message.project_path:
            project_context = await file_manager.get_project_context(message.project_path)
        
        # Get conversation history
        conversation_history = conversation_manager.get_conversation(session_id)
        
        # Call LLM
        response = await llm_provider.complete(
            message=message.content,
            conversation_history=conversation_history,
            project_context=project_context
        )
        
        # Save to conversation
        conversation_manager.add_message(session_id, message.content, response)
        
        return ChatResponse(
            response=response,
            session_id=session_id,
            metadata={"project_path": message.project_path}
        )
        
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/sessions")
async def list_sessions():
    """List all active sessions"""
    return conversation_manager.list_sessions()


@app.get("/sessions/{session_id}")
async def get_session(session_id: str):
    """Get session details"""
    conversation = conversation_manager.get_conversation(session_id)
    if not conversation:
        raise HTTPException(status_code=404, detail="Session not found")
    return {"session_id": session_id, "conversation": conversation}


@app.post("/files/write", response_model=FileResponse)
async def write_file(file_request: FileRequest):
    """Write content to a file"""
    try:
        success = await file_manager.write_file(file_request.file_path, file_request.content)
        if success:
            return FileResponse(
                success=True,
                message=f"File written successfully to {file_request.file_path}",
                file_path=file_request.file_path
            )
        else:
            raise HTTPException(status_code=500, detail="Failed to write file")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/files/read/{file_path:path}")
async def read_file(file_path: str):
    """Read content from a file"""
    try:
        content = await file_manager.read_file(file_path)
        if content is not None:
            return {"file_path": file_path, "content": content}
        else:
            raise HTTPException(status_code=404, detail="File not found or cannot be read")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, default=8001, help="Port to run the server on")
    args = parser.parse_args()
    
    uvicorn.run(app, host="0.0.0.0", port=args.port)