# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

KUADRO.AI MANEL is a mobile-first coding assistant backend built with Python FastAPI. It provides Claude Code-like functionality through a REST API, designed specifically for mobile interfaces and voice interactions. The system features swappable LLM backends and persistent conversation state.

## Core Architecture

The application follows a modular architecture with three main components:

- **`main.py`**: FastAPI application with REST endpoints
- **`llm_provider.py`**: Abstraction layer for swappable LLM backends (OpenAI, Azure OpenAI, Mock)
- **`conversation_manager.py`**: Persistent conversation state management with file-based storage
- **`file_manager.py`**: Project context awareness and file system operations

## Development Commands

### Running the Application

```bash
# Local development
python main.py --port 8001

# With specific port
python main.py --port 8000

# Docker development
docker-compose up -d

# Check Docker logs
docker-compose logs -f manel-api
```

### Dependencies

```bash
# Install requirements
pip install -r requirements.txt
```

### Health Check

```bash
# Test API health
curl -X GET http://localhost:8001/health

# Test chat endpoint
curl -X POST http://localhost:8001/chat \
  -H "Content-Type: application/json" \
  -d '{"content": "Hello MANEL"}'
```

## Configuration

The application uses environment variables defined in `.env` (copy from `.env.example`):

- **LLM_PROVIDER**: `openai`, `azure`, or `mock` (defaults to `mock` for testing)
- **OPENAI_API_KEY**: Required for OpenAI provider
- **AZURE_OPENAI_***: Required for Azure OpenAI provider
- **PORT**: Server port (default 8001)
- **CONVERSATIONS_DIR**: Storage for persistent conversations (default `./conversations`)

## Key Components

### LLM Provider System
- Abstract base class `BaseLLMProvider` for swappable backends
- Currently supports OpenAI, Azure OpenAI, and Mock providers
- Mock provider works without API keys for testing
- All providers include Portuguese personality ("Ah então!") and can respond in Portuguese or English

### Conversation Management
- UUID-based session management
- Persistent storage in JSON files under `./conversations/`
- Automatic session loading on startup
- Session cleanup functionality for old conversations

### File Operations
- Project context awareness similar to Claude Code
- Supports reading/writing files through REST API
- Intelligent project structure analysis
- Configuration file detection and parsing

### API Endpoints
- `POST /chat`: Main coding assistant endpoint with conversation history
- `GET /sessions`: List all conversation sessions
- `GET /sessions/{id}`: Get specific session details
- `POST /files/write`: Write files to disk
- `GET /files/read/{path}`: Read file contents
- `GET /health`: Service health check

## Testing and Development

No formal test suite is currently implemented. Use the Mock LLM provider for development without API keys:

```bash
# Set in .env
LLM_PROVIDER=mock
```

The Mock provider returns Portuguese/English responses without requiring external API calls.

## Mobile-First Design

This backend is specifically designed for mobile clients and voice interfaces:
- CORS enabled for cross-origin requests
- Optimized for touch and voice input patterns
- Persistent state survives app crashes and device restarts
- Project context awareness for mobile development workflows