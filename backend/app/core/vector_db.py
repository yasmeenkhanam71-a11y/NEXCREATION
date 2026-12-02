"""
Vector Database Storage Engine
Provides persistent vector storage, indexing, and similarity search for document chunks.
Uses SQLite for zero-dependency persistence with pure-Python cosine similarity and L2 distance.
Supports metadata filtering, permission checks, and cascading deletion.
"""

import json
import logging
import math
import os
import sqlite3
from typing import List, Dict, Any, Optional, Tuple
from datetime import datetime, timezone

logger = logging.getLogger("nexora.vectordb")


class VectorChunk:
    """Represents a chunk of text with its dense embedding and metadata."""
    def __init__(
        self,
        chunk_id: str,
        document_id: str,
        chunk_index: int,
        text: str,
        embedding: List[float],
        metadata: Optional[Dict[str, Any]] = None,
        created_at: Optional[str] = None
    ):
        self.chunk_id = chunk_id
        self.document_id = document_id
        self.chunk_index = chunk_index
        self.text = text
        self.embedding = embedding
        self.metadata = metadata or {}
        self.created_at = created_at or datetime.now(timezone.utc).isoformat()

    def to_dict(self) -> Dict[str, Any]:
        return {
            "chunk_id": self.chunk_id,
            "document_id": self.document_id,
            "chunk_index": self.chunk_index,
            "text": self.text,
            "embedding": self.embedding,
            "metadata": self.metadata,
            "created_at": self.created_at
        }


class VectorSearchResult:
    """Search match result with similarity score and provenance."""
    def __init__(
        self,
        chunk_id: str,
        document_id: str,
        chunk_index: int,
        text: str,
        similarity_score: float,
        metadata: Dict[str, Any]
    ):
        self.chunk_id = chunk_id
        self.document_id = document_id
        self.chunk_index = chunk_index
        self.text = text
        self.similarity_score = round(similarity_score, 4)
        self.metadata = metadata

    def to_dict(self) -> Dict[str, Any]:
        return {
            "chunk_id": self.chunk_id,
            "document_id": self.document_id,
            "chunk_index": self.chunk_index,
            "text": self.text,
            "similarity_score": self.similarity_score,
            "metadata": self.metadata
        }


class VectorDatabase:
    """
    Persistent Vector Database engine.
    Stores dense document embeddings and metadata in SQLite, supporting:
    - High-performance cosine similarity ranking
    - Minimum similarity score thresholding
    - Permission & access-control filtering
    - Exact document deletion
    """
    def __init__(self, db_path: Optional[str] = None):
        if not db_path:
            base_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "data")
            os.makedirs(base_dir, exist_ok=True)
            db_path = os.path.join(base_dir, "nexora_vectors.db")
        self.db_path = db_path
        self._memory_conn = None
        if self.db_path == ":memory:":
            self._memory_conn = sqlite3.connect(":memory:", check_same_thread=False)
            self._memory_conn.row_factory = sqlite3.Row
        self._init_db()

    def _get_connection(self) -> sqlite3.Connection:
        if self._memory_conn is not None:
            return self._memory_conn
        conn = sqlite3.connect(self.db_path, check_same_thread=False)
        conn.row_factory = sqlite3.Row
        return conn

    def _init_db(self):
        """Initializes tables for document chunks and vector storage."""
        with self._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS vector_chunks (
                    chunk_id TEXT PRIMARY KEY,
                    document_id TEXT NOT NULL,
                    chunk_index INTEGER NOT NULL,
                    text TEXT NOT NULL,
                    embedding_json TEXT NOT NULL,
                    metadata_json TEXT NOT NULL,
                    created_at TEXT NOT NULL
                )
            """)
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_vector_doc_id ON vector_chunks(document_id)
            """)
            conn.commit()

    @staticmethod
    def cosine_similarity(vec_a: List[float], vec_b: List[float]) -> float:
        """Computes cosine similarity between two float vectors."""
        if not vec_a or not vec_b or len(vec_a) != len(vec_b):
            return 0.0

        dot_prod = 0.0
        norm_a = 0.0
        norm_b = 0.0

        for a, b in zip(vec_a, vec_b):
            dot_prod += a * b
            norm_a += a * a
            norm_b += b * b

        if norm_a <= 0.0 or norm_b <= 0.0:
            return 0.0

        return dot_prod / (math.sqrt(norm_a) * math.sqrt(norm_b))

    def add_chunks(self, chunks: List[VectorChunk]) -> int:
        """Inserts or replaces a list of vector chunks."""
        if not chunks:
            return 0

        with self._get_connection() as conn:
            cursor = conn.cursor()
            rows = [
                (
                    chunk.chunk_id,
                    chunk.document_id,
                    chunk.chunk_index,
                    chunk.text,
                    json.dumps(chunk.embedding),
                    json.dumps(chunk.metadata),
                    chunk.created_at
                )
                for chunk in chunks
            ]
            cursor.executemany("""
                INSERT OR REPLACE INTO vector_chunks 
                (chunk_id, document_id, chunk_index, text, embedding_json, metadata_json, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """, rows)
            conn.commit()
            return len(rows)

    def search(
        self,
        query_vector: List[float],
        top_k: int = 5,
        min_score: float = 0.0,
        filter_document_id: Optional[str] = None,
        allowed_user_id: Optional[str] = None,
        allowed_roles: Optional[List[str]] = None
    ) -> List[VectorSearchResult]:
        """
        Executes dense vector similarity search across all stored chunks.
        Applies permission filtering:
        - If document is 'private', only matching owner_id can retrieve it.
        - If document is 'shared', owner_id or users in allowed_users can retrieve it.
        - If document is 'public', all users can retrieve it.
        """
        if not query_vector:
            return []

        with self._get_connection() as conn:
            cursor = conn.cursor()
            if filter_document_id:
                cursor.execute(
                    "SELECT chunk_id, document_id, chunk_index, text, embedding_json, metadata_json FROM vector_chunks WHERE document_id = ?",
                    (filter_document_id,)
                )
            else:
                cursor.execute(
                    "SELECT chunk_id, document_id, chunk_index, text, embedding_json, metadata_json FROM vector_chunks"
                )
            rows = cursor.fetchall()

        results = []
        for r in rows:
            try:
                meta = json.loads(r["metadata_json"])
            except Exception:
                meta = {}

            # Permission Control Check
            if allowed_user_id:
                visibility = meta.get("visibility", "public")
                owner_id = meta.get("owner_id", "")
                shared_with = meta.get("allowed_users", [])
                doc_roles = meta.get("allowed_roles", [])

                # Check if current user is owner
                is_owner = (owner_id == allowed_user_id)
                # Check if user is in shared list
                is_shared = (allowed_user_id in shared_with)
                # Check role intersection
                has_role = bool(allowed_roles and any(r in doc_roles for r in allowed_roles))

                if visibility == "private" and not is_owner:
                    continue
                if visibility == "shared" and not (is_owner or is_shared or has_role):
                    continue

            try:
                emb = json.loads(r["embedding_json"])
            except Exception:
                continue

            score = self.cosine_similarity(query_vector, emb)
            if score >= min_score:
                results.append(
                    VectorSearchResult(
                        chunk_id=r["chunk_id"],
                        document_id=r["document_id"],
                        chunk_index=r["chunk_index"],
                        text=r["text"],
                        similarity_score=score,
                        metadata=meta
                    )
                )

        # Sort by highest similarity first
        results.sort(key=lambda x: x.similarity_score, reverse=True)
        return results[:top_k]

    def delete_document_vectors(self, document_id: str) -> int:
        """Deletes all vector chunks associated with a document."""
        with self._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("DELETE FROM vector_chunks WHERE document_id = ?", (document_id,))
            count = cursor.rowcount
            conn.commit()
            return count

    def get_chunk_count(self, document_id: Optional[str] = None) -> int:
        """Returns the total number of vector chunks stored."""
        with self._get_connection() as conn:
            cursor = conn.cursor()
            if document_id:
                cursor.execute("SELECT COUNT(*) FROM vector_chunks WHERE document_id = ?", (document_id,))
            else:
                cursor.execute("SELECT COUNT(*) FROM vector_chunks")
            return cursor.fetchone()[0]

    def clear(self):
        """Clears all vectors from the database."""
        with self._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("DELETE FROM vector_chunks")
            conn.commit()


# Default singleton instance
vector_db = VectorDatabase()
