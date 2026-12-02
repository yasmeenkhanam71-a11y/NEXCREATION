"""
Analyzed File Schemas
Pydantic models for analyzing, chunking, and storing documents.
"""

from typing import List, Optional, Dict, Any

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


class AnalyzedFileCreate(BaseModel):
    filename: str
    content: str
    file_type: str = "text"  # "text", "pdf", "code", "csv", "json", "markdown"
    summary: Optional[str] = None
    tags: List[str] = []
    metadata: Optional[Dict[str, Any]] = None


class FileChunk(BaseModel):
    chunk_index: int
    text: str
    token_estimate: int


class AnalyzedFileResponse(BaseModel):
    id: str
    filename: str
    file_type: str
    content_length: int
    summary: str
    tags: List[str]
    chunks_count: int
    created_at: str
    metadata: Dict[str, Any]
