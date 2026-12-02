"""
Main FastAPI Application Entrypoint
Wires up configuration, CORS middleware, global error handlers, routers, and health checks.
"""

from contextlib import asynccontextmanager
from typing import Dict, Any

from .config import settings
from .core.error_handlers import register_error_handlers
from .routers import (
    chat_router, search_router, files_router, models_router,
    orchestrator_router, memory_router, rag_router, creatorbot_router
)

try:
    from fastapi import FastAPI
    from fastapi.middleware.cors import CORSMiddleware
    from fastapi.responses import JSONResponse

    @asynccontextmanager
    async def lifespan(app: FastAPI):
        # Startup: log provider & initialize index
        print(f"🚀 Starting {settings.APP_NAME} v{settings.APP_VERSION}")
        print(f"🧠 AI Provider: {settings.AI_PROVIDER} | Default Model: {settings.DEFAULT_MODEL}")
        print(f"🔍 Semantic Embedding Engine: {settings.EMBEDDING_MODEL}")
        yield
        # Shutdown
        print("🛑 Shutting down NEXORA Core AI Chatbot Backend")

    def create_app() -> FastAPI:
        app = FastAPI(
            title=settings.APP_NAME,
            version=settings.APP_VERSION,
            description=(
                "Production-grade Python FastAPI backend for NEXORA AI.\n\n"
                "Features:\n"
                "• Multi-turn conversations with history\n"
                "• Natural language semantic search across chat history & analyzed documents\n"
                "• Extended chain-of-thought thinking traces\n"
                "• Server-Sent Events (SSE) streaming\n"
                "• Dense neural vector embeddings & cosine similarity ranking\n"
                "• Configurable AI model providers (Nexora Smart AI, OpenAI, Anthropic)"
            ),
            lifespan=lifespan,
            docs_url="/docs",
            redoc_url="/redoc"
        )

        # CORS Middleware
        app.add_middleware(
            CORSMiddleware,
            allow_origins=settings.CORS_ORIGINS,
            allow_credentials=True,
            allow_methods=["*"],
            allow_headers=["*"],
        )

        # Register uniform exception handlers
        register_error_handlers(app)

        # Include API Routers
        if chat_router:
            app.include_router(chat_router)
        if search_router:
            app.include_router(search_router)
        if files_router:
            app.include_router(files_router)
        if models_router:
            app.include_router(models_router)
        if orchestrator_router:
            app.include_router(orchestrator_router)
        if memory_router:
            app.include_router(memory_router)
        if rag_router:
            app.include_router(rag_router)
        if creatorbot_router:
            app.include_router(creatorbot_router)

        @app.get("/api", tags=["Root"])
        async def root_endpoint() -> Dict[str, Any]:
            return {
                "name": settings.APP_NAME,
                "version": settings.APP_VERSION,
                "status": "online",
                "docs": "/docs",
                "endpoints": {
                    "chat": "/api/v1/chat",
                    "stream": "/api/v1/chat/stream",
                    "conversations": "/api/v1/conversations",
                    "semantic_search": "/api/v1/search/semantic",
                    "files_analyze": "/api/v1/files/analyze",
                    "models": "/api/v1/models",
                    "orchestrator_run": "/api/v1/orchestrator/run",
                    "orchestrator_plan": "/api/v1/orchestrator/plan",
                    "orchestrator_tools": "/api/v1/orchestrator/tools",
                    "memory_context": "/api/v1/memory/context",
                    "memory_user": "/api/v1/memory/user-memories",
                    "memory_task": "/api/v1/memory/task-context",
                    "memory_knowledge": "/api/v1/memory/knowledge",
                    "rag_documents": "/api/v1/rag/documents",
                    "rag_search": "/api/v1/rag/search",
                    "rag_query": "/api/v1/rag/query"
                }
            }

        @app.get("/health", tags=["Root"])
        async def health_check() -> Dict[str, Any]:
            return {
                "status": "healthy",
                "app": settings.APP_NAME,
                "version": settings.APP_VERSION,
                "provider": settings.AI_PROVIDER
            }

        return app

    app = create_app()

except ImportError:
    # When running standalone without fastapi installed
    def create_app():
        return None
    app = None
