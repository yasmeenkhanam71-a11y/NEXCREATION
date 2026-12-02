"""
Application Exceptions
Domain-specific exceptions for clean error signaling.
"""

from typing import Optional, Any, Dict


class AppException(Exception):
    """Base application exception."""
    def __init__(self, message: str, code: str = "INTERNAL_ERROR", status_code: int = 500, details: Optional[Dict[str, Any]] = None):
        super().__init__(message)
        self.message = message
        self.code = code
        self.status_code = status_code
        self.details = details or {}


class ConversationNotFoundException(AppException):
    def __init__(self, conversation_id: str):
        super().__init__(
            message=f"Conversation with ID '{conversation_id}' was not found.",
            code="CONVERSATION_NOT_FOUND",
            status_code=404,
            details={"conversation_id": conversation_id}
        )


class FileNotFoundException(AppException):
    def __init__(self, file_id: str):
        super().__init__(
            message=f"Analyzed file with ID '{file_id}' was not found.",
            code="FILE_NOT_FOUND",
            status_code=404,
            details={"file_id": file_id}
        )


class AIModelException(AppException):
    def __init__(self, message: str, provider: str, details: Optional[Dict[str, Any]] = None):
        super().__init__(
            message=f"AI Model Provider ({provider}) Error: {message}",
            code="AI_MODEL_ERROR",
            status_code=502,
            details=details or {}
        )


class SemanticSearchException(AppException):
    def __init__(self, message: str, details: Optional[Dict[str, Any]] = None):
        super().__init__(
            message=f"Semantic Search Error: {message}",
            code="SEMANTIC_SEARCH_ERROR",
            status_code=500,
            details=details or {}
        )


class ValidationException(AppException):
    def __init__(self, message: str, details: Optional[Dict[str, Any]] = None):
        super().__init__(
            message=message,
            code="VALIDATION_ERROR",
            status_code=422,
            details=details or {}
        )
