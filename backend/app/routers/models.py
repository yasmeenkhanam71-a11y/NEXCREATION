"""
Models Router
Lists available frontier models, embedding engines, and active AI provider configurations.
"""

from typing import List, Dict, Any
from ..config import settings

try:
    from fastapi import APIRouter

    router = APIRouter(prefix="/api/v1/models", tags=["AI Models & Providers"])

    AVAILABLE_MODELS = [
        {
            "id": "gemini-3.5-flash",
            "name": "Nexora Smart AI",
            "provider": "Nexora Labs",
            "type": "chat",
            "context_window": "1,000,000 Tokens",
            "description": "High-speed multimodal intelligence with sub-second response times.",
            "is_default": True
        },
        {
            "id": "gemini-3.1-pro-preview",
            "name": "Nexora Smart AI Pro (Reasoning)",
            "provider": "Nexora Labs",
            "type": "reasoning",
            "context_window": "2,000,000 Tokens",
            "description": "Deep extended chain-of-thought, complex mathematics, and multi-step reasoning.",
            "is_default": False
        },
        {
            "id": "gemini-embedding-2-preview",
            "name": "Nexora Embedding",
            "provider": "Nexora Labs",
            "type": "embedding",
            "context_window": "384-dimensional dense vectors",
            "description": "State-of-the-art semantic vector representation for cross-lingual search.",
            "is_default": False
        }
    ]

    @router.get("", summary="List available AI models and active provider configuration")
    async def list_models() -> Dict[str, Any]:
        return {
            "active_provider": settings.AI_PROVIDER,
            "default_model": settings.DEFAULT_MODEL,
            "reasoning_model": settings.REASONING_MODEL,
            "embedding_model": settings.EMBEDDING_MODEL,
            "models": AVAILABLE_MODELS
        }

except ImportError:
    router = None
