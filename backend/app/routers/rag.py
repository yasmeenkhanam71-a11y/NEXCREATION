"""
RAG Router
REST API endpoints for Document Ingestion (PDF, DOCX, TXT, CSV, MD, JSON),
Vector Search, Permission Controls, and Grounded RAG Query Answering.
"""

from typing import List, Dict, Any, Optional
import base64

from ..schemas.rag import (
    DocumentUploadRequest,
    DocumentResponse,
    RAGSearchRequest,
    RAGSearchResponse,
    RAGQueryRequest,
    RAGQueryResponse,
    RAGSearchHistoryItem,
    RAGHistoryListResponse,
    RAGRerunResponse,
    RAGAnalyticsResponse,
)
from ..services.rag_service import rag_service
from ..services.sentiment_analysis_service import sentiment_analysis_service

try:
    from fastapi import APIRouter, HTTPException, Query, UploadFile, File, Form, Body
    from fastapi.responses import HTMLResponse

    router = APIRouter(prefix="/api/v1/rag", tags=["RAG & Document Processing"])

    @router.post(
        "/documents/upload",
        response_model=DocumentResponse,
        summary="Upload and process a document file (PDF, DOCX, TXT, CSV, MD, JSON)"
    )
    async def upload_document_file(
        file: UploadFile = File(...),
        owner_id: str = Form("default_user"),
        visibility: str = Form("public"),
        allowed_users: Optional[str] = Form(None),  # comma-separated
        allowed_roles: Optional[str] = Form(None),  # comma-separated
        tags: Optional[str] = Form(None)  # comma-separated
    ):
        """
        Ingests a document through the complete pipeline:
        Validate → Extract → Chunk → Embed → Store in Vector Database.
        """
        try:
            content_bytes = await file.read()
            users_list = [u.strip() for u in allowed_users.split(",")] if allowed_users else []
            roles_list = [r.strip() for r in allowed_roles.split(",")] if allowed_roles else []
            tags_list = [t.strip() for t in tags.split(",")] if tags else []

            doc = await rag_service.upload_and_process_document(
                filename=file.filename or "uploaded_document.txt",
                file_bytes=content_bytes,
                owner_id=owner_id,
                visibility=visibility,
                allowed_users=users_list,
                allowed_roles=roles_list,
                tags=tags_list
            )
            return doc
        except ValueError as ve:
            raise HTTPException(status_code=400, detail=str(ve))
        except Exception as e:
            raise HTTPException(status_code=500, detail=f"Processing failed: {str(e)}")

    @router.post(
        "/documents/text",
        response_model=DocumentResponse,
        summary="Ingest raw text/markdown/CSV content directly"
    )
    async def ingest_document_text(request: DocumentUploadRequest):
        """Ingests raw text or base64 encoded document content."""
        try:
            file_bytes = None
            if request.content_base64:
                file_bytes = base64.b64decode(request.content_base64)

            doc = await rag_service.upload_and_process_document(
                filename=request.filename,
                file_bytes=file_bytes,
                content_text=request.content_text,
                owner_id=request.owner_id,
                visibility=request.visibility,
                allowed_users=request.allowed_users,
                allowed_roles=request.allowed_roles,
                tags=request.tags,
                extra_metadata=request.extra_metadata
            )
            return doc
        except ValueError as ve:
            raise HTTPException(status_code=400, detail=str(ve))
        except Exception as e:
            raise HTTPException(status_code=500, detail=f"Ingestion failed: {str(e)}")

    @router.get(
        "/documents",
        response_model=List[DocumentResponse],
        summary="List all indexed documents with permission filtering"
    )
    async def list_documents(
        user_id: str = Query("default_user"),
        user_roles: Optional[str] = Query(None, description="Comma-separated roles"),
        tag: Optional[str] = Query(None, description="Filter by tag")
    ):
        """Lists documents visible to the requesting user based on permission controls."""
        roles_list = [r.strip() for r in user_roles.split(",")] if user_roles else []
        return await rag_service.list_documents(user_id=user_id, user_roles=roles_list, tag=tag)

    @router.get(
        "/documents/{document_id}",
        response_model=DocumentResponse,
        summary="Get document details by ID"
    )
    async def get_document(
        document_id: str,
        user_id: str = Query("default_user"),
        user_roles: Optional[str] = Query(None)
    ):
        """Retrieves document metadata if the user has permission."""
        roles_list = [r.strip() for r in user_roles.split(",")] if user_roles else []
        doc = await rag_service.get_document(document_id, user_id=user_id, user_roles=roles_list)
        if not doc:
            raise HTTPException(status_code=404, detail="Document not found or access denied.")
        return doc

    @router.delete(
        "/documents/{document_id}",
        summary="Delete a document and cascade delete all its vector embeddings"
    )
    async def delete_document(
        document_id: str,
        user_id: str = Query("default_user"),
        user_roles: Optional[str] = Query(None)
    ):
        """Cascading deletion of document metadata and vector embeddings."""
        try:
            roles_list = [r.strip() for r in user_roles.split(",")] if user_roles else []
            await rag_service.delete_document(document_id, user_id=user_id, user_roles=roles_list)
            return {"status": "deleted", "document_id": document_id}
        except ValueError as ve:
            raise HTTPException(status_code=404, detail=str(ve))
        except PermissionError as pe:
            raise HTTPException(status_code=403, detail=str(pe))
        except Exception as e:
            raise HTTPException(status_code=500, detail=str(e))

    @router.post(
        "/search",
        response_model=RAGSearchResponse,
        summary="Semantic vector search across document chunks with permissions"
    )
    async def search_vectors(request: RAGSearchRequest):
        """Performs dense vector similarity search across all accessible document chunks."""
        return await rag_service.search(
            query=request.query,
            user_id=request.user_id,
            user_roles=request.user_roles,
            top_k=request.top_k,
            min_score=request.min_score,
            filter_document_id=request.filter_document_id
        )

    @router.post(
        "/query",
        response_model=RAGQueryResponse,
        summary="End-to-End RAG: Retrieve context and generate grounded answer"
    )
    async def query_rag(request: RAGQueryRequest):
        """
        Executes end-to-end RAG question answering.
        Retrieves relevant authorized citations and generates an answer that
        strictly distinguishes retrieved information from AI synthesis.
        """
        return await rag_service.query_and_generate(
            query=request.query,
            user_id=request.user_id,
            user_roles=request.user_roles,
            top_k=request.top_k,
            min_score=request.min_score,
            filter_document_id=request.filter_document_id,
            model=request.model,
            temperature=request.temperature
        )

    @router.get(
        "/history",
        response_model=RAGHistoryListResponse,
        summary="View local search query history for the user"
    )
    async def get_search_history(
        user_id: str = Query("default_user"),
        search_type: Optional[str] = Query(None, description="'search' or 'query'"),
        limit: int = Query(50, ge=1, le=200)
    ):
        """Retrieves user's recorded search and RAG query history with execution counts."""
        items = await rag_service.get_history(user_id=user_id, search_type=search_type, limit=limit)
        return RAGHistoryListResponse(items=items, total_count=len(items))

    @router.post(
        "/history/{history_id}/rerun",
        response_model=RAGRerunResponse,
        summary="Re-run a previous search or RAG query from history"
    )
    async def rerun_history_query(
        history_id: str,
        user_id: str = Query("default_user"),
        user_roles: Optional[str] = Query(None)
    ):
        """Re-runs a previous search query with saved filters, top_k, and min_score parameters."""
        try:
            roles_list = [r.strip() for r in user_roles.split(",")] if user_roles else []
            return await rag_service.rerun_history(history_id=history_id, user_id=user_id, user_roles=roles_list)
        except ValueError as ve:
            raise HTTPException(status_code=404, detail=str(ve))
        except Exception as e:
            raise HTTPException(status_code=500, detail=str(e))

    @router.delete(
        "/history/{history_id}",
        summary="Delete a single query from local history"
    )
    async def delete_history_item(
        history_id: str,
        user_id: str = Query("default_user")
    ):
        """Deletes a single search entry from local history."""
        deleted = await rag_service.delete_history_item(history_id=history_id, user_id=user_id)
        if not deleted:
            raise HTTPException(status_code=404, detail="History entry not found.")
        return {"status": "deleted", "history_id": history_id}

    @router.delete(
        "/history",
        summary="Clear all local search history for the user"
    )
    async def clear_search_history(
        user_id: str = Query("default_user")
    ):
        """Clears all search history entries for the specified user."""
        count = await rag_service.clear_history(user_id=user_id)
        return {"status": "cleared", "deleted_count": count}

    @router.post(
        "/analytics/sentiment-trends",
        response_model=RAGAnalyticsResponse,
        summary="Compute sentiment and trend analysis for document search results"
    )
    async def get_sentiment_trends(request: RAGSearchRequest):
        """
        Executes vector search and performs deep lexical sentiment & trend analysis across retrieved passages.
        Returns document-level aggregates, chunk scores, and Recharts-ready data points.
        """
        search_res = await rag_service.search(
            query=request.query,
            user_id=request.user_id,
            user_roles=request.user_roles,
            top_k=request.top_k,
            min_score=request.min_score,
            filter_document_id=request.filter_document_id
        )
        analytics = sentiment_analysis_service.analyze_search_results(
            query=request.query,
            citations=search_res.results
        )
        analytics.visualization_url = f"/api/v1/rag/analytics/visualize?query={request.query}&user_id={request.user_id}"
        return analytics

    @router.get(
        "/analytics/visualize",
        response_class=HTMLResponse,
        summary="Interactive Recharts data visualization dashboard"
    )
    async def visualize_recharts_dashboard(
        query: str = Query("system architecture", description="Search query to visualize"),
        user_id: str = Query("default_user"),
        top_k: int = Query(6, ge=1, le=20),
        min_score: float = Query(0.10, ge=0.0, le=1.0),
        filter_document_id: Optional[str] = Query(None)
    ):
        """
        Renders a full-screen, responsive React 18 + Recharts interactive analytics dashboard.
        Features AreaChart, BarChart, and Donut PieChart of sentiment & search relevance trends.
        """
        search_res = await rag_service.search(
            query=query,
            user_id=user_id,
            top_k=top_k,
            min_score=min_score,
            filter_document_id=filter_document_id
        )
        analytics = sentiment_analysis_service.analyze_search_results(
            query=query,
            citations=search_res.results
        )
        html = sentiment_analysis_service.render_recharts_dashboard_html(analytics)
        return HTMLResponse(content=html, status_code=200)

except ImportError:
    router = None
