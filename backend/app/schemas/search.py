"""
Semantic Search Schemas
Pydantic models for semantic search queries across chat history and analyzed files.
"""

from typing import List, Optional, Dict, Any
from enum import Enum

try:
    from pydantic import BaseModel, Field
except ImportError:
    class BaseModel:
        def __init__(self, **kwargs):
            for k, v in kwargs.items():
                setattr(self, k, v)
        def dict(self):
            return self.__dict__
    def Field(default=None, **kwargs):
        return default


class SearchSourceType(str, Enum):
    ALL = "all"
    CHAT = "chat"
    FILES = "files"


class SemanticSearchRequest(BaseModel):
    query: str
    limit: int = 10
    min_score: float = 0.25
    filter_source: str = "all"  # "all", "chat", "files"
    conversation_id: Optional[str] = None


class SearchResultItem(BaseModel):
    id: str
    source_type: str  # "chat_message" or "analyzed_file"
    source_id: str
    title: str
    snippet: str
    full_content: Optional[str] = None
    similarity_score: float  # Cosine similarity score between 0.0 and 1.0
    metadata: Dict[str, Any]
    matched_timestamp: str


class SemanticSearchResponse(BaseModel):
    query: str
    total_results: int
    results: List[SearchResultItem]
    search_time_ms: float
    embedding_model: str
