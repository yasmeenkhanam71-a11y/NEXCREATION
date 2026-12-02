# NEXORA Core AI Chatbot & Semantic Search Backend

Production-grade **FastAPI** Python backend powering the core AI chatbot and natural language semantic search across stored chat history and analyzed files.

## 🚀 Key Features

- **FastAPI Architecture**: Clean, asynchronous, modular REST API with automatic OpenAPI interactive documentation (`/docs`).
- **Natural Language Semantic Search**: Dense vector embeddings and cosine similarity ranking across all stored conversations and analyzed documents (PDF, code, datasets).
- **Multi-Turn Conversations**: State-aware session management preserving context and turn history across user and model messages.
- **Configurable AI Providers**: Native support for Nexora Smart AI (`gemini-3.5-flash`, `gemini-3.1-pro-preview`), OpenAI, Anthropic, or local testing providers.
- **Extended Chain-of-Thought Reasoning**: Extracts and streams `<think>...</think>` cognitive traces before delivering the final structured answer.
- **Real-Time Streaming**: Server-Sent Events (SSE) streaming endpoint (`/api/v1/chat/stream`).
- **Extensible Modular Foundation**: Cleanly separated into `schemas`, `services`, `routers`, and `core` to easily connect to future RAG vector databases, autonomous tools, plugins, image/video generation, and memory stores.

---

## 📁 Architecture Directory Structure

```
backend/
├── main.py                     # Root execution entrypoint
├── requirements.txt            # Python dependencies
├── .env.example                # Environment variables template
├── README.md                   # Documentation & setup guide
├── app/
│   ├── config.py               # Settings & environment configuration
│   ├── main.py                 # FastAPI application factory & lifespan
│   ├── core/
│   │   ├── exceptions.py       # Domain-specific custom exceptions
│   │   └── error_handlers.py   # Global error handling and JSON envelopes
│   ├── schemas/
│   │   ├── chat.py             # ChatRequest, ChatResponse, StreamChunk, Conversation
│   │   ├── search.py           # SemanticSearchRequest, SemanticSearchResponse, SearchResultItem
│   │   └── file.py             # AnalyzedFileCreate, AnalyzedFileResponse, FileChunk
│   ├── services/
│   │   ├── ai_service.py       # Multi-provider AI interface & NeuralSemanticEmbedder
│   │   ├── chat_service.py     # Multi-turn conversation sessions & auto-indexing
│   │   ├── semantic_search_service.py # Vector indexing & cosine similarity search engine
│   │   └── file_service.py     # Document analysis, semantic chunking & storage
│   └── routers/
│       ├── chat.py             # /api/v1/chat, /api/v1/chat/stream, /api/v1/conversations
│       ├── search.py           # /api/v1/search/semantic (POST & GET)
│       ├── files.py            # /api/v1/files/analyze, /api/v1/files
│       └── models.py           # /api/v1/models
└── tests/
    ├── test_ai_service.py      # Embedding & model completion unit tests
    ├── test_chat_service.py    # Multi-turn conversation tracking tests
    └── test_semantic_search.py # Natural language semantic search query tests
```

---

## 🛠️ Quickstart & Setup

### 1. Install Dependencies
```bash
cd backend
pip install -r requirements.txt
```

### 2. Configure Environment
```bash
cp .env.example .env
# Edit .env with your GEMINI_API_KEY
```

### 3. Run Development Server
```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

Interactive API documentation will be available at:
- Swagger UI: `http://localhost:8000/docs`
- ReDoc: `http://localhost:8000/redoc`

---

## 🧪 Running Tests

The test suite runs with standard Python `unittest` or `pytest`:
```bash
# Using Python standard unittest:
python3 -m unittest discover -s tests -p "test_*.py"

# Or using pytest:
pytest
```

---

## 📡 API Endpoints Overview

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/chat` | Multi-turn chat completion with history & thinking |
| `POST` | `/api/v1/chat/stream` | Server-Sent Events (SSE) streaming response |
| `GET` | `/api/v1/conversations` | List all stored conversations |
| `GET` | `/api/v1/conversations/{id}` | Get full conversation turn history |
| `DELETE` | `/api/v1/conversations/{id}` | Delete conversation & purge from search index |
| `POST` | `/api/v1/search/semantic` | Natural language query across chats & files |
| `GET` | `/api/v1/search/semantic` | Quick semantic query via GET parameters |
| `POST` | `/api/v1/files/analyze` | Submit and analyze document, auto-chunk & index |
| `GET` | `/api/v1/files` | List all analyzed documents |
| `GET` | `/api/v1/files/{id}` | Get analyzed document details & chunks |
| `GET` | `/api/v1/models` | List available models & active provider |
| `GET` | `/health` | Health check endpoint |
