"""
Chat Service
Manages multi-turn conversation sessions, conversation history, system instructions,
and coordinates with the AI provider and semantic search indexing.
"""

import uuid
from typing import List, Dict, Any, Optional, AsyncGenerator
from datetime import datetime, timezone

from ..schemas.chat import (
    ChatMessage,
    ChatRequest,
    ChatResponse,
    ConversationResponse,
    StreamChunk,
)
from ..core.exceptions import ConversationNotFoundException, ValidationException
from .ai_service import AIServiceFactory
from .semantic_search_service import semantic_search_service
from .memory_service import memory_service


class ConversationRecord:
    def __init__(self, conv_id: str, title: str, system_instruction: Optional[str] = None):
        self.id = conv_id
        self.title = title
        self.system_instruction = system_instruction
        self.messages: List[ChatMessage] = []
        now = datetime.now(timezone.utc).isoformat()
        self.created_at = now
        self.updated_at = now


class ChatService:
    def __init__(self):
        self._conversations: Dict[str, ConversationRecord] = {}
        self._ai_provider = AIServiceFactory.get_provider()

    async def get_or_create_conversation(
        self,
        conversation_id: Optional[str] = None,
        initial_title: Optional[str] = None,
        system_instruction: Optional[str] = None
    ) -> ConversationRecord:
        """Retrieves an existing conversation or creates a new one."""
        if conversation_id and conversation_id in self._conversations:
            conv = self._conversations[conversation_id]
            if system_instruction and not conv.system_instruction:
                conv.system_instruction = system_instruction
            return conv

        new_id = conversation_id or f"conv_{uuid.uuid4().hex[:12]}"
        title = initial_title or "New Conversation"
        conv = ConversationRecord(conv_id=new_id, title=title, system_instruction=system_instruction)
        self._conversations[new_id] = conv
        return conv

    async def list_conversations(self) -> List[ConversationResponse]:
        """Lists all conversations ordered by last update."""
        records = sorted(
            self._conversations.values(),
            key=lambda c: c.updated_at,
            reverse=True
        )
        return [
            ConversationResponse(
                id=c.id,
                title=c.title,
                system_instruction=c.system_instruction,
                messages=c.messages,
                created_at=c.created_at,
                updated_at=c.updated_at,
                message_count=len(c.messages)
            )
            for c in records
        ]

    async def get_conversation(self, conversation_id: str) -> ConversationResponse:
        """Gets a specific conversation by ID."""
        if conversation_id not in self._conversations:
            raise ConversationNotFoundException(conversation_id)
        c = self._conversations[conversation_id]
        return ConversationResponse(
            id=c.id,
            title=c.title,
            system_instruction=c.system_instruction,
            messages=c.messages,
            created_at=c.created_at,
            updated_at=c.updated_at,
            message_count=len(c.messages)
        )

    async def delete_conversation(self, conversation_id: str) -> bool:
        """Deletes a conversation and removes its messages from the semantic search index."""
        if conversation_id not in self._conversations:
            raise ConversationNotFoundException(conversation_id)

        del self._conversations[conversation_id]
        await semantic_search_service.remove_conversation(conversation_id)
        return True

    async def process_chat(self, request: ChatRequest) -> ChatResponse:
        """
        Processes a multi-turn chat request non-streaming.
        Saves user and model messages to history and auto-indexes for semantic search.
        """
        if not request.message or not request.message.strip():
            raise ValidationException("Message text cannot be empty.")

        conv = await self.get_or_create_conversation(
            conversation_id=request.conversation_id,
            system_instruction=request.system_instruction
        )

        now = datetime.now(timezone.utc).isoformat()
        user_msg = ChatMessage(
            role="user",
            content=request.message.strip(),
            timestamp=now,
            metadata=request.metadata
        )
        conv.messages.append(user_msg)

        # Update title automatically if it was default
        if conv.title == "New Conversation" and len(conv.messages) <= 2:
            conv.title = request.message.strip()[:40]

        # Index user message for semantic search
        await semantic_search_service.index_chat_message(
            conversation_id=conv.id,
            message_id=f"msg_{len(conv.messages)}_{uuid.uuid4().hex[:6]}",
            role="user",
            content=user_msg.content,
            timestamp=now,
            conversation_title=conv.title
        )

        # Record in Memory Service (with privacy guard & rolling summary management)
        await memory_service.conversations.add_message(
            conversation_id=conv.id,
            user_id="default_user",
            role="user",
            content=user_msg.content,
            title=conv.title
        )

        # Retrieve assembled memory context (approved memories, knowledge base, earlier summary)
        memory_ctx = await memory_service.assemble_context(
            user_id="default_user",
            conversation_id=conv.id,
            query=user_msg.content
        )

        base_sys = conv.system_instruction or request.system_instruction or ""
        if memory_ctx.formatted_system_prompt:
            combined_instruction = f"{base_sys}\n\n{memory_ctx.formatted_system_prompt}".strip()
        else:
            combined_instruction = base_sys

        # Send multi-turn history to AI model
        response_data = await self._ai_provider.generate_response(
            messages=conv.messages,
            system_instruction=combined_instruction,
            model=request.model,
            temperature=request.temperature,
            max_tokens=request.max_tokens,
            include_thinking=request.include_thinking
        )

        model_now = datetime.now(timezone.utc).isoformat()
        model_msg = ChatMessage(
            role="model",
            content=response_data.get("content", ""),
            timestamp=model_now,
            thought_trace=response_data.get("thinking_trace")
        )
        conv.messages.append(model_msg)
        conv.updated_at = model_now

        # Record assistant reply in Memory Service
        await memory_service.conversations.add_message(
            conversation_id=conv.id,
            user_id="default_user",
            role="model",
            content=model_msg.content,
            title=conv.title
        )

        # Index AI response for semantic search
        await semantic_search_service.index_chat_message(
            conversation_id=conv.id,
            message_id=f"msg_{len(conv.messages)}_{uuid.uuid4().hex[:6]}",
            role="model",
            content=model_msg.content,
            timestamp=model_now,
            conversation_title=conv.title
        )

        return ChatResponse(
            conversation_id=conv.id,
            message=model_msg,
            thinking_trace=response_data.get("thinking_trace"),
            model_used=response_data.get("model_used", request.model or "default"),
            provider_used=response_data.get("provider", "ai-provider"),
            tokens_estimate=response_data.get("usage"),
            created_at=model_now
        )

    async def stream_chat(self, request: ChatRequest) -> AsyncGenerator[StreamChunk, None]:
        """
        Streams AI response chunks via async generator.
        Accumulates final response into conversation history and indexes for semantic search.
        """
        if not request.message or not request.message.strip():
            raise ValidationException("Message text cannot be empty.")

        conv = await self.get_or_create_conversation(
            conversation_id=request.conversation_id,
            system_instruction=request.system_instruction
        )

        now = datetime.now(timezone.utc).isoformat()
        user_msg = ChatMessage(
            role="user",
            content=request.message.strip(),
            timestamp=now,
            metadata=request.metadata
        )
        conv.messages.append(user_msg)

        if conv.title == "New Conversation" and len(conv.messages) <= 2:
            conv.title = request.message.strip()[:40]

        await semantic_search_service.index_chat_message(
            conversation_id=conv.id,
            message_id=f"msg_{len(conv.messages)}_{uuid.uuid4().hex[:6]}",
            role="user",
            content=user_msg.content,
            timestamp=now,
            conversation_title=conv.title
        )

        accumulated_content = []
        thought_trace = []

        async for chunk_info in self._ai_provider.stream_response(
            messages=conv.messages,
            system_instruction=conv.system_instruction or request.system_instruction,
            model=request.model,
            temperature=request.temperature,
            max_tokens=request.max_tokens,
            include_thinking=request.include_thinking
        ):
            c_type = chunk_info.get("type", "content")
            chunk_str = chunk_info.get("chunk", "")

            if c_type == "content":
                accumulated_content.append(chunk_str)
            elif c_type == "thought":
                thought_trace.append(chunk_str)

            yield StreamChunk(
                conversation_id=conv.id,
                type=c_type,
                chunk=chunk_str,
                timestamp=chunk_info.get("timestamp", datetime.now(timezone.utc).isoformat())
            )

        # Store complete model message
        final_content = "".join(accumulated_content)
        final_thought = "".join(thought_trace) if thought_trace else None
        model_now = datetime.now(timezone.utc).isoformat()

        model_msg = ChatMessage(
            role="model",
            content=final_content,
            timestamp=model_now,
            thought_trace=final_thought
        )
        conv.messages.append(model_msg)
        conv.updated_at = model_now

        await semantic_search_service.index_chat_message(
            conversation_id=conv.id,
            message_id=f"msg_{len(conv.messages)}_{uuid.uuid4().hex[:6]}",
            role="model",
            content=model_msg.content,
            timestamp=model_now,
            conversation_title=conv.title
        )


# Global singleton instance for injection
chat_service = ChatService()
