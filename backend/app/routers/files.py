"""
File Analysis Router
Endpoints for uploading, analyzing, and managing documents (PDF, Code, Datasets, Notes)
which are automatically chunked and indexed into the semantic search engine.
"""

from typing import List
from ..schemas.file import (
    AnalyzedFileCreate,
    AnalyzedFileResponse,
)
from ..services.file_service import file_service

try:
    from fastapi import APIRouter

    router = APIRouter(prefix="/api/v1/files", tags=["Analyzed Files"])

    @router.post("/analyze", response_model=AnalyzedFileResponse, summary="Analyze document and index for semantic search")
    async def analyze_file(file_data: AnalyzedFileCreate):
        """
        Submits text, code, or document content for analysis.
        Automatically chunks the content and indexes each section into the semantic search vector engine.
        """
        return await file_service.analyze_and_index_file(file_data)

    @router.get("", response_model=List[AnalyzedFileResponse], summary="List all analyzed documents")
    async def list_files():
        """Returns all analyzed files stored in the workspace."""
        return await file_service.list_files()

    @router.get("/{file_id}", summary="Get file details and content")
    async def get_file(file_id: str):
        """Retrieves raw content, summary, tags, and chunks for an analyzed file."""
        stored = await file_service.get_file(file_id)
        return {
            "id": stored.id,
            "filename": stored.filename,
            "file_type": stored.file_type,
            "content": stored.content,
            "summary": stored.summary,
            "tags": stored.tags,
            "chunks": [c.dict() for c in stored.chunks],
            "created_at": stored.created_at,
            "metadata": stored.metadata
        }

    @router.delete("/{file_id}", summary="Delete file and clean up vector index")
    async def delete_file(file_id: str):
        """Deletes an analyzed file and purges all its chunks from the semantic search index."""
        success = await file_service.delete_file(file_id)
        return {"success": success, "message": f"File '{file_id}' deleted."}

except ImportError:
    router = None
