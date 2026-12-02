"""
File Service
Handles storing, chunking, and analyzing documents (PDF, Code, Datasets, Text),
and indexes sections directly into the semantic search engine.
"""

import uuid
from typing import List, Dict, Optional
from datetime import datetime, timezone

from ..schemas.file import (
    AnalyzedFileCreate,
    AnalyzedFileResponse,
    FileChunk,
)
from ..core.exceptions import FileNotFoundException, ValidationException
from ..config import settings
from .semantic_search_service import semantic_search_service


class StoredAnalyzedFile:
    def __init__(
        self,
        file_id: str,
        filename: str,
        file_type: str,
        content: str,
        summary: str,
        tags: List[str],
        chunks: List[FileChunk],
        metadata: Dict
    ):
        self.id = file_id
        self.filename = filename
        self.file_type = file_type
        self.content = content
        self.summary = summary
        self.tags = tags
        self.chunks = chunks
        self.metadata = metadata
        self.created_at = datetime.now(timezone.utc).isoformat()


class FileService:
    def __init__(self):
        self._files: Dict[str, StoredAnalyzedFile] = {}

    async def analyze_and_index_file(self, file_data: AnalyzedFileCreate) -> AnalyzedFileResponse:
        """
        Processes a file, generates summary and semantic chunks,
        and indexes chunks into the semantic search engine.
        """
        content = file_data.content.strip()
        if not content:
            raise ValidationException("File content cannot be empty.")

        file_id = f"file_{uuid.uuid4().hex[:10]}"
        chunks = self._chunk_content(content, chunk_size=settings.CHUNK_SIZE, overlap=settings.CHUNK_OVERLAP)

        summary = file_data.summary or self._generate_auto_summary(file_data.filename, content, chunks)

        stored = StoredAnalyzedFile(
            file_id=file_id,
            filename=file_data.filename,
            file_type=file_data.file_type,
            content=content,
            summary=summary,
            tags=file_data.tags,
            chunks=chunks,
            metadata=file_data.metadata or {}
        )
        self._files[file_id] = stored

        # Index each chunk in the semantic search engine
        for chunk in chunks:
            await semantic_search_service.index_file_chunk(
                file_id=file_id,
                filename=file_data.filename,
                file_type=file_data.file_type,
                chunk_index=chunk.chunk_index,
                chunk_text=chunk.text,
                tags=file_data.tags
            )

        return AnalyzedFileResponse(
            id=stored.id,
            filename=stored.filename,
            file_type=stored.file_type,
            content_length=len(stored.content),
            summary=stored.summary,
            tags=stored.tags,
            chunks_count=len(stored.chunks),
            created_at=stored.created_at,
            metadata=stored.metadata
        )

    async def list_files(self) -> List[AnalyzedFileResponse]:
        """Lists all analyzed files."""
        return [
            AnalyzedFileResponse(
                id=f.id,
                filename=f.filename,
                file_type=f.file_type,
                content_length=len(f.content),
                summary=f.summary,
                tags=f.tags,
                chunks_count=len(f.chunks),
                created_at=f.created_at,
                metadata=f.metadata
            )
            for f in self._files.values()
        ]

    async def get_file(self, file_id: str) -> StoredAnalyzedFile:
        """Retrieves raw stored file details."""
        if file_id not in self._files:
            raise FileNotFoundException(file_id)
        return self._files[file_id]

    async def delete_file(self, file_id: str) -> bool:
        """Deletes a file and cleans up its vector indexes."""
        if file_id not in self._files:
            raise FileNotFoundException(file_id)
        del self._files[file_id]
        await semantic_search_service.remove_file(file_id)
        return True

    def _chunk_content(self, text: str, chunk_size: int = 500, overlap: int = 50) -> List[FileChunk]:
        """Splits content into semantically coherent overlapping windows."""
        paragraphs = text.split("\n\n")
        chunks = []
        current_chunk = []
        current_length = 0

        for para in paragraphs:
            para = para.strip()
            if not para:
                continue

            if current_length + len(para) > chunk_size and current_chunk:
                chunk_str = "\n\n".join(current_chunk)
                chunks.append(FileChunk(
                    chunk_index=len(chunks),
                    text=chunk_str,
                    token_estimate=len(chunk_str) // 4
                ))
                # Keep tail for overlap
                current_chunk = [current_chunk[-1]] if overlap > 0 else []
                current_length = len(current_chunk[0]) if current_chunk else 0

            current_chunk.append(para)
            current_length += len(para)

        if current_chunk:
            chunk_str = "\n\n".join(current_chunk)
            chunks.append(FileChunk(
                chunk_index=len(chunks),
                text=chunk_str,
                token_estimate=len(chunk_str) // 4
            ))

        return chunks

    def _generate_auto_summary(self, filename: str, content: str, chunks: List[FileChunk]) -> str:
        words_count = len(content.split())
        preview = content[:200].replace("\n", " ").strip()
        return f"{filename} ({words_count} words, {len(chunks)} sections): {preview}..."


# Global singleton instance for injection
file_service = FileService()
