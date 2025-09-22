# KUADRO.AI MANEL

## The Future of Mobile-First Coding

**MANEL** is not just another coding assistant. It's a complete reimagining of how developers interact with AI in a mobile-first world.

### Why MANEL Exists

Claude Code is brilliant, but it was built for desktops. We need something **born mobile**. Something designed for voice commands while driving. Something that understands that the future of development isn't sitting at a desk—it's coding anywhere, anytime, with any interface.

### The Vision

- **Mobile-First**: Designed for touch, voice, and eventually holographic interfaces
- **LLM Agnostic**: Switch between OpenAI, Azure, Anthropic, or local models
- **Voice Native**: Code by talking while driving to work
- **Persistent State**: Conversations survive everything—app crashes, phone restarts, carrier pigeons
- **Project Aware**: Understands your entire codebase, not just snippets
- **Holographic Ready**: Built for the spatial computing future

### What MANEL Does

Everything Claude Code does, but **mobile-first**:

- **Intelligent Code Assistance**: Write, debug, refactor, explain
- **Project Context**: Reads your entire codebase
- **File Operations**: Create, edit, delete files
- **Shell Integration**: Execute commands on your behalf
- **Multi-Model Support**: Choose your LLM backend
- **Persistent Conversations**: Pick up exactly where you left off

### Architecture Philosophy

```
Mobile Device → Voice/Touch → MANEL API → Swappable LLM → Your Code
```

**Three Core Principles:**

1. **Mobile is the primary interface** (not an afterthought)
2. **LLM backends are swappable** (vendor independence)
3. **State persists across everything** (seamless experience)

### Current Stack

- **Backend**: Python FastAPI (fast, simple, proven)
- **LLM Layer**: Abstracted (OpenAI, Azure, future: Anthropic, local models)
- **State**: Persistent conversation management
- **Future Frontend**: React Native (share code across platforms)
- **Future Interface**: Holographic spatial computing ready

### What Makes MANEL Different

**Not Another ChatGPT Wrapper**: MANEL understands your entire project context, maintains persistent state, and can perform file operations.

**Not Another Claude Code Clone**: MANEL is built mobile-first from day one, with voice as a primary interface.

**Not Another Desktop Tool**: MANEL assumes you're mobile, maybe driving, definitely not at a desk.

### The KUADRO.AI Vision

MANEL is the first component of **KUADRO.AI**—a spatial computing platform for developers. We're building toward a future where you code in 3D space, with AI assistants that understand context, gesture, and voice.

**Today**: Mobile coding assistant  
**Tomorrow**: Holographic development environment  
**Future**: Spatial programming in mixed reality

### Getting Started

#### Local Development

```bash
# Install dependencies
pip install -r requirements.txt

# Set up your LLM backend
cp .env.example .env
# Add your OpenAI/Azure keys to .env

# Start MANEL
python main.py --port 8001

# Test the API
curl -X GET http://localhost:8001/health
curl -X POST http://localhost:8001/chat \
  -H "Content-Type: application/json" \
  -d '{"content": "Hello MANEL, help me write a Python function"}'
```

#### Production Deployment (Docker)

```bash
# Build and run with Docker Compose
cp .env.example .env
# Configure your API keys in .env
docker-compose up -d

# Check status
docker-compose logs -f manel-api
```

#### Deploy to omanel.ai

```bash
# Your production domain is ready!
# Point omanel.ai to your Docker container
# SSL termination via reverse proxy (nginx/traefik)
```

### API Overview

**Core Endpoint**: `POST /chat`
- Send any coding question or request
- Include project context automatically
- Get intelligent, actionable responses

**Session Management**: `GET /sessions`
- List all conversation sessions
- Resume any previous conversation
- State persists across restarts

**Health Check**: `GET /health`
- Verify MANEL is running
- Check LLM backend connectivity

### Roadmap

**Phase 1**: Core Backend ✓ (We are here)
- LLM abstraction layer
- Conversation management
- Project context awareness

**Phase 2**: Mobile Client
- React Native app
- Voice interface
- Touch-optimized UX

**Phase 3**: Advanced Features
- MCP server integration
- Local model support
- Collaborative sessions

**Phase 4**: Spatial Computing
- Holographic interface
- Gesture controls
- 3D code visualization

### Why This Matters

The future of development isn't tied to a desk. It's mobile, voice-driven, and context-aware. MANEL is the bridge between today's desktop-centric tools and tomorrow's spatial computing interfaces.

**We're not just building a better coding assistant—we're building the foundation for how developers will work in the next decade.**

---

*OMANEL.AI - O Manel que te ajuda a programar em qualquer lugar.*

*Because the best code is written anywhere but at a desk.*