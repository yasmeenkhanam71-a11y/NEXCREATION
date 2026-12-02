"""
Application Configuration
Configurable settings loaded from environment variables or .env file.
"""

import os
from typing import List

try:
    from pydantic_settings import BaseSettings
    from pydantic import Field

    class Settings(BaseSettings):
        APP_NAME: str = "CreatorBot"
        APP_VERSION: str = "1.0.0"
        ENVIRONMENT: str = "development"
        DEBUG: bool = True
        HOST: str = "0.0.0.0"
        PORT: int = 8000

        # AI Provider configuration: "gemini", "openai", "claude", or "mock"
        AI_PROVIDER: str = Field(default="gemini", env="AI_PROVIDER")
        DEFAULT_MODEL: str = Field(default="gemini-3.5-flash", env="DEFAULT_MODEL")
        REASONING_MODEL: str = Field(default="gemini-3.1-pro-preview", env="REASONING_MODEL")
        EMBEDDING_MODEL: str = Field(default="gemini-embedding-2-preview", env="EMBEDDING_MODEL")

        # API Keys
        GEMINI_API_KEY: str = Field(default="", env="GEMINI_API_KEY")
        OPENAI_API_KEY: str = Field(default="", env="OPENAI_API_KEY")
        ANTHROPIC_API_KEY: str = Field(default="", env="ANTHROPIC_API_KEY")

        # Generation parameters
        DEFAULT_TEMPERATURE: float = 0.7
        DEFAULT_MAX_TOKENS: int = 4096
        DEFAULT_SYSTEM_INSTRUCTION: str = (
            "You are NEXORA, a world-class AI cognitive assistant providing clear, articulate, and accurate answers."
        )

        # Vector / Semantic Search
        VECTOR_SIMILARITY_THRESHOLD: float = 0.35
        DEFAULT_SEARCH_LIMIT: int = 10
        CHUNK_SIZE: int = 500
        CHUNK_OVERLAP: int = 50

        # Database & Cache (PostgreSQL & Redis)
        DATABASE_URL: str = Field(default="postgresql://postgres:postgres@localhost:5432/nexora_memory", env="DATABASE_URL")
        POSTGRES_URL: str = Field(default="", env="POSTGRES_URL")
        REDIS_URL: str = Field(default="redis://localhost:6379/0", env="REDIS_URL")

        # Memory System Configuration
        MEMORY_WINDOW_SIZE: int = 10  # Recent raw conversation messages kept in context
        MEMORY_SUMMARY_THRESHOLD: int = 16  # Turns before triggering rolling summarization
        TASK_CONTEXT_DEFAULT_TTL: int = 3600  # 1 hour default TTL for temporary task context
        PRIVACY_ENFORCE_REDACTION: bool = True  # Block/redact passwords, keys, and PII from memory
        REQUIRE_USER_APPROVAL_FOR_MEMORIES: bool = True  # Long-term memory requires user approval

        # CORS
        CORS_ORIGINS: List[str] = ["*"]

        class Config:
            env_file = ".env"
            env_file_encoding = "utf-8"
            extra = "ignore"

except ImportError:
    # Lightweight fallback when running standalone without pydantic_settings
    class Settings:
        APP_NAME: str = os.getenv("APP_NAME", "NEXORA Core AI Chatbot & Semantic Search")
        APP_VERSION: str = "1.0.0"
        ENVIRONMENT: str = os.getenv("ENVIRONMENT", "development")
        DEBUG: bool = os.getenv("DEBUG", "true").lower() in ("true", "1")
        HOST: str = os.getenv("HOST", "0.0.0.0")
        PORT: int = int(os.getenv("PORT", "8000"))

        AI_PROVIDER: str = os.getenv("AI_PROVIDER", "gemini")
        DEFAULT_MODEL: str = os.getenv("DEFAULT_MODEL", "gemini-3.5-flash")
        REASONING_MODEL: str = os.getenv("REASONING_MODEL", "gemini-3.1-pro-preview")
        EMBEDDING_MODEL: str = os.getenv("EMBEDDING_MODEL", "gemini-embedding-2-preview")

        GEMINI_API_KEY: str = os.getenv("GEMINI_API_KEY", "")
        OPENAI_API_KEY: str = os.getenv("OPENAI_API_KEY", "")
        ANTHROPIC_API_KEY: str = os.getenv("ANTHROPIC_API_KEY", "")

        DEFAULT_TEMPERATURE: float = float(os.getenv("DEFAULT_TEMPERATURE", "0.7"))
        DEFAULT_MAX_TOKENS: int = int(os.getenv("DEFAULT_MAX_TOKENS", "4096"))
        DEFAULT_SYSTEM_INSTRUCTION: str = os.getenv(
            "DEFAULT_SYSTEM_INSTRUCTION",
            "You are NEXORA, a world-class AI cognitive assistant providing clear, articulate, and accurate answers."
        )

        VECTOR_SIMILARITY_THRESHOLD: float = float(os.getenv("VECTOR_SIMILARITY_THRESHOLD", "0.35"))
        DEFAULT_SEARCH_LIMIT: int = int(os.getenv("DEFAULT_SEARCH_LIMIT", "10"))
        CHUNK_SIZE: int = int(os.getenv("CHUNK_SIZE", "500"))
        CHUNK_OVERLAP: int = int(os.getenv("CHUNK_OVERLAP", "50"))

        # Database & Cache (PostgreSQL & Redis)
        DATABASE_URL: str = os.getenv("DATABASE_URL", "postgresql://postgres:postgres@localhost:5432/nexora_memory")
        POSTGRES_URL: str = os.getenv("POSTGRES_URL", "")
        REDIS_URL: str = os.getenv("REDIS_URL", "redis://localhost:6379/0")

        # Memory System Configuration
        MEMORY_WINDOW_SIZE: int = int(os.getenv("MEMORY_WINDOW_SIZE", "10"))
        MEMORY_SUMMARY_THRESHOLD: int = int(os.getenv("MEMORY_SUMMARY_THRESHOLD", "16"))
        TASK_CONTEXT_DEFAULT_TTL: int = int(os.getenv("TASK_CONTEXT_DEFAULT_TTL", "3600"))
        PRIVACY_ENFORCE_REDACTION: bool = os.getenv("PRIVACY_ENFORCE_REDACTION", "true").lower() in ("true", "1")
        REQUIRE_USER_APPROVAL_FOR_MEMORIES: bool = os.getenv("REQUIRE_USER_APPROVAL_FOR_MEMORIES", "true").lower() in ("true", "1")

        CORS_ORIGINS: List[str] = ["*"]


settings = Settings()
