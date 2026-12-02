"""
Memory System Schemas
Data models for Conversation Context, User-Approved Long-Term Memory,
Temporary Task Context, Knowledge Base, and Privacy Audits.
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


class UserMemoryItem(BaseModel):
    id: str
    user_id: str
    category: str = "general"
    fact: str
    source_conversation_id: Optional[str] = None
    is_approved: bool = False
    sensitivity_level: str = "normal"
    created_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())
    updated_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())


class ProposeMemoryRequest(BaseModel):
    user_id: str = "default_user"
    category: str = "general"
    fact: str
    source_conversation_id: Optional[str] = None
    auto_approve: bool = False


class ApproveMemoryRequest(BaseModel):
    approved: bool = True
    edited_fact: Optional[str] = None


class TemporaryTaskContext(BaseModel):
    task_id: str
    session_id: Optional[str] = None
    variables: Dict[str, Any] = {}
    scratchpad: Optional[str] = None
    ttl_seconds: int = 3600
    created_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())
    expires_at: Optional[str] = None


class SaveTaskContextRequest(BaseModel):
    task_id: str
    session_id: Optional[str] = None
    variables: Dict[str, Any] = {}
    scratchpad: Optional[str] = None
    ttl_seconds: int = 3600


class KnowledgeBaseItem(BaseModel):
    id: str
    title: str
    content: str
    category: str = "general"
    tags: List[str] = []
    source: str = "manual"
    created_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())
    updated_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())


class AddKnowledgeRequest(BaseModel):
    title: str
    content: str
    category: str = "general"
    tags: List[str] = []
    source: str = "manual"


class SearchKnowledgeRequest(BaseModel):
    query: str
    category: Optional[str] = None
    limit: int = 5


class ConversationContext(BaseModel):
    conversation_id: str
    user_id: str
    recent_messages: List[Dict[str, Any]] = []
    rolling_summary: Optional[str] = None
    total_messages_count: int = 0
    window_size: int = 10


class ContextRetrievalRequest(BaseModel):
    user_id: str = "default_user"
    conversation_id: Optional[str] = None
    query: Optional[str] = None
    task_id: Optional[str] = None
    include_knowledge: bool = True
    include_long_term_memory: bool = True


class AssembledMemoryContext(BaseModel):
    user_id: str
    conversation_id: Optional[str] = None
    task_id: Optional[str] = None
    rolling_summary: Optional[str] = None
    recent_messages: List[Dict[str, Any]] = []
    user_approved_memories: List[UserMemoryItem] = []
    temporary_task_context: Optional[Dict[str, Any]] = None
    relevant_knowledge: List[KnowledgeBaseItem] = []
    formatted_system_prompt: str = ""
    privacy_filtered_count: int = 0


class PrivacyScanResult(BaseModel):
    is_safe: bool = True
    flagged_categories: List[str] = []
    redacted_text: str = ""
    rejection_reason: Optional[str] = None


class MemoryExportResponse(BaseModel):
    user_id: str
    total_approved_memories: int
    exported_at: str
    memories: List[UserMemoryItem]
