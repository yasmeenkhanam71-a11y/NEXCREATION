"""
Database & Cache Infrastructure (PostgreSQL & Redis)
Provides asynchronous interfaces for relational storage (PostgreSQL) and key-value cache (Redis).
Includes transparent local fallback adapters for standalone execution and automated testing.
"""

import asyncio
import json
import logging
import os
import re
import sqlite3
import time
from typing import Dict, Any, List, Optional, Tuple
from datetime import datetime, timezone

from ..config import settings

logger = logging.getLogger("nexora.database")


class PostgreSQLManager:
    """
    Manages persistent relational data for conversations, user-approved memories,
    and knowledge-base items. Supports PostgreSQL with automatic embedded SQLite fallback.
    """
    def __init__(self, db_url: Optional[str] = None):
        self.db_url = db_url or settings.POSTGRES_URL or settings.DATABASE_URL
        self._is_postgres = self.db_url.startswith("postgres")
        self._sqlite_conn: Optional[sqlite3.Connection] = None
        self._lock = asyncio.Lock()
        self._pg_pool = None
        self._initialized = False

    async def initialize(self):
        """Initializes tables and verifies connection."""
        if self._initialized:
            return

        async with self._lock:
            if self._initialized:
                return

            if self._is_postgres:
                try:
                    # Attempt native asyncpg connection if available
                    import asyncpg
                    self._pg_pool = await asyncpg.create_pool(self.db_url, min_size=1, max_size=10)
                    logger.info("Connected to PostgreSQL successfully.")
                    await self._create_postgres_tables()
                    self._initialized = True
                    return
                except Exception as e:
                    logger.warning(f"PostgreSQL connection failed ({e}). Falling back to embedded relational storage.")

            # Fallback to local SQLite storage with PostgreSQL compatible schema
            data_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "data")
            os.makedirs(data_dir, exist_ok=True)
            db_path = os.path.join(data_dir, "nexora_memory.db")
            self._sqlite_conn = sqlite3.connect(db_path, check_same_thread=False)
            self._sqlite_conn.row_factory = sqlite3.Row
            await self._create_sqlite_tables()
            self._initialized = True
            logger.info(f"Relational storage initialized at {db_path}")

    async def _create_sqlite_tables(self):
        """Creates tables in SQLite fallback."""
        cursor = self._sqlite_conn.cursor()

        # 1. Conversations table
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS conversations (
                id TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                title TEXT NOT NULL,
                system_instruction TEXT,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        # 2. Conversation Messages table
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS messages (
                id TEXT PRIMARY KEY,
                conversation_id TEXT NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                token_count INTEGER DEFAULT 0,
                created_at TEXT NOT NULL,
                FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
            )
        """)

        # 3. Rolling Conversation Summaries for long conversations
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS conversation_summaries (
                id TEXT PRIMARY KEY,
                conversation_id TEXT NOT NULL,
                summary_text TEXT NOT NULL,
                covered_turns INTEGER DEFAULT 0,
                created_at TEXT NOT NULL,
                FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
            )
        """)

        # 4. User-Approved Long-Term Memories (Privacy Controlled)
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS user_memories (
                id TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                category TEXT NOT NULL,
                fact TEXT NOT NULL,
                source_conversation_id TEXT,
                is_approved INTEGER DEFAULT 0,
                sensitivity_level TEXT DEFAULT 'normal',
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        # 5. Knowledge-Base Documents
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS knowledge_items (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                category TEXT DEFAULT 'general',
                tags TEXT DEFAULT '[]',
                source TEXT DEFAULT 'manual',
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        self._sqlite_conn.commit()

    async def _create_postgres_tables(self):
        """Creates tables in PostgreSQL."""
        if not self._pg_pool:
            return
        async with self._pg_pool.acquire() as conn:
            await conn.execute("""
                CREATE TABLE IF NOT EXISTS conversations (
                    id VARCHAR(64) PRIMARY KEY,
                    user_id VARCHAR(64) NOT NULL,
                    title TEXT NOT NULL,
                    system_instruction TEXT,
                    created_at TIMESTAMPTZ NOT NULL,
                    updated_at TIMESTAMPTZ NOT NULL
                );

                CREATE TABLE IF NOT EXISTS messages (
                    id VARCHAR(64) PRIMARY KEY,
                    conversation_id VARCHAR(64) NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                    role VARCHAR(32) NOT NULL,
                    content TEXT NOT NULL,
                    token_count INT DEFAULT 0,
                    created_at TIMESTAMPTZ NOT NULL
                );

                CREATE TABLE IF NOT EXISTS conversation_summaries (
                    id VARCHAR(64) PRIMARY KEY,
                    conversation_id VARCHAR(64) NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                    summary_text TEXT NOT NULL,
                    covered_turns INT DEFAULT 0,
                    created_at TIMESTAMPTZ NOT NULL
                );

                CREATE TABLE IF NOT EXISTS user_memories (
                    id VARCHAR(64) PRIMARY KEY,
                    user_id VARCHAR(64) NOT NULL,
                    category VARCHAR(64) NOT NULL,
                    fact TEXT NOT NULL,
                    source_conversation_id VARCHAR(64),
                    is_approved BOOLEAN DEFAULT FALSE,
                    sensitivity_level VARCHAR(32) DEFAULT 'normal',
                    created_at TIMESTAMPTZ NOT NULL,
                    updated_at TIMESTAMPTZ NOT NULL
                );

                CREATE TABLE IF NOT EXISTS knowledge_items (
                    id VARCHAR(64) PRIMARY KEY,
                    title TEXT NOT NULL,
                    content TEXT NOT NULL,
                    category VARCHAR(64) DEFAULT 'general',
                    tags JSONB DEFAULT '[]'::jsonb,
                    source VARCHAR(128) DEFAULT 'manual',
                    created_at TIMESTAMPTZ NOT NULL,
                    updated_at TIMESTAMPTZ NOT NULL
                );
            """)

    async def execute_query(self, query: str, params: Tuple = ()) -> List[Dict[str, Any]]:
        """Executes a SQL SELECT query and returns rows as dictionaries."""
        await self.initialize()

        if self._pg_pool:
            async with self._pg_pool.acquire() as conn:
                # Convert SQLite ? placeholders to PostgreSQL $1, $2 if needed
                pg_query = query
                if "?" in query:
                    parts = query.split("?")
                    new_q = []
                    for i, part in enumerate(parts[:-1]):
                        new_q.append(f"{part}${i+1}")
                    new_q.append(parts[-1])
                    pg_query = "".join(new_q)

                rows = await conn.fetch(pg_query, *params)
                return [dict(r) for r in rows]

        # SQLite execution
        def _run():
            cursor = self._sqlite_conn.cursor()
            cursor.execute(query, params)
            rows = cursor.fetchall()
            return [dict(row) for row in rows]

        loop = asyncio.get_event_loop()
        return await loop.run_in_executor(None, _run)

    async def execute_write(self, query: str, params: Tuple = ()) -> int:
        """Executes an INSERT, UPDATE, or DELETE query and returns affected rows count."""
        await self.initialize()

        if self._pg_pool:
            async with self._pg_pool.acquire() as conn:
                pg_query = query
                if "?" in query:
                    parts = query.split("?")
                    new_q = []
                    for i, part in enumerate(parts[:-1]):
                        new_q.append(f"{part}${i+1}")
                    new_q.append(parts[-1])
                    pg_query = "".join(new_q)

                status = await conn.execute(pg_query, *params)
                return 1

        def _run():
            cursor = self._sqlite_conn.cursor()
            cursor.execute(query, params)
            self._sqlite_conn.commit()
            return cursor.rowcount

        loop = asyncio.get_event_loop()
        return await loop.run_in_executor(None, _run)


class RedisCacheManager:
    """
    Manages temporary task context and active conversation session cache.
    Connects to Redis if available, or seamlessly uses an asynchronous
    in-memory cache with genuine TTL expiration and key-pattern matching.
    """
    def __init__(self, redis_url: Optional[str] = None):
        self.redis_url = redis_url or settings.REDIS_URL
        self._redis_client = None
        self._memory_store: Dict[str, Dict[str, Any]] = {}  # key -> {value, expires_at}
        self._lock = asyncio.Lock()
        self._connected = False

    async def initialize(self):
        """Attempts connection to Redis, otherwise initializes fast in-memory cache."""
        if self._connected:
            return

        async with self._lock:
            if self._connected:
                return

            try:
                import redis.asyncio as aioredis
                client = aioredis.from_url(self.redis_url, decode_responses=True, socket_timeout=1.5)
                await client.ping()
                self._redis_client = client
                self._connected = True
                logger.info("Connected to Redis server successfully.")
                return
            except Exception as e:
                logger.info(f"Redis server unavailable ({e}). Using in-memory TTL caching engine.")

            self._connected = True

    async def get(self, key: str) -> Optional[str]:
        """Gets a value by key."""
        await self.initialize()

        if self._redis_client:
            try:
                return await self._redis_client.get(key)
            except Exception:
                pass

        # In-memory check with TTL verification
        entry = self._memory_store.get(key)
        if not entry:
            return None

        if entry["expires_at"] and time.time() > entry["expires_at"]:
            del self._memory_store[key]
            return None

        return entry["value"]

    async def set(self, key: str, value: str, ttl_seconds: Optional[int] = None) -> bool:
        """Sets a key-value pair with optional TTL."""
        await self.initialize()

        if self._redis_client:
            try:
                if ttl_seconds:
                    await self._redis_client.setex(key, ttl_seconds, value)
                else:
                    await self._redis_client.set(key, value)
                return True
            except Exception:
                pass

        exp = (time.time() + ttl_seconds) if ttl_seconds else None
        self._memory_store[key] = {
            "value": value,
            "expires_at": exp
        }
        return True

    async def delete(self, key: str) -> bool:
        """Deletes a key."""
        await self.initialize()

        if self._redis_client:
            try:
                res = await self._redis_client.delete(key)
                return res > 0
            except Exception:
                pass

        return bool(self._memory_store.pop(key, None))

    async def keys(self, pattern: str = "*") -> List[str]:
        """Lists keys matching a pattern (e.g. 'task:*')."""
        await self.initialize()

        if self._redis_client:
            try:
                return await self._redis_client.keys(pattern)
            except Exception:
                pass

        regex = re.compile("^" + pattern.replace("*", ".*") + "$")
        now = time.time()
        matching = []

        for k in list(self._memory_store.keys()):
            entry = self._memory_store[k]
            if entry["expires_at"] and now > entry["expires_at"]:
                del self._memory_store[k]
                continue
            if regex.match(k):
                matching.append(k)

        return matching

    async def hset(self, hash_name: str, mapping: Dict[str, str]) -> bool:
        """Stores a dictionary hash."""
        await self.initialize()

        if self._redis_client:
            try:
                await self._redis_client.hset(hash_name, mapping=mapping)
                return True
            except Exception:
                pass

        raw_json = json.dumps(mapping)
        return await self.set(hash_name, raw_json)

    async def hgetall(self, hash_name: str) -> Dict[str, str]:
        """Retrieves all fields from a hash."""
        await self.initialize()

        if self._redis_client:
            try:
                return await self._redis_client.hgetall(hash_name)
            except Exception:
                pass

        val = await self.get(hash_name)
        if not val:
            return {}
        try:
            return json.loads(val)
        except Exception:
            return {}


# Singletons
db_manager = PostgreSQLManager()
cache_manager = RedisCacheManager()
