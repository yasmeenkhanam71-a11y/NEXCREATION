"""
RAG System Schemas
Data models for Document Ingestion, Vector Search, Permission Controls,
Chunk Citations, and Grounded Question Answering.
"""

from typing import List, Dict, Any, Optional
from datetime import datetime, timezone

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


class DocumentMetadata(BaseModel):
    filename: str
    file_type: str
    file_size_bytes: int
    owner_id: str = "default_user"
    visibility: str = "public"  # 'public', 'shared', 'private'
    allowed_users: List[str] = []
    allowed_roles: List[str] = []
    tags: List[str] = []
    extra: Dict[str, Any] = {}


class DocumentUploadRequest(BaseModel):
    filename: str
    content_text: Optional[str] = None
    content_base64: Optional[str] = None
    owner_id: str = "default_user"
    visibility: str = "public"
    allowed_users: List[str] = []
    allowed_roles: List[str] = []
    tags: List[str] = []
    extra_metadata: Dict[str, Any] = {}


class DocumentResponse(BaseModel):
    id: str
    filename: str
    file_type: str
    file_size_bytes: int
    chunks_count: int
    owner_id: str
    visibility: str
    allowed_users: List[str]
    allowed_roles: List[str]
    tags: List[str]
    created_at: str
    metadata: Dict[str, Any]


class RetrievedChunkCitation(BaseModel):
    document_id: str
    filename: str
    chunk_index: int
    similarity_score: float
    excerpt: str
    section_title: Optional[str] = None
    page_or_row: Optional[str] = None
    citation_id: str = ""


class RAGSearchRequest(BaseModel):
    query: str
    user_id: str = "default_user"
    user_roles: List[str] = []
    top_k: int = 4
    min_score: float = 0.15
    filter_document_id: Optional[str] = None


class RAGSearchResponse(BaseModel):
    query: str
    total_results: int
    results: List[RetrievedChunkCitation]


class RAGQueryRequest(BaseModel):
    query: str
    user_id: str = "default_user"
    user_roles: List[str] = []
    top_k: int = 4
    min_score: float = 0.15
    filter_document_id: Optional[str] = None
    model: Optional[str] = None
    temperature: float = 0.3


class RAGQueryResponse(BaseModel):
    query: str
    retrieved_citations: List[RetrievedChunkCitation]
    retrieved_context_summary: str
    generated_answer: str
    grounded_mode: bool
    processing_time_ms: float
    model_used: str


class RAGSearchHistoryItem(BaseModel):
    id: str
    user_id: str
    query: str
    search_type: str  # 'search' or 'query'
    top_k: int
    min_score: float
    total_results: int
    filter_document_id: Optional[str] = None
    created_at: str
    last_run_at: str
    run_count: int = 1


class RAGHistoryListResponse(BaseModel):
    items: List[RAGSearchHistoryItem]
    total_count: int


class RAGRerunResponse(BaseModel):
    history_item: RAGSearchHistoryItem
    search_result: Optional[RAGSearchResponse] = None
    query_result: Optional[RAGQueryResponse] = None


class ChunkSentiment(BaseModel):
    chunk_index: int
    document_id: str
    filename: str
    section_title: Optional[str] = None
    sentiment_label: str  # 'positive', 'neutral', 'negative'
    sentiment_score: float  # -1.0 to +1.0
    confidence: float  # 0.0 to 1.0
    relevance_score: float
    keywords: List[str] = []
    excerpt: str


class DocumentSentimentSummary(BaseModel):
    document_id: str
    filename: str
    total_chunks: int
    positive_count: int
    neutral_count: int
    negative_count: int
    average_sentiment: float
    predominant_sentiment: str


class SentimentTrendPoint(BaseModel):
    point_index: int
    label: str
    sentiment_score: float
    relevance_score: float
    sentiment_label: str
    filename: str


class RAGAnalyticsResponse(BaseModel):
    query: str
    total_chunks_analyzed: int
    sentiment_distribution: Dict[str, int]  # positive, neutral, negative counts
    average_sentiment_score: float
    overall_sentiment_label: str
    document_summaries: List[DocumentSentimentSummary]
    trend_points: List[SentimentTrendPoint]
    chunk_sentiments: List[ChunkSentiment]
    visualization_url: str = ""

