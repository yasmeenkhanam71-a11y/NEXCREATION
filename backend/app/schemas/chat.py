"""
Chat Schemas
Pydantic models for chat requests, responses, conversation history, and streaming chunks.
"""

from typing import List, Optional, Dict, Any
from enum import Enum
from datetime import datetime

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


class MessageRole(str, Enum):
    USER = "user"
    MODEL = "model"
    SYSTEM = "system"


class ChatMessage(BaseModel):
    role: str
    content: str
    timestamp: Optional[str] = None
    metadata: Optional[Dict[str, Any]] = None
    thought_trace: Optional[str] = None


class ChatRequest(BaseModel):
    message: str
    conversation_id: Optional[str] = None
    system_instruction: Optional[str] = None
    model: Optional[str] = None
    provider: Optional[str] = None
    temperature: Optional[float] = None
    max_tokens: Optional[int] = None
    stream: bool = False
    include_thinking: bool = True
    metadata: Optional[Dict[str, Any]] = None


class ChatResponse(BaseModel):
    conversation_id: str
    message: ChatMessage
    thinking_trace: Optional[str] = None
    model_used: str
    provider_used: str
    tokens_estimate: Optional[Dict[str, int]] = None
    created_at: str


class StreamChunk(BaseModel):
    conversation_id: str
    type: str  # "thought", "content", "done", "error"
    chunk: str
    timestamp: str


class ConversationCreate(BaseModel):
    title: Optional[str] = None
    system_instruction: Optional[str] = None
    metadata: Optional[Dict[str, Any]] = None


class ConversationResponse(BaseModel):
    id: str
    title: str
    system_instruction: Optional[str] = None
    messages: List[ChatMessage]
    created_at: str
    updated_at: str
    message_count: int
