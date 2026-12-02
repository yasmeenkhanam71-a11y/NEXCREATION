"""
Unified Memory Service Architecture
Orchestrates the 4 distinct memory subsystems:
1. Current conversation context (Sliding window + Rolling summarization for long chats)
2. User-approved long-term memory (Privacy controlled, persistent, user-managed)
3. Temporary task context (Ephemeral execution state in Redis with TTL)
4. Knowledge-base information (Domain knowledge, indexed guides, facts)
"""

import json
import logging
import uuid
from datetime import datetime, timezone
from typing import Dict, Any, List, Optional, Tuple

from ..config import settings
from ..core.database import db_manager, cache_manager
from ..schemas.memory import (
    UserMemoryItem,
    TemporaryTaskContext,
    KnowledgeBaseItem,
    ConversationContext,
    AssembledMemoryContext,
    MemoryExportResponse,
)
from .privacy_guard import privacy_guard

logger = logging.getLogger("nexora.memory")


class ConversationContextManager:
    """
    Subsystem 1: Current Conversation Context.
    Maintains active conversation turns with sliding window and automatic rolling
    summarization for long conversations to stay strictly within token budgets.
    """
    def __init__(self, db=db_manager, cache=cache_manager):
        self.db = db
        self.cache = cache
        self.window_size = settings.MEMORY_WINDOW_SIZE
        self.summary_threshold = settings.MEMORY_SUMMARY_THRESHOLD

    async def add_message(
        self,
        conversation_id: str,
        user_id: str,
        role: str,
        content: str,
        title: str = "New Conversation"
    ) -> Dict[str, Any]:
        """Saves a message, updates conversation, and triggers rolling summary if needed."""
        # Sanitize sensitive data from message before storage if configured
        clean_content = content
        if settings.PRIVACY_ENFORCE_REDACTION:
            scan_res = privacy_guard.scan(content)
            if not scan_res.is_safe:
                clean_content = scan_res.redacted_text

        now = datetime.now(timezone.utc).isoformat()
        msg_id = f"msg_{uuid.uuid4().hex[:12]}"
        token_estimate = max(1, len(clean_content) // 4)

        # 1. Ensure conversation exists
        conv_check = await self.db.execute_query(
            "SELECT id FROM conversations WHERE id = ?", (conversation_id,)
        )
        if not conv_check:
            await self.db.execute_write(
                "INSERT INTO conversations (id, user_id, title, system_instruction, created_at, updated_at) "
                "VALUES (?, ?, ?, ?, ?, ?)",
                (conversation_id, user_id, title, None, now, now)
            )
        else:
            await self.db.execute_write(
                "UPDATE conversations SET updated_at = ? WHERE id = ?",
                (now, conversation_id)
            )

        # 2. Insert message into PostgreSQL/relational storage
        await self.db.execute_write(
            "INSERT INTO messages (id, conversation_id, role, content, token_count, created_at) "
            "VALUES (?, ?, ?, ?, ?, ?)",
            (msg_id, conversation_id, role, clean_content, token_estimate, now)
        )

        # 3. Update Redis cache for fast turn retrieval
        cache_key = f"conv_cache:{conversation_id}"
        cached_msgs = await self.get_cached_recent_messages(conversation_id)
        cached_msgs.append({
            "id": msg_id,
            "role": role,
            "content": clean_content,
            "created_at": now
        })
        # Keep recent window in cache with 24-hour TTL
        await self.cache.set(cache_key, json.dumps(cached_msgs[-self.window_size:]), ttl_seconds=86400)

        # 4. Long conversation optimization: check if rolling summary should be triggered
        all_msgs_count = await self.get_message_count(conversation_id)
        if all_msgs_count >= self.summary_threshold:
            await self._trigger_rolling_summary(conversation_id)

        return {
            "id": msg_id,
            "conversation_id": conversation_id,
            "role": role,
            "content": clean_content,
            "created_at": now
        }

    async def get_message_count(self, conversation_id: str) -> int:
        rows = await self.db.execute_query(
            "SELECT COUNT(*) as cnt FROM messages WHERE conversation_id = ?",
            (conversation_id,)
        )
        return rows[0]["cnt"] if rows else 0

    async def get_cached_recent_messages(self, conversation_id: str) -> List[Dict[str, Any]]:
        raw = await self.cache.get(f"conv_cache:{conversation_id}")
        if raw:
            try:
                return json.loads(raw)
            except Exception:
                pass
        return []

    async def get_context(self, conversation_id: str, window: Optional[int] = None) -> ConversationContext:
        """Retrieves rolling summary and recent raw messages."""
        w_size = window or self.window_size

        # 1. Check for rolling summary
        summary_rows = await self.db.execute_query(
            "SELECT summary_text FROM conversation_summaries WHERE conversation_id = ? ORDER BY created_at DESC LIMIT 1",
            (conversation_id,)
        )
        rolling_summary = summary_rows[0]["summary_text"] if summary_rows else None

        # 2. Retrieve recent messages
        rows = await self.db.execute_query(
            "SELECT id, role, content, created_at FROM messages WHERE conversation_id = ? ORDER BY created_at DESC LIMIT ?",
            (conversation_id, w_size)
        )
        recent_messages = list(reversed([dict(r) for r in rows]))

        conv_rows = await self.db.execute_query(
            "SELECT user_id FROM conversations WHERE id = ?", (conversation_id,)
        )
        user_id = conv_rows[0]["user_id"] if conv_rows else "default_user"
        total_count = await self.get_message_count(conversation_id)

        return ConversationContext(
            conversation_id=conversation_id,
            user_id=user_id,
            recent_messages=recent_messages,
            rolling_summary=rolling_summary,
            total_messages_count=total_count,
            window_size=w_size
        )

    async def _trigger_rolling_summary(self, conversation_id: str):
        """Condenses messages older than the sliding window into an executive rolling summary."""
        # Retrieve older messages that fall outside the active window
        all_rows = await self.db.execute_query(
            "SELECT role, content FROM messages WHERE conversation_id = ? ORDER BY created_at ASC",
            (conversation_id,)
        )
        if len(all_rows) <= self.window_size:
            return

        older_messages = all_rows[:-self.window_size]
        # Build concise extraction of key points from older turns
        points = []
        for m in older_messages:
            c = m["content"].strip()
            first_line = c.split("\n")[0][:120]
            points.append(f"{m['role'].capitalize()}: {first_line}")

        summary_text = "Prior discussion recap: " + " | ".join(points[-6:])
        now = datetime.now(timezone.utc).isoformat()
        sum_id = f"sum_{uuid.uuid4().hex[:10]}"

        # Upsert or update latest summary
        await self.db.execute_write(
            "INSERT INTO conversation_summaries (id, conversation_id, summary_text, covered_turns, created_at) "
            "VALUES (?, ?, ?, ?, ?)",
            (sum_id, conversation_id, summary_text, len(older_messages), now)
        )


class LongTermMemoryManager:
    """
    Subsystem 2: User-Approved Long-Term Memory.
    Adheres strictly to user privacy and control:
    - Automatically scans for sensitive credentials before persisting.
    - Keeps memories unapproved until user explicitly approves them.
    - Provides full CRUD: list, approve, edit, revoke, delete, export, clear.
    """
    def __init__(self, db=db_manager):
        self.db = db

    async def propose_memory(
        self,
        user_id: str,
        fact: str,
        category: str = "general",
        source_conversation_id: Optional[str] = None,
        auto_approve: bool = False
    ) -> Tuple[bool, Optional[UserMemoryItem], Optional[str]]:
        """
        Proposes a new fact to be added to long-term memory.
        Enforces privacy guard: rejects sensitive credentials or PII.
        """
        is_safe, reason = privacy_guard.is_safe_for_storage(fact)
        if not is_safe:
            return False, None, f"Privacy Guard rejected: {reason}"

        mem_id = f"mem_{uuid.uuid4().hex[:12]}"
        now = datetime.now(timezone.utc).isoformat()
        approved_int = 1 if auto_approve else 0

        await self.db.execute_write(
            "INSERT INTO user_memories (id, user_id, category, fact, source_conversation_id, is_approved, sensitivity_level, created_at, updated_at) "
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            (mem_id, user_id, category.lower(), fact.strip(), source_conversation_id, approved_int, "normal", now, now)
        )

        item = UserMemoryItem(
            id=mem_id,
            user_id=user_id,
            category=category.lower(),
            fact=fact.strip(),
            source_conversation_id=source_conversation_id,
            is_approved=auto_approve,
            sensitivity_level="normal",
            created_at=now,
            updated_at=now
        )
        return True, item, None

    async def approve_memory(
        self,
        memory_id: str,
        user_id: str,
        edited_fact: Optional[str] = None
    ) -> Optional[UserMemoryItem]:
        """User explicitly approves a proposed memory item."""
        now = datetime.now(timezone.utc).isoformat()
        if edited_fact:
            is_safe, _ = privacy_guard.is_safe_for_storage(edited_fact)
            if not is_safe:
                return None
            await self.db.execute_write(
                "UPDATE user_memories SET is_approved = 1, fact = ?, updated_at = ? WHERE id = ? AND user_id = ?",
                (edited_fact.strip(), now, memory_id, user_id)
            )
        else:
            await self.db.execute_write(
                "UPDATE user_memories SET is_approved = 1, updated_at = ? WHERE id = ? AND user_id = ?",
                (now, memory_id, user_id)
            )

        return await self.get_memory_by_id(memory_id, user_id)

    async def revoke_memory(self, memory_id: str, user_id: str) -> bool:
        """User revokes approval of a memory item."""
        now = datetime.now(timezone.utc).isoformat()
        rows = await self.db.execute_write(
            "UPDATE user_memories SET is_approved = 0, updated_at = ? WHERE id = ? AND user_id = ?",
            (now, memory_id, user_id)
        )
        return rows > 0

    async def delete_memory(self, memory_id: str, user_id: str) -> bool:
        """Permanently deletes a memory item."""
        rows = await self.db.execute_write(
            "DELETE FROM user_memories WHERE id = ? AND user_id = ?",
            (memory_id, user_id)
        )
        return rows > 0

    async def clear_all_memories(self, user_id: str) -> int:
        """Permanently purges all long-term memories for a user (GDPR Right to be Forgotten)."""
        return await self.db.execute_write(
            "DELETE FROM user_memories WHERE user_id = ?",
            (user_id,)
        )

    async def get_memory_by_id(self, memory_id: str, user_id: str) -> Optional[UserMemoryItem]:
        rows = await self.db.execute_query(
            "SELECT * FROM user_memories WHERE id = ? AND user_id = ?",
            (memory_id, user_id)
        )
        if not rows:
            return None
        r = rows[0]
        return UserMemoryItem(
            id=r["id"],
            user_id=r["user_id"],
            category=r["category"],
            fact=r["fact"],
            source_conversation_id=r["source_conversation_id"],
            is_approved=bool(r["is_approved"]),
            sensitivity_level=r["sensitivity_level"],
            created_at=r["created_at"],
            updated_at=r["updated_at"]
        )

    async def list_memories(
        self,
        user_id: str,
        only_approved: bool = False,
        category: Optional[str] = None
    ) -> List[UserMemoryItem]:
        """Lists user memories with optional filtering."""
        query = "SELECT * FROM user_memories WHERE user_id = ?"
        params: List[Any] = [user_id]

        if only_approved:
            query += " AND is_approved = 1"
        if category:
            query += " AND category = ?"
            params.append(category.lower())

        query += " ORDER BY updated_at DESC"
        rows = await self.db.execute_query(query, tuple(params))

        return [
            UserMemoryItem(
                id=r["id"],
                user_id=r["user_id"],
                category=r["category"],
                fact=r["fact"],
                source_conversation_id=r["source_conversation_id"],
                is_approved=bool(r["is_approved"]),
                sensitivity_level=r["sensitivity_level"],
                created_at=r["created_at"],
                updated_at=r["updated_at"]
            )
            for r in rows
        ]

    async def export_memories(self, user_id: str) -> MemoryExportResponse:
        """Exports all approved memories for data portability."""
        approved = await self.list_memories(user_id, only_approved=True)
        return MemoryExportResponse(
            user_id=user_id,
            total_approved_memories=len(approved),
            exported_at=datetime.now(timezone.utc).isoformat(),
            memories=approved
        )

    async def get_relevant_memories(
        self,
        user_id: str,
        query: Optional[str] = None,
        limit: int = 6
    ) -> List[UserMemoryItem]:
        """Retrieves approved memories most relevant to the current user query."""
        all_approved = await self.list_memories(user_id, only_approved=True)
        if not query or not all_approved:
            return all_approved[:limit]

        query_terms = set(query.lower().split())
        scored = []
        for mem in all_approved:
            fact_words = set(mem.fact.lower().split())
            overlap = len(query_terms.intersection(fact_words))
            # Give base score so active preferences are always available
            scored.append((overlap, mem))

        scored.sort(key=lambda x: x[0], reverse=True)
        return [item[1] for item in scored[:limit]]


class TemporaryTaskContextManager:
    """
    Subsystem 3: Temporary Task Context.
    Stores ephemeral execution state, plan variables, scratchpad thoughts, and intermediate
    tool outputs in Redis with automatic TTL expiration. Ensures zero residual clutter.
    """
    def __init__(self, cache=cache_manager):
        self.cache = cache
        self.default_ttl = settings.TASK_CONTEXT_DEFAULT_TTL

    async def save_context(
        self,
        task_id: str,
        variables: Dict[str, Any],
        scratchpad: Optional[str] = None,
        ttl_seconds: Optional[int] = None,
        session_id: Optional[str] = None
    ) -> TemporaryTaskContext:
        """Stores temporary task state in Redis with TTL expiration."""
        ttl = ttl_seconds or self.default_ttl
        now = datetime.now(timezone.utc).isoformat()

        payload = {
            "task_id": task_id,
            "session_id": session_id,
            "variables": variables,
            "scratchpad": scratchpad,
            "ttl_seconds": ttl,
            "created_at": now
        }

        key = f"task_context:{task_id}"
        await self.cache.set(key, json.dumps(payload), ttl_seconds=ttl)

        return TemporaryTaskContext(**payload)

    async def get_context(self, task_id: str) -> Optional[TemporaryTaskContext]:
        """Retrieves temporary task state if not expired."""
        key = f"task_context:{task_id}"
        raw = await self.cache.get(key)
        if not raw:
            return None
        try:
            data = json.loads(raw)
            return TemporaryTaskContext(**data)
        except Exception:
            return None

    async def update_variable(self, task_id: str, var_name: str, value: Any) -> bool:
        """Updates a specific intermediate variable in the task context."""
        ctx = await self.get_context(task_id)
        if not ctx:
            return False
        ctx.variables[var_name] = value
        key = f"task_context:{task_id}"
        return await self.cache.set(key, json.dumps(ctx.dict()), ttl_seconds=ctx.ttl_seconds)

    async def delete_context(self, task_id: str) -> bool:
        """Explicitly deletes the temporary task context when execution finishes."""
        key = f"task_context:{task_id}"
        return await self.cache.delete(key)


class KnowledgeBaseManager:
    """
    Subsystem 4: Knowledge-Base Information.
    Stores and retrieves structured domain knowledge, FAQs, and reference documents
    in PostgreSQL, indexed by category and tags for contextual injection.
    """
    def __init__(self, db=db_manager):
        self.db = db

    async def add_knowledge(
        self,
        title: str,
        content: str,
        category: str = "general",
        tags: Optional[List[str]] = None,
        source: str = "manual"
    ) -> KnowledgeBaseItem:
        """Adds a knowledge item into persistent storage."""
        item_id = f"kb_{uuid.uuid4().hex[:10]}"
        now = datetime.now(timezone.utc).isoformat()
        tags_json = json.dumps(tags or [])

        await self.db.execute_write(
            "INSERT INTO knowledge_items (id, title, content, category, tags, source, created_at, updated_at) "
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            (item_id, title.strip(), content.strip(), category.lower(), tags_json, source, now, now)
        )

        return KnowledgeBaseItem(
            id=item_id,
            title=title.strip(),
            content=content.strip(),
            category=category.lower(),
            tags=tags or [],
            source=source,
            created_at=now,
            updated_at=now
        )

    async def search_knowledge(
        self,
        query: str,
        category: Optional[str] = None,
        limit: int = 4
    ) -> List[KnowledgeBaseItem]:
        """Searches knowledge documents using keyword overlap and tag matching."""
        query_sql = "SELECT * FROM knowledge_items WHERE 1=1"
        params: List[Any] = []

        if category:
            query_sql += " AND category = ?"
            params.append(category.lower())

        rows = await self.db.execute_query(query_sql, tuple(params))
        if not rows:
            return []

        # Score documents based on query term frequency and title overlap
        query_words = set(query.lower().split())
        scored = []
        for r in rows:
            text = f"{r['title']} {r['content']} {r['tags']}".lower()
            overlap = sum(1 for w in query_words if w in text)
            if overlap > 0:
                scored.append((overlap, r))

        scored.sort(key=lambda x: x[0], reverse=True)
        selected_rows = [item[1] for item in scored[:limit]] if scored else rows[:limit]

        results = []
        for r in selected_rows:
            try:
                t_list = json.loads(r["tags"]) if isinstance(r["tags"], str) else (r["tags"] or [])
            except Exception:
                t_list = []

            results.append(
                KnowledgeBaseItem(
                    id=r["id"],
                    title=r["title"],
                    content=r["content"],
                    category=r["category"],
                    tags=t_list,
                    source=r["source"],
                    created_at=r["created_at"],
                    updated_at=r["updated_at"]
                )
            )
        return results

    async def list_knowledge(self, category: Optional[str] = None, limit: int = 20) -> List[KnowledgeBaseItem]:
        """Lists knowledge base items."""
        query_sql = "SELECT * FROM knowledge_items"
        params: List[Any] = []
        if category:
            query_sql += " WHERE category = ?"
            params.append(category.lower())
        query_sql += " ORDER BY updated_at DESC LIMIT ?"
        params.append(limit)

        rows = await self.db.execute_query(query_sql, tuple(params))
        results = []
        for r in rows:
            try:
                t_list = json.loads(r["tags"]) if isinstance(r["tags"], str) else (r["tags"] or [])
            except Exception:
                t_list = []
            results.append(
                KnowledgeBaseItem(
                    id=r["id"],
                    title=r["title"],
                    content=r["content"],
                    category=r["category"],
                    tags=t_list,
                    source=r["source"],
                    created_at=r["created_at"],
                    updated_at=r["updated_at"]
                )
            )
        return results


class MemoryService:
    """
    Central Coordinator for the complete Memory Architecture.
    Assembles contextual memory across all 4 systems for conversational chatbots
    and AI orchestration engines.
    """
    def __init__(self):
        self.conversations = ConversationContextManager()
        self.long_term = LongTermMemoryManager()
        self.task_context = TemporaryTaskContextManager()
        self.knowledge = KnowledgeBaseManager()
        self.privacy = privacy_guard

    async def assemble_context(
        self,
        user_id: str,
        conversation_id: Optional[str] = None,
        query: Optional[str] = None,
        task_id: Optional[str] = None,
        include_knowledge: bool = True,
        include_long_term: bool = True
    ) -> AssembledMemoryContext:
        """
        Unified Context Retrieval:
        Combines Conversation History, User-Approved Long-Term Memory,
        Temporary Task Context, and Knowledge-Base Information into a consolidated payload.
        """
        # 1. Fetch conversation context
        recent_messages: List[Dict[str, Any]] = []
        rolling_summary: Optional[str] = None
        if conversation_id:
            conv_ctx = await self.conversations.get_context(conversation_id)
            recent_messages = conv_ctx.recent_messages
            rolling_summary = conv_ctx.rolling_summary

        # 2. Fetch user-approved long term memory
        approved_memories: List[UserMemoryItem] = []
        if include_long_term:
            approved_memories = await self.long_term.get_relevant_memories(user_id, query=query, limit=5)

        # 3. Fetch temporary task context
        task_data: Optional[Dict[str, Any]] = None
        if task_id:
            t_ctx = await self.task_context.get_context(task_id)
            if t_ctx:
                task_data = t_ctx.variables

        # 4. Fetch matching knowledge-base documents
        relevant_kb: List[KnowledgeBaseItem] = []
        if include_knowledge and query:
            relevant_kb = await self.knowledge.search_knowledge(query, limit=3)

        # 5. Compile clean, formatted system prompt block
        prompt_sections = []

        if approved_memories:
            mem_lines = [f"• {m.fact}" for m in approved_memories]
            prompt_sections.append("[USER-APPROVED MEMORY & PREFERENCES]\n" + "\n".join(mem_lines))

        if task_data:
            task_str = json.dumps(task_data, indent=2)
            prompt_sections.append(f"[ACTIVE TEMPORARY TASK CONTEXT]\n{task_str}")

        if relevant_kb:
            kb_lines = [f"• {item.title}: {item.content}" for item in relevant_kb]
            prompt_sections.append("[VERIFIED KNOWLEDGE-BASE CONTEXT]\n" + "\n".join(kb_lines))

        if rolling_summary:
            prompt_sections.append(f"[EARLIER CONVERSATION SUMMARY]\n{rolling_summary}")

        formatted_prompt = "\n\n".join(prompt_sections)

        return AssembledMemoryContext(
            user_id=user_id,
            conversation_id=conversation_id,
            task_id=task_id,
            rolling_summary=rolling_summary,
            recent_messages=recent_messages,
            user_approved_memories=approved_memories,
            temporary_task_context=task_data,
            relevant_knowledge=relevant_kb,
            formatted_system_prompt=formatted_prompt
        )


# Global Memory Service Singleton
memory_service = MemoryService()
