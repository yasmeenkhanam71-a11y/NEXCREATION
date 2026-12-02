"""
Memory Router
REST API endpoints for managing the 4 memory subsystems:
Conversation Context, User-Approved Long-Term Memory, Temporary Task Context, and Knowledge Base.
"""

from typing import List, Dict, Any, Optional
from ..schemas.memory import (
    UserMemoryItem,
    ProposeMemoryRequest,
    ApproveMemoryRequest,
    TemporaryTaskContext,
    SaveTaskContextRequest,
    KnowledgeBaseItem,
    AddKnowledgeRequest,
    ConversationContext,
    AssembledMemoryContext,
    MemoryExportResponse,
    PrivacyScanResult,
)
from ..services.memory_service import memory_service
from ..services.privacy_guard import privacy_guard

try:
    from fastapi import APIRouter, HTTPException, Query, Body

    router = APIRouter(prefix="/api/v1/memory", tags=["Memory System"])

    # =========================================================================
    # 1. Assembled Context
    # =========================================================================

    @router.get(
        "/context",
        response_model=AssembledMemoryContext,
        summary="Retrieve assembled multi-layer memory context"
    )
    async def get_assembled_context(
        user_id: str = Query("default_user", description="User identifier"),
        conversation_id: Optional[str] = Query(None, description="Conversation session ID"),
        query: Optional[str] = Query(None, description="Current user query for knowledge ranking"),
        task_id: Optional[str] = Query(None, description="Optional active task ID")
    ):
        """Assembles context across Conversation History, Approved Long-Term Memory, Task Context, and Knowledge Base."""
        return await memory_service.assemble_context(
            user_id=user_id,
            conversation_id=conversation_id,
            query=query,
            task_id=task_id
        )

    # =========================================================================
    # 2. User-Approved Long-Term Memory
    # =========================================================================

    @router.get(
        "/user-memories",
        response_model=List[UserMemoryItem],
        summary="List user long-term memories"
    )
    async def list_user_memories(
        user_id: str = Query("default_user", description="User identifier"),
        only_approved: bool = Query(False, description="Filter only user-approved items"),
        category: Optional[str] = Query(None, description="Filter by category")
    ):
        """Lists stored long-term memories with user privacy controls."""
        return await memory_service.long_term.list_memories(
            user_id=user_id,
            only_approved=only_approved,
            category=category
        )

    @router.post(
        "/user-memories",
        response_model=UserMemoryItem,
        summary="Propose or add a new long-term memory"
    )
    async def propose_user_memory(request: ProposeMemoryRequest):
        """Proposes a new fact for long-term memory. Enforces privacy guard to prevent credential leaks."""
        success, item, reason = await memory_service.long_term.propose_memory(
            user_id=request.user_id,
            fact=request.fact,
            category=request.category,
            source_conversation_id=request.source_conversation_id,
            auto_approve=request.auto_approve
        )
        if not success:
            raise HTTPException(status_code=400, detail=reason or "Memory proposal rejected by Privacy Guard.")
        return item

    @router.post(
        "/user-memories/{memory_id}/approve",
        response_model=UserMemoryItem,
        summary="Approve a proposed long-term memory"
    )
    async def approve_user_memory(
        memory_id: str,
        user_id: str = Query("default_user"),
        request: ApproveMemoryRequest = Body(default=ApproveMemoryRequest())
    ):
        """Allows user to explicitly approve or edit a proposed memory."""
        item = await memory_service.long_term.approve_memory(
            memory_id=memory_id,
            user_id=user_id,
            edited_fact=request.edited_fact
        )
        if not item:
            raise HTTPException(status_code=404, detail="Memory item not found or violates privacy guard.")
        return item

    @router.post(
        "/user-memories/{memory_id}/revoke",
        summary="Revoke approval for a memory"
    )
    async def revoke_user_memory(
        memory_id: str,
        user_id: str = Query("default_user")
    ):
        """Revokes approval of a stored memory item."""
        success = await memory_service.long_term.revoke_memory(memory_id, user_id)
        if not success:
            raise HTTPException(status_code=404, detail="Memory item not found.")
        return {"status": "revoked", "memory_id": memory_id}

    @router.delete(
        "/user-memories/{memory_id}",
        summary="Delete a specific user memory"
    )
    async def delete_user_memory(
        memory_id: str,
        user_id: str = Query("default_user")
    ):
        """Permanently deletes a specific memory item."""
        deleted = await memory_service.long_term.delete_memory(memory_id, user_id)
        if not deleted:
            raise HTTPException(status_code=404, detail="Memory item not found.")
        return {"status": "deleted", "memory_id": memory_id}

    @router.delete(
        "/user-memories",
        summary="Clear all memories for a user"
    )
    async def clear_all_user_memories(
        user_id: str = Query("default_user")
    ):
        """GDPR compliance: Purges all stored long-term memories for the given user."""
        count = await memory_service.long_term.clear_all_memories(user_id)
        return {"status": "cleared", "user_id": user_id, "deleted_records": count}

    @router.post(
        "/user-memories/export",
        response_model=MemoryExportResponse,
        summary="Export user memories"
    )
    async def export_user_memories(
        user_id: str = Query("default_user")
    ):
        """Exports all approved memories for data portability."""
        return await memory_service.long_term.export_memories(user_id)

    # =========================================================================
    # 3. Temporary Task Context (Redis Ephemeral)
    # =========================================================================

    @router.get(
        "/task-context/{task_id}",
        response_model=TemporaryTaskContext,
        summary="Retrieve temporary task context"
    )
    async def get_task_context(task_id: str):
        """Retrieves temporary task state stored in Redis."""
        ctx = await memory_service.task_context.get_context(task_id)
        if not ctx:
            raise HTTPException(status_code=404, detail=f"Task context '{task_id}' not found or expired.")
        return ctx

    @router.post(
        "/task-context",
        response_model=TemporaryTaskContext,
        summary="Save temporary task context with TTL"
    )
    async def save_task_context(request: SaveTaskContextRequest):
        """Saves temporary task state in Redis with automatic TTL expiration."""
        return await memory_service.task_context.save_context(
            task_id=request.task_id,
            variables=request.variables,
            scratchpad=request.scratchpad,
            ttl_seconds=request.ttl_seconds,
            session_id=request.session_id
        )

    @router.delete(
        "/task-context/{task_id}",
        summary="Delete temporary task context"
    )
    async def delete_task_context(task_id: str):
        """Deletes ephemeral task context upon task completion."""
        deleted = await memory_service.task_context.delete_context(task_id)
        return {"status": "deleted" if deleted else "not_found", "task_id": task_id}

    # =========================================================================
    # 4. Knowledge-Base Information
    # =========================================================================

    @router.get(
        "/knowledge",
        response_model=List[KnowledgeBaseItem],
        summary="Search or list knowledge base documents"
    )
    async def get_knowledge(
        query: Optional[str] = Query(None, description="Search query terms"),
        category: Optional[str] = Query(None, description="Filter by category"),
        limit: int = Query(10, description="Max results")
    ):
        """Retrieves knowledge documents based on search terms or category."""
        if query:
            return await memory_service.knowledge.search_knowledge(query, category=category, limit=limit)
        return await memory_service.knowledge.list_knowledge(category=category, limit=limit)

    @router.post(
        "/knowledge",
        response_model=KnowledgeBaseItem,
        summary="Add a document to knowledge base"
    )
    async def add_knowledge_item(request: AddKnowledgeRequest):
        """Adds a verified knowledge document to persistent storage."""
        return await memory_service.knowledge.add_knowledge(
            title=request.title,
            content=request.content,
            category=request.category,
            tags=request.tags,
            source=request.source
        )

    # =========================================================================
    # 5. Conversation Context & Privacy Scan Tool
    # =========================================================================

    @router.get(
        "/conversation/{conversation_id}",
        response_model=ConversationContext,
        summary="Get conversation context and rolling summary"
    )
    async def get_conversation_context(
        conversation_id: str,
        window: int = Query(10, description="Recent message window size")
    ):
        """Retrieves recent conversation messages and long-conversation rolling summary."""
        return await memory_service.conversations.get_context(conversation_id, window=window)

    @router.post(
        "/privacy/scan",
        response_model=PrivacyScanResult,
        summary="Scan text for sensitive data and test redaction"
    )
    async def scan_privacy(text: str = Body(..., embed=True)):
        """Utility endpoint to test text against the Privacy Guard filter."""
        return privacy_guard.scan(text)

except ImportError:
    router = None
