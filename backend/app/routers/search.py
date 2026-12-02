"""
Semantic Search Router
Provides natural language semantic querying across stored chat history and analyzed files.
"""

from typing import Optional
from ..schemas.search import (
    SemanticSearchRequest,
    SemanticSearchResponse,
)
from ..services.semantic_search_service import semantic_search_service

try:
    from fastapi import APIRouter, Query

    router = APIRouter(prefix="/api/v1/search", tags=["Semantic Search"])

    @router.post(
        "/semantic",
        response_model=SemanticSearchResponse,
        summary="Search across all chat history and analyzed files using natural language"
    )
    async def semantic_search(request: SemanticSearchRequest):
        """
        Executes a dense vector semantic similarity search across:
        - Stored multi-turn chat messages (user questions and AI answers)
        - Analyzed documents, PDFs, code files, and research texts

        Returns ranked results with cosine similarity scores and highlighted context snippets.
        """
        return await semantic_search_service.search(request)

    @router.get(
        "/semantic",
        response_model=SemanticSearchResponse,
        summary="Quick semantic query via GET parameters"
    )
    async def semantic_search_get(
        query: str = Query(..., description="Natural language search query"),
        limit: int = Query(10, ge=1, le=50, description="Max results to return"),
        min_score: float = Query(0.20, ge=0.0, le=1.0, description="Minimum cosine similarity score"),
        source: str = Query("all", regex="^(all|chat|files)$", description="Filter source: all, chat, or files"),
        conversation_id: Optional[str] = Query(None, description="Optional conversation ID to restrict search to")
    ):
        """
        Convenience GET endpoint for semantic search directly from browser or client components.
        """
        request = SemanticSearchRequest(
            query=query,
            limit=limit,
            min_score=min_score,
            filter_source=source,
            conversation_id=conversation_id
        )
        return await semantic_search_service.search(request)

except ImportError:
    router = None
