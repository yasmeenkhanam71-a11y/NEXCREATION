"""
Chat Router
Endpoints for multi-turn conversations, history management, and Server-Sent Events (SSE) streaming.
"""

import json
from typing import List
from ..schemas.chat import (
    ChatRequest,
    ChatResponse,
    ConversationResponse,
    StreamChunk,
)
from ..services.chat_service import chat_service

try:
    from fastapi import APIRouter, HTTPException, Depends
    from fastapi.responses import StreamingResponse

    router = APIRouter(prefix="/api/v1", tags=["Chat & Conversations"])

    @router.post("/chat", response_model=ChatResponse, summary="Send message and get complete response")
    async def send_chat_message(request: ChatRequest):
        """
        Sends a user message in a multi-turn conversation.
        The conversation history is maintained and automatically indexed for semantic search.
        """
        return await chat_service.process_chat(request)

    @router.post("/chat/stream", summary="Stream AI response using Server-Sent Events (SSE)")
    async def stream_chat_message(request: ChatRequest):
        """
        Streams response chunks in real-time.
        Emits 'thought' chunks (extended reasoning) followed by 'content' chunks.
        """
        async def event_generator():
            async for chunk in chat_service.stream_chat(request):
                # Standard SSE data payload
                data = json.dumps({
                    "conversation_id": chunk.conversation_id,
                    "type": chunk.type,
                    "chunk": chunk.chunk,
                    "timestamp": chunk.timestamp
                })
                yield f"data: {data}\n\n"

        return StreamingResponse(
            event_generator(),
            media_type="text/event-stream",
            headers={
                "Cache-Control": "no-cache",
                "Connection": "keep-alive",
                "X-Accel-Buffering": "no"
            }
        )

    @router.get("/conversations", response_model=List[ConversationResponse], summary="List all conversations")
    async def list_conversations():
        """Returns all multi-turn conversations sorted by latest activity."""
        return await chat_service.list_conversations()

    @router.get("/conversations/{conversation_id}", response_model=ConversationResponse, summary="Get conversation details")
    async def get_conversation(conversation_id: str):
        """Returns the full message history and metadata for a conversation."""
        return await chat_service.get_conversation(conversation_id)

    @router.delete("/conversations/{conversation_id}", summary="Delete conversation and remove from search index")
    async def delete_conversation(conversation_id: str):
        """Deletes a conversation and removes all associated turns from the vector index."""
        success = await chat_service.delete_conversation(conversation_id)
        return {"success": success, "message": f"Conversation '{conversation_id}' deleted."}

except ImportError:
    # Fallback placeholder router when fastapi is not yet imported
    class APIRouter:
        pass
    router = None
