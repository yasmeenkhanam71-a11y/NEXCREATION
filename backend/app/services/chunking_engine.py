"""
Document Chunking Engine
Splits document text into semantically cohesive overlapping chunks.
Preserves paragraph and sentence boundaries, attaches source tracking metadata,
and supports section-aware chunking.
"""

import re
from typing import List, Dict, Any, Optional
from ..config import settings


class ChunkMetadata:
    """Carries provenance and structural coordinates for each text chunk."""
    def __init__(
        self,
        document_id: str,
        filename: str,
        chunk_index: int,
        start_char: int,
        end_char: int,
        section_title: Optional[str] = None,
        page_number: Optional[int] = None,
        row_number: Optional[int] = None,
        extra: Optional[Dict[str, Any]] = None
    ):
        self.document_id = document_id
        self.filename = filename
        self.chunk_index = chunk_index
        self.start_char = start_char
        self.end_char = end_char
        self.section_title = section_title
        self.page_number = page_number
        self.row_number = row_number
        self.extra = extra or {}

    def to_dict(self) -> Dict[str, Any]:
        d = {
            "document_id": self.document_id,
            "filename": self.filename,
            "chunk_index": self.chunk_index,
            "start_char": self.start_char,
            "end_char": self.end_char,
            "section_title": self.section_title,
            "page_number": self.page_number,
            "row_number": self.row_number,
        }
        d.update(self.extra)
        return d


class ProcessedChunk:
    """Represents a discrete text chunk with its provenance metadata."""
    def __init__(
        self,
        chunk_id: str,
        text: str,
        metadata: ChunkMetadata,
        token_estimate: int
    ):
        self.chunk_id = chunk_id
        self.text = text
        self.metadata = metadata
        self.token_estimate = token_estimate

    def to_dict(self) -> Dict[str, Any]:
        return {
            "chunk_id": self.chunk_id,
            "text": self.text,
            "metadata": self.metadata.to_dict(),
            "token_estimate": self.token_estimate
        }


class ChunkingEngine:
    """
    Semantic text splitter with recursive boundary preservation.
    Priority order for boundaries:
    1. Double line breaks (paragraphs)
    2. Single line breaks
    3. Sentence terminators (. ! ?)
    4. Semicolons and clauses
    5. Words / whitespace
    """
    def __init__(
        self,
        chunk_size: Optional[int] = None,
        chunk_overlap: Optional[int] = None
    ):
        self.chunk_size = chunk_size or getattr(settings, "CHUNK_SIZE", 500)
        self.chunk_overlap = chunk_overlap or getattr(settings, "CHUNK_OVERLAP", 50)

    def chunk_text(
        self,
        text: str,
        document_id: str,
        filename: str,
        sections: Optional[List[Dict[str, Any]]] = None,
        extra_metadata: Optional[Dict[str, Any]] = None
    ) -> List[ProcessedChunk]:
        """
        Splits text into chunks with source metadata.
        If structured sections (e.g. from Markdown, DOCX, or CSV) are provided,
        splits section by section to preserve structural context.
        """
        if not text or not text.strip():
            return []

        chunks: List[ProcessedChunk] = []
        chunk_counter = 0

        # Section-aware chunking if sections exist
        if sections and len(sections) > 1:
            running_char_offset = 0
            for sec in sections:
                sec_title = sec.get("title", "Section")
                sec_content = sec.get("content", "").strip()
                row_no = sec.get("row_number")
                page_no = sec.get("page_number")

                if not sec_content:
                    continue

                sec_chunks = self._split_raw_string(sec_content)
                for sc in sec_chunks:
                    start_pos = running_char_offset + sec_content.find(sc[:30])
                    end_pos = start_pos + len(sc)
                    meta = ChunkMetadata(
                        document_id=document_id,
                        filename=filename,
                        chunk_index=chunk_counter,
                        start_char=max(0, start_pos),
                        end_char=end_pos,
                        section_title=sec_title,
                        page_number=page_no,
                        row_number=row_no,
                        extra=extra_metadata
                    )
                    chunks.append(
                        ProcessedChunk(
                            chunk_id=f"{document_id}_chk_{chunk_counter}",
                            text=sc,
                            metadata=meta,
                            token_estimate=max(1, len(sc) // 4)
                        )
                    )
                    chunk_counter += 1

                running_char_offset += len(sec_content) + 2

            if chunks:
                return chunks

        # Standard sliding window with sentence boundary preservation
        raw_chunks = self._split_raw_string(text)
        current_offset = 0

        for text_part in raw_chunks:
            start_pos = text.find(text_part[:40], current_offset)
            if start_pos == -1:
                start_pos = current_offset
            end_pos = start_pos + len(text_part)
            current_offset = max(current_offset, end_pos - self.chunk_overlap)

            meta = ChunkMetadata(
                document_id=document_id,
                filename=filename,
                chunk_index=chunk_counter,
                start_char=start_pos,
                end_char=end_pos,
                section_title="General",
                extra=extra_metadata
            )
            chunks.append(
                ProcessedChunk(
                    chunk_id=f"{document_id}_chk_{chunk_counter}",
                    text=text_part,
                    metadata=meta,
                    token_estimate=max(1, len(text_part) // 4)
                )
            )
            chunk_counter += 1

        return chunks

    def _split_raw_string(self, text: str) -> List[str]:
        """Splits string using hierarchical separators and sliding window overlap."""
        text = text.strip()
        if len(text) <= self.chunk_size:
            return [text]

        # Split into initial paragraphs
        paragraphs = re.split(r'\n\s*\n', text)
        result_chunks = []
        current_buffer = []
        current_length = 0

        for p in paragraphs:
            p = p.strip()
            if not p:
                continue

            # If a single paragraph exceeds chunk size, split by sentences
            if len(p) > self.chunk_size:
                sentences = re.split(r'(?<=[.!?])\s+', p)
                for s in sentences:
                    s = s.strip()
                    if not s:
                        continue
                    if current_length + len(s) + 1 > self.chunk_size:
                        if current_buffer:
                            result_chunks.append(" ".join(current_buffer))
                            # Keep overlap from end of buffer
                            overlap_str = " ".join(current_buffer)
                            if len(overlap_str) > self.chunk_overlap:
                                overlap_words = overlap_str[-self.chunk_overlap:].split()[1:]
                                current_buffer = [" ".join(overlap_words)] if overlap_words else []
                                current_length = sum(len(x) + 1 for x in current_buffer)
                            else:
                                current_buffer = []
                                current_length = 0
                    current_buffer.append(s)
                    current_length += len(s) + 1
            else:
                if current_length + len(p) + 2 > self.chunk_size:
                    if current_buffer:
                        result_chunks.append("\n\n".join(current_buffer))
                        current_buffer = []
                        current_length = 0
                current_buffer.append(p)
                current_length += len(p) + 2

        if current_buffer:
            result_chunks.append("\n\n".join(current_buffer))

        return [c.strip() for c in result_chunks if c.strip()]


# Default singleton chunking engine
chunking_engine = ChunkingEngine()
