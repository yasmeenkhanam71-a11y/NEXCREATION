"""
Global Error Handlers
Transforms application exceptions into structured, standard JSON responses.
"""

from datetime import datetime, timezone
from typing import Any, Dict
from .exceptions import AppException


def format_error_response(code: str, message: str, details: Dict[str, Any] = None) -> Dict[str, Any]:
    return {
        "success": False,
        "error": {
            "code": code,
            "message": message,
            "details": details or {}
        },
        "timestamp": datetime.now(timezone.utc).isoformat()
    }


def register_error_handlers(app: Any):
    """
    Registers exception handlers onto a FastAPI application instance.
    """
    try:
        from fastapi import Request
        from fastapi.responses import JSONResponse
        from fastapi.exceptions import RequestValidationError
        from starlette.exceptions import HTTPException as StarletteHTTPException

        @app.exception_handler(AppException)
        async def app_exception_handler(request: Request, exc: AppException):
            return JSONResponse(
                status_code=exc.status_code,
                content=format_error_response(exc.code, exc.message, exc.details)
            )

        @app.exception_handler(RequestValidationError)
        async def validation_exception_handler(request: Request, exc: RequestValidationError):
            return JSONResponse(
                status_code=422,
                content=format_error_response("VALIDATION_ERROR", "Request validation failed.", {"errors": exc.errors()})
            )

        @app.exception_handler(StarletteHTTPException)
        async def http_exception_handler(request: Request, exc: StarletteHTTPException):
            return JSONResponse(
                status_code=exc.status_code,
                content=format_error_response("HTTP_ERROR", str(exc.detail), {"status_code": exc.status_code})
            )

        @app.exception_handler(Exception)
        async def general_exception_handler(request: Request, exc: Exception):
            return JSONResponse(
                status_code=500,
                content=format_error_response("INTERNAL_SERVER_ERROR", str(exc))
            )

    except ImportError:
        # FastAPI not installed in testing environment; pass gracefully
        pass
