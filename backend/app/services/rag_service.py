"""
RAG Service Engine
Orchestrates the complete Retrieval-Augmented Generation pipeline:
Upload → Validate → Extract → Chunk → Embed → Store → Retrieve → Ground AI → Generate Answer
Features:
- Multi-format ingestion: PDF, DOCX, TXT, CSV, MD, JSON
- Persistent vector database indexing with source tracking & provenance
- Granular permission & access control checks (private, shared, public)
- Grounded AI response generation that explicitly distinguishes retrieved facts from generated inferences
- Cascade document & vector deletion
"""

import base64
import json
import logging
import math
import os
import re
import time
import uuid
from datetime import datetime, timezone
from typing import Dict, Any, List, Optional, Tuple

from ..config import settings
from ..core.database import db_manager
from ..core.vector_db import vector_db, VectorChunk, VectorSearchResult
from ..schemas.rag import (
    DocumentUploadRequest,
    DocumentResponse,
    RetrievedChunkCitation,
    RAGSearchResponse,
    RAGQueryResponse,
    RAGSearchHistoryItem,
    RAGHistoryListResponse,
    RAGRerunResponse,
)
from .document_extractors import DocumentExtractorFactory
from .chunking_engine import chunking_engine, ProcessedChunk
from .ai_service import NeuralSemanticEmbedder, AIServiceFactory

logger = logging.getLogger("nexora.rag")


class RAGService:
    """
    Complete RAG and document processing engine.
    """
    MAX_FILE_SIZE_BYTES = 25 * 1024 * 1024  # 25 MB

    def __init__(self):
        self.vector_store = vector_db
        self.chunker = chunking_engine
        self._ai_provider = AIServiceFactory.get_provider()
        self._init_docs_table()

    def _init_docs_table(self):
        """Ensures the documents metadata table exists in relational database."""
        # Using db_manager SQLite connection or executing SQL
        try:
            with self.vector_store._get_connection() as conn:
                cursor = conn.cursor()
                cursor.execute("""
                    CREATE TABLE IF NOT EXISTS rag_documents (
                        id TEXT PRIMARY KEY,
                        filename TEXT NOT NULL,
                        file_type TEXT NOT NULL,
                        file_size_bytes INTEGER NOT NULL,
                        chunks_count INTEGER NOT NULL,
                        owner_id TEXT NOT NULL,
                        visibility TEXT NOT NULL,
                        allowed_users_json TEXT NOT NULL,
                        allowed_roles_json TEXT NOT NULL,
                        tags_json TEXT NOT NULL,
                        metadata_json TEXT NOT NULL,
                        created_at TEXT NOT NULL
                    )
                """)
                cursor.execute("""
                    CREATE TABLE IF NOT EXISTS rag_search_history (
                        id TEXT PRIMARY KEY,
                        user_id TEXT NOT NULL,
                        query TEXT NOT NULL,
                        search_type TEXT NOT NULL,
                        top_k INTEGER NOT NULL,
                        min_score REAL NOT NULL,
                        total_results INTEGER NOT NULL,
                        filter_document_id TEXT,
                        created_at TEXT NOT NULL,
                        last_run_at TEXT NOT NULL,
                        run_count INTEGER NOT NULL DEFAULT 1
                    )
                """)
                cursor.execute("""
                    CREATE INDEX IF NOT EXISTS idx_history_user_last ON rag_search_history(user_id, last_run_at DESC)
                """)
                conn.commit()
        except Exception as e:
            logger.warning(f"Could not initialize rag_documents table: {e}")

    async def upload_and_process_document(
        self,
        filename: str,
        file_bytes: Optional[bytes] = None,
        content_text: Optional[str] = None,
        owner_id: str = "default_user",
        visibility: str = "public",
        allowed_users: Optional[List[str]] = None,
        allowed_roles: Optional[List[str]] = None,
        tags: Optional[List[str]] = None,
        extra_metadata: Optional[Dict[str, Any]] = None
    ) -> DocumentResponse:
        """
        Full Pipeline: Upload → Validate → Extract → Chunk → Embed → Store
        """
        # Step 1: Validate input
        if file_bytes is None:
            if content_text is not None:
                file_bytes = content_text.encode("utf-8")
            else:
                raise ValueError("Either file_bytes or content_text must be provided.")

        file_size = len(file_bytes)
        if file_size == 0:
            raise ValueError(f"File '{filename}' is empty (0 bytes).")
        if file_size > self.MAX_FILE_SIZE_BYTES:
            raise ValueError(f"File '{filename}' exceeds maximum allowed size of 25MB ({file_size} bytes).")

        # Step 2: Extract text and structural sections
        extractor = DocumentExtractorFactory.get_extractor(filename)
        extracted = extractor.extract(file_bytes, filename)

        if not extracted.text.strip():
            raise ValueError(f"No extractable text found in '{filename}'.")

        doc_id = f"doc_{uuid.uuid4().hex[:12]}"
        now = datetime.now(timezone.utc).isoformat()
        allowed_users = allowed_users or []
        allowed_roles = allowed_roles or []
        tags = tags or []

        # Merge metadata
        combined_meta = {
            "owner_id": owner_id,
            "visibility": visibility.lower(),
            "allowed_users": allowed_users,
            "allowed_roles": allowed_roles,
            "tags": tags,
            "filename": filename,
            "file_type": extracted.file_type
        }
        if extra_metadata:
            combined_meta.update(extra_metadata)
        combined_meta.update(extracted.metadata)

        # Step 3: Chunk text with source coordinates
        chunks = self.chunker.chunk_text(
            text=extracted.text,
            document_id=doc_id,
            filename=filename,
            sections=extracted.sections,
            extra_metadata={
                "owner_id": owner_id,
                "visibility": visibility.lower(),
                "allowed_users": allowed_users,
                "allowed_roles": allowed_roles,
                "tags": tags
            }
        )

        if not chunks:
            raise ValueError(f"Could not generate text chunks for '{filename}'.")

        # Step 4: Embed chunks into dense vectors
        vector_chunks: List[VectorChunk] = []
        for chk in chunks:
            embedding = NeuralSemanticEmbedder.embed(chk.text)
            vector_chunks.append(
                VectorChunk(
                    chunk_id=chk.chunk_id,
                    document_id=doc_id,
                    chunk_index=chk.metadata.chunk_index,
                    text=chk.text,
                    embedding=embedding,
                    metadata=chk.metadata.to_dict(),
                    created_at=now
                )
            )

        # Step 5: Store in Vector Database & Relational Registry
        self.vector_store.add_chunks(vector_chunks)

        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("""
                INSERT INTO rag_documents 
                (id, filename, file_type, file_size_bytes, chunks_count, owner_id, visibility, allowed_users_json, allowed_roles_json, tags_json, metadata_json, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, (
                doc_id,
                filename,
                extracted.file_type,
                file_size,
                len(vector_chunks),
                owner_id,
                visibility.lower(),
                json.dumps(allowed_users),
                json.dumps(allowed_roles),
                json.dumps(tags),
                json.dumps(combined_meta),
                now
            ))
            conn.commit()

        logger.info(f"Processed document '{filename}' (ID: {doc_id}): {len(vector_chunks)} chunks indexed.")

        return DocumentResponse(
            id=doc_id,
            filename=filename,
            file_type=extracted.file_type,
            file_size_bytes=file_size,
            chunks_count=len(vector_chunks),
            owner_id=owner_id,
            visibility=visibility.lower(),
            allowed_users=allowed_users,
            allowed_roles=allowed_roles,
            tags=tags,
            created_at=now,
            metadata=combined_meta
        )

    async def search(
        self,
        query: str,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None,
        top_k: int = 4,
        min_score: float = 0.15,
        filter_document_id: Optional[str] = None
    ) -> RAGSearchResponse:
        """
        Step 6 & 7: Retrieve relevant chunks with access-control permission filtering.
        """
        query_vector = NeuralSemanticEmbedder.embed(query)

        raw_results = self.vector_store.search(
            query_vector=query_vector,
            top_k=top_k,
            min_score=min_score,
            filter_document_id=filter_document_id,
            allowed_user_id=user_id,
            allowed_roles=user_roles
        )

        citations = []
        for i, res in enumerate(raw_results, start=1):
            meta = res.metadata
            page_or_row = None
            if meta.get("page_number") is not None:
                page_or_row = f"Page {meta['page_number']}"
            elif meta.get("row_number") is not None:
                page_or_row = f"Row {meta['row_number']}"

            excerpt = res.text.strip()
            if len(excerpt) > 300:
                excerpt = excerpt[:300] + "..."

            citations.append(
                RetrievedChunkCitation(
                    document_id=res.document_id,
                    filename=meta.get("filename", "Unknown Document"),
                    chunk_index=res.chunk_index,
                    similarity_score=res.similarity_score,
                    excerpt=excerpt,
                    section_title=meta.get("section_title"),
                    page_or_row=page_or_row,
                    citation_id=f"[{i}]"
                )
            )

        # Record query in local search history
        self._record_history(
            query=query,
            user_id=user_id,
            search_type="search",
            top_k=top_k,
            min_score=min_score,
            total_results=len(citations),
            filter_document_id=filter_document_id
        )

        return RAGSearchResponse(
            query=query,
            total_results=len(citations),
            results=citations
        )

    async def query_and_generate(
        self,
        query: str,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None,
        top_k: int = 4,
        min_score: float = 0.15,
        filter_document_id: Optional[str] = None,
        model: Optional[str] = None,
        temperature: float = 0.2
    ) -> RAGQueryResponse:
        """
        Step 8 & 9: Provide relevant context to AI and generate grounded answer.
        CRITICAL: Clearly distinguishes retrieved information from generated information.
        """
        start_time = time.time()
        search_res = await self.search(
            query=query,
            user_id=user_id,
            user_roles=user_roles,
            top_k=top_k,
            min_score=min_score,
            filter_document_id=filter_document_id
        )

        citations = search_res.results

        # If no relevant chunks found or unauthorized
        if not citations:
            elapsed = (time.time() - start_time) * 1000
            return RAGQueryResponse(
                query=query,
                retrieved_citations=[],
                retrieved_context_summary="No relevant authorized document passages were found in the knowledge index for this query.",
                generated_answer=(
                    "### 1. Retrieved Information\n"
                    "No matching facts or citations could be retrieved from the authorized document repository.\n\n"
                    "### 2. Generated Analysis\n"
                    f"Unable to provide a grounded answer for '{query}' without verified source material. "
                    "Please verify that the necessary document is uploaded and that your account possesses view permissions."
                ),
                grounded_mode=False,
                processing_time_ms=round(elapsed, 2),
                model_used=model or "internal-rag-engine"
            )

        # Formulate grounded context with explicit citation keys
        context_blocks = []
        summary_bullets = []
        for c in citations:
            loc = f" ({c.page_or_row})" if c.page_or_row else ""
            sec = f" [{c.section_title}]" if c.section_title else ""
            header = f"{c.citation_id} Source: {c.filename}{sec}{loc} (Relevance: {int(c.similarity_score * 100)}%)"
            context_blocks.append(f"{header}\n\"{c.excerpt}\"")
            summary_bullets.append(f"• {header}: {c.excerpt[:120]}...")

        assembled_context = "\n\n".join(context_blocks)
        retrieved_summary = "\n".join(summary_bullets)

        # Grounded system prompt enforcing clean separation between retrieved facts & synthesis
        system_instruction = (
            "You are a strict, factual Retrieval-Augmented Generation (RAG) assistant.\n"
            "MANDATORY REQUIREMENT:\n"
            "You must clearly and unambiguously distinguish RETRIEVED INFORMATION from GENERATED INFORMATION.\n\n"
            "Format your response strictly using this two-part structure:\n"
            "### 1. Retrieved Factual Findings\n"
            "Cite direct excerpts and verified facts with citation references like [1], [2]. Include the document source.\n\n"
            "### 2. AI Synthesis & Inferences\n"
            "Present reasoned conclusions, steps, or answers synthesized from those facts. If making any inference not directly stated in the text, explicitly state: '(Inference)'."
        )

        user_prompt = (
            f"User Question: {query}\n\n"
            f"--- VERIFIED RETRIEVED DOCUMENT PASSAGES ---\n"
            f"{assembled_context}\n"
            f"--- END DOCUMENT PASSAGES ---\n\n"
            f"Provide the answer strictly following the required two-part structure."
        )

        try:
            ai_resp = await self._ai_provider.generate_response(
                messages=[{"role": "user", "content": user_prompt}],
                system_instruction=system_instruction,
                model=model,
                temperature=temperature
            )
            raw_answer = ai_resp.get("content", "")
            if "Retrieved" not in raw_answer or "Synthesis" not in raw_answer:
                raw_answer = self._format_deterministic_grounded_answer(query, citations)
        except Exception as e:
            logger.warning(f"AI provider generation failed ({e}). Using deterministic grounded synthesis.")
            # Deterministic fallback synthesis
            raw_answer = self._format_deterministic_grounded_answer(query, citations)

        # Record query in local search history
        self._record_history(
            query=query,
            user_id=user_id,
            search_type="query",
            top_k=top_k,
            min_score=min_score,
            total_results=len(citations),
            filter_document_id=filter_document_id
        )

        elapsed = (time.time() - start_time) * 1000

        return RAGQueryResponse(
            query=query,
            retrieved_citations=citations,
            retrieved_context_summary=retrieved_summary,
            generated_answer=raw_answer,
            grounded_mode=True,
            processing_time_ms=round(elapsed, 2),
            model_used=model or "gemini-3.5-flash"
        )

    def _format_deterministic_grounded_answer(
        self,
        query: str,
        citations: List[RetrievedChunkCitation]
    ) -> str:
        """Fallback grounded response formatter when external LLM is offline or rate-limited."""
        facts = []
        for c in citations:
            facts.append(f"• {c.citation_id} **{c.filename}** ({c.section_title or 'General'}): \"{c.excerpt}\"")

        synthesis_points = []
        for c in citations[:2]:
            synthesis_points.append(f"Based on {c.citation_id}, the document establishes that {c.excerpt[:150]}.")

        return (
            "### 1. Retrieved Factual Findings\n"
            + "\n".join(facts) +
            "\n\n### 2. AI Synthesis & Inferences\n"
            + " ".join(synthesis_points)
        )

    async def delete_document(
        self,
        document_id: str,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None
    ) -> bool:
        """
        Deletes a document and cascades deletion to remove all vector embeddings.
        Permission check: Only the owner or an admin can delete.
        """
        doc = await self.get_document(document_id, user_id=user_id, user_roles=user_roles)
        if not doc:
            raise ValueError(f"Document '{document_id}' not found or access denied.")

        is_owner = (doc.owner_id == user_id)
        is_admin = bool(user_roles and ("admin" in user_roles or "superuser" in user_roles))

        if not (is_owner or is_admin):
            raise PermissionError(f"User '{user_id}' does not have permission to delete document '{document_id}'.")

        # 1. Delete vectors
        self.vector_store.delete_document_vectors(document_id)

        # 2. Delete document record
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("DELETE FROM rag_documents WHERE id = ?", (document_id,))
            conn.commit()

        logger.info(f"Document '{document_id}' and all associated vectors deleted successfully.")
        return True

    async def list_documents(
        self,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None,
        tag: Optional[str] = None
    ) -> List[DocumentResponse]:
        """
        Lists documents visible to the requesting user based on permissions.
        """
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("SELECT * FROM rag_documents ORDER BY created_at DESC")
            rows = cursor.fetchall()

        results = []
        user_roles = user_roles or []

        for r in rows:
            owner_id = r["owner_id"]
            visibility = r["visibility"]
            try:
                allowed_users = json.loads(r["allowed_users_json"])
                allowed_roles = json.loads(r["allowed_roles_json"])
                tags = json.loads(r["tags_json"])
                meta = json.loads(r["metadata_json"])
            except Exception:
                allowed_users, allowed_roles, tags, meta = [], [], [], {}

            # Permission check
            is_owner = (owner_id == user_id)
            is_shared = (user_id in allowed_users)
            has_role = any(role in allowed_roles for role in user_roles)
            is_admin = ("admin" in user_roles)

            if visibility == "private" and not (is_owner or is_admin):
                continue
            if visibility == "shared" and not (is_owner or is_shared or has_role or is_admin):
                continue

            if tag and tag not in tags:
                continue

            results.append(
                DocumentResponse(
                    id=r["id"],
                    filename=r["filename"],
                    file_type=r["file_type"],
                    file_size_bytes=r["file_size_bytes"],
                    chunks_count=r["chunks_count"],
                    owner_id=owner_id,
                    visibility=visibility,
                    allowed_users=allowed_users,
                    allowed_roles=allowed_roles,
                    tags=tags,
                    created_at=r["created_at"],
                    metadata=meta
                )
            )

        return results

    async def get_document(
        self,
        document_id: str,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None
    ) -> Optional[DocumentResponse]:
        """Retrieves a single document with permission check."""
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("SELECT * FROM rag_documents WHERE id = ?", (document_id,))
            r = cursor.fetchone()

        if not r:
            return None

        owner_id = r["owner_id"]
        visibility = r["visibility"]
        try:
            allowed_users = json.loads(r["allowed_users_json"])
            allowed_roles = json.loads(r["allowed_roles_json"])
            tags = json.loads(r["tags_json"])
            meta = json.loads(r["metadata_json"])
        except Exception:
            allowed_users, allowed_roles, tags, meta = [], [], [], {}

        user_roles = user_roles or []
        is_owner = (owner_id == user_id)
        is_shared = (user_id in allowed_users)
        has_role = any(role in allowed_roles for role in user_roles)
        is_admin = ("admin" in user_roles)

        if visibility == "private" and not (is_owner or is_admin):
            return None
        if visibility == "shared" and not (is_owner or is_shared or has_role or is_admin):
            return None

        return DocumentResponse(
            id=r["id"],
            filename=r["filename"],
            file_type=r["file_type"],
            file_size_bytes=r["file_size_bytes"],
            chunks_count=r["chunks_count"],
            owner_id=owner_id,
            visibility=visibility,
            allowed_users=allowed_users,
            allowed_roles=allowed_roles,
            tags=tags,
            created_at=r["created_at"],
            metadata=meta
        )

    def _record_history(
        self,
        query: str,
        user_id: str,
        search_type: str,
        top_k: int,
        min_score: float,
        total_results: int,
        filter_document_id: Optional[str] = None
    ):
        """Records or updates a search query in the user's local history."""
        now = datetime.now(timezone.utc).isoformat()
        try:
            with self.vector_store._get_connection() as conn:
                cursor = conn.cursor()
                # Check if exact same query and search_type already exists for this user
                cursor.execute("""
                    SELECT id, run_count FROM rag_search_history 
                    WHERE user_id = ? AND query = ? AND search_type = ?
                """, (user_id, query, search_type))
                existing = cursor.fetchone()

                if existing:
                    hist_id = existing["id"]
                    new_count = existing["run_count"] + 1
                    cursor.execute("""
                        UPDATE rag_search_history 
                        SET last_run_at = ?, run_count = ?, total_results = ?, top_k = ?, min_score = ?, filter_document_id = ?
                        WHERE id = ?
                    """, (now, new_count, total_results, top_k, min_score, filter_document_id, hist_id))
                else:
                    hist_id = f"hist_{uuid.uuid4().hex[:12]}"
                    cursor.execute("""
                        INSERT INTO rag_search_history 
                        (id, user_id, query, search_type, top_k, min_score, total_results, filter_document_id, created_at, last_run_at, run_count)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                    """, (hist_id, user_id, query, search_type, top_k, min_score, total_results, filter_document_id, now, now))
                conn.commit()
        except Exception as e:
            logger.warning(f"Failed to record search history: {e}")

    async def get_history(
        self,
        user_id: str = "default_user",
        search_type: Optional[str] = None,
        limit: int = 50
    ) -> List[RAGSearchHistoryItem]:
        """Retrieves user's search history sorted with most recent queries first."""
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            if search_type:
                cursor.execute("""
                    SELECT id, user_id, query, search_type, top_k, min_score, total_results, filter_document_id, created_at, last_run_at, run_count
                    FROM rag_search_history
                    WHERE user_id = ? AND search_type = ?
                    ORDER BY last_run_at DESC
                    LIMIT ?
                """, (user_id, search_type, limit))
            else:
                cursor.execute("""
                    SELECT id, user_id, query, search_type, top_k, min_score, total_results, filter_document_id, created_at, last_run_at, run_count
                    FROM rag_search_history
                    WHERE user_id = ?
                    ORDER BY last_run_at DESC
                    LIMIT ?
                """, (user_id, limit))
            rows = cursor.fetchall()

        return [
            RAGSearchHistoryItem(
                id=r["id"],
                user_id=r["user_id"],
                query=r["query"],
                search_type=r["search_type"],
                top_k=r["top_k"],
                min_score=r["min_score"],
                total_results=r["total_results"],
                filter_document_id=r["filter_document_id"],
                created_at=r["created_at"],
                last_run_at=r["last_run_at"],
                run_count=r["run_count"]
            )
            for r in rows
        ]

    async def rerun_history(
        self,
        history_id: str,
        user_id: str = "default_user",
        user_roles: Optional[List[str]] = None
    ) -> RAGRerunResponse:
        """Re-runs a previously recorded search or query with its saved configuration."""
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("""
                SELECT id, user_id, query, search_type, top_k, min_score, total_results, filter_document_id, created_at, last_run_at, run_count
                FROM rag_search_history
                WHERE id = ? AND user_id = ?
            """, (history_id, user_id))
            r = cursor.fetchone()

        if not r:
            raise ValueError(f"History query '{history_id}' not found for user '{user_id}'.")

        search_type = r["search_type"]
        query = r["query"]
        top_k = r["top_k"]
        min_score = r["min_score"]
        filter_doc_id = r["filter_document_id"]

        search_result = None
        query_result = None

        if search_type == "search":
            search_result = await self.search(
                query=query,
                user_id=user_id,
                user_roles=user_roles,
                top_k=top_k,
                min_score=min_score,
                filter_document_id=filter_doc_id
            )
        else:
            query_result = await self.query_and_generate(
                query=query,
                user_id=user_id,
                user_roles=user_roles,
                top_k=top_k,
                min_score=min_score,
                filter_document_id=filter_doc_id
            )

        # Re-fetch updated history item (run_count incremented by search/query_and_generate)
        updated_history = await self.get_history(user_id=user_id, limit=1)
        current_item = updated_history[0] if updated_history else RAGSearchHistoryItem(
            id=r["id"],
            user_id=r["user_id"],
            query=r["query"],
            search_type=r["search_type"],
            top_k=r["top_k"],
            min_score=r["min_score"],
            total_results=search_result.total_results if search_result else len(query_result.retrieved_citations),
            filter_document_id=r["filter_document_id"],
            created_at=r["created_at"],
            last_run_at=datetime.now(timezone.utc).isoformat(),
            run_count=r["run_count"] + 1
        )

        return RAGRerunResponse(
            history_item=current_item,
            search_result=search_result,
            query_result=query_result
        )

    async def delete_history_item(self, history_id: str, user_id: str = "default_user") -> bool:
        """Deletes a specific history query."""
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("DELETE FROM rag_search_history WHERE id = ? AND user_id = ?", (history_id, user_id))
            deleted = cursor.rowcount > 0
            conn.commit()
        return deleted

    async def clear_history(self, user_id: str = "default_user") -> int:
        """Clears all query history for a user."""
        with self.vector_store._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("DELETE FROM rag_search_history WHERE user_id = ?", (user_id,))
            count = cursor.rowcount
            conn.commit()
        return count


# Global singleton RAG Service
rag_service = RAGService()
