"""
Semantic Search Service
Allows users to perform natural language semantic queries across all their stored chat history
and analyzed files using dense vector embeddings and cosine similarity.
"""

import time
import math
import re
from typing import List, Dict, Any, Optional
from datetime import datetime, timezone

from ..schemas.search import (
    SemanticSearchRequest,
    SemanticSearchResponse,
    SearchResultItem,
    SearchSourceType,
)
from .ai_service import AIServiceFactory, NeuralSemanticEmbedder
from ..config import settings


class IndexedDocument:
    def __init__(
        self,
        doc_id: str,
        source_type: str,  # "chat_message" or "analyzed_file"
        source_id: str,
        title: str,
        content: str,
        embedding: List[float],
        metadata: Dict[str, Any],
        timestamp: str
    ):
        self.doc_id = doc_id
        self.source_type = source_type
        self.source_id = source_id
        self.title = title
        self.content = content
        self.embedding = embedding
        self.metadata = metadata
        self.timestamp = timestamp


class SemanticSearchService:
    def __init__(self):
        self._index: Dict[str, IndexedDocument] = {}
        self._ai_provider = AIServiceFactory.get_provider()

    async def index_chat_message(
        self,
        conversation_id: str,
        message_id: str,
        role: str,
        content: str,
        timestamp: Optional[str] = None,
        conversation_title: Optional[str] = None
    ) -> str:
        """Indexes a chat message for semantic search."""
        if not content.strip():
            return ""

        doc_id = f"chat_{conversation_id}_{message_id}"
        embedding = await self._ai_provider.generate_embedding(content)
        title = conversation_title or f"Chat Message ({role.capitalize()})"
        ts = timestamp or datetime.now(timezone.utc).isoformat()

        doc = IndexedDocument(
            doc_id=doc_id,
            source_type="chat_message",
            source_id=message_id,
            title=title,
            content=content,
            embedding=embedding,
            metadata={
                "conversation_id": conversation_id,
                "role": role,
                "message_id": message_id,
                "preview": content[:120]
            },
            timestamp=ts
        )
        self._index[doc_id] = doc
        return doc_id

    async def index_file_chunk(
        self,
        file_id: str,
        filename: str,
        file_type: str,
        chunk_index: int,
        chunk_text: str,
        tags: Optional[List[str]] = None
    ) -> str:
        """Indexes a chunk of an analyzed file for semantic search."""
        if not chunk_text.strip():
            return ""

        doc_id = f"file_{file_id}_chunk_{chunk_index}"
        embedding = await self._ai_provider.generate_embedding(chunk_text)
        ts = datetime.now(timezone.utc).isoformat()

        doc = IndexedDocument(
            doc_id=doc_id,
            source_type="analyzed_file",
            source_id=file_id,
            title=f"{filename} (Section {chunk_index + 1})",
            content=chunk_text,
            embedding=embedding,
            metadata={
                "file_id": file_id,
                "filename": filename,
                "file_type": file_type,
                "chunk_index": chunk_index,
                "tags": tags or []
            },
            timestamp=ts
        )
        self._index[doc_id] = doc
        return doc_id

    async def remove_conversation(self, conversation_id: str):
        """Removes all indexed messages for a conversation."""
        to_delete = [
            k for k, v in self._index.items()
            if v.source_type == "chat_message" and v.metadata.get("conversation_id") == conversation_id
        ]
        for k in to_delete:
            del self._index[k]

    async def remove_file(self, file_id: str):
        """Removes all indexed chunks for a file."""
        to_delete = [
            k for k, v in self._index.items()
            if v.source_type == "analyzed_file" and v.metadata.get("file_id") == file_id
        ]
        for k in to_delete:
            del self._index[k]

    async def search(self, request: SemanticSearchRequest) -> SemanticSearchResponse:
        """
        Executes a natural language semantic search across all indexed chat messages and analyzed files.
        """
        start_time = time.perf_counter()
        query_text = request.query.strip()
        if not query_text:
            return SemanticSearchResponse(
                query=query_text,
                total_results=0,
                results=[],
                search_time_ms=0.0,
                embedding_model=settings.EMBEDDING_MODEL
            )

        # Generate query embedding
        query_embedding = await self._ai_provider.generate_embedding(query_text)

        candidates = []
        for doc in self._index.values():
            # Apply source filter
            if request.filter_source == "chat" and doc.source_type != "chat_message":
                continue
            if request.filter_source == "files" and doc.source_type != "analyzed_file":
                continue

            # Apply conversation filter if specified
            if request.conversation_id and doc.metadata.get("conversation_id") != request.conversation_id:
                continue

            # Compute cosine similarity
            sim = NeuralSemanticEmbedder.cosine_similarity(query_embedding, doc.embedding)
            if sim >= request.min_score:
                candidates.append((sim, doc))

        # Sort by similarity descending
        candidates.sort(key=lambda x: x[0], reverse=True)
        top_candidates = candidates[:request.limit]

        results = []
        for sim, doc in top_candidates:
            snippet = self._extract_relevant_snippet(doc.content, query_text)
            results.append(
                SearchResultItem(
                    id=doc.doc_id,
                    source_type=doc.source_type,
                    source_id=doc.source_id,
                    title=doc.title,
                    snippet=snippet,
                    full_content=doc.content,
                    similarity_score=round(float(sim), 4),
                    metadata=doc.metadata,
                    matched_timestamp=doc.timestamp
                )
            )

        elapsed_ms = (time.perf_counter() - start_time) * 1000.0

        return SemanticSearchResponse(
            query=query_text,
            total_results=len(results),
            results=results,
            search_time_ms=round(elapsed_ms, 2),
            embedding_model=settings.EMBEDDING_MODEL
        )

    def _extract_relevant_snippet(self, content: str, query: str, max_length: int = 240) -> str:
        """Extracts the most relevant paragraph or sentence window around matching keywords."""
        words = re.findall(r'\b[a-zA-Z0-9_]{3,}\b', query.lower())
        if not words:
            return content[:max_length] + ("..." if len(content) > max_length else "")

        sentences = re.split(r'(?<=[.!?\n])\s+', content)
        best_sentence = sentences[0]
        max_overlap = -1

        for sent in sentences:
            sent_lower = sent.lower()
            overlap = sum(1 for w in words if w in sent_lower)
            if overlap > max_overlap:
                max_overlap = overlap
                best_sentence = sent

        snippet = best_sentence.strip()
        if len(snippet) > max_length:
            snippet = snippet[:max_length] + "..."
        return snippet


# Global singleton instance for injection
semantic_search_service = SemanticSearchService()
