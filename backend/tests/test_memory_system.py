"""
Comprehensive Unit Tests for the Memory System Architecture.
Tests all 4 subsystems:
1. Current Conversation Context & Rolling Summarization
2. User-Approved Long-Term Memory & Privacy Controls
3. Temporary Task Context with Redis TTL
4. Knowledge-Base Information & Search
5. Privacy Guard & Sensitive Data Redaction
6. Unified Memory Context Assembly
"""

import asyncio
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.schemas.memory import (
    ProposeMemoryRequest,
    ApproveMemoryRequest,
    SaveTaskContextRequest,
    AddKnowledgeRequest
)
from app.services.memory_service import (
    ConversationContextManager,
    LongTermMemoryManager,
    TemporaryTaskContextManager,
    KnowledgeBaseManager,
    MemoryService,
    memory_service
)
from app.services.privacy_guard import PrivacyGuard, privacy_guard
from app.core.database import PostgreSQLManager, RedisCacheManager


class TestPrivacyGuard(unittest.TestCase):
    def setUp(self):
        self.guard = PrivacyGuard()

    def test_api_key_detection(self):
        # OpenAI style key
        res = self.guard.scan("Here is my key: sk-abcdef1234567890abcdef123456")
        self.assertFalse(res.is_safe)
        self.assertIn("OPENAI_API_KEY", res.flagged_categories)
        self.assertIn("[REDACTED_OPENAI_API_KEY]", res.redacted_text)

        # Google API Key style
        res2 = self.guard.scan("AIzaSyB12345678901234567890123456789012")
        self.assertFalse(res2.is_safe)
        self.assertIn("GOOGLE_API_KEY", res2.flagged_categories)

    def test_credit_card_detection(self):
        res = self.guard.scan("Charge card 4532-1234-5678-9012 for the purchase")
        self.assertFalse(res.is_safe)
        self.assertIn("CREDIT_CARD", res.flagged_categories)
        self.assertIn("[REDACTED_PAYMENT_CARD]", res.redacted_text)

    def test_password_detection(self):
        res = self.guard.scan("My database password = 'super_secret_pass_123' please keep it")
        self.assertFalse(res.is_safe)
        self.assertIn("PASSWORD", res.flagged_categories)
        self.assertIn("[REDACTED_PASSWORD]", res.redacted_text)

    def test_safe_content(self):
        res = self.guard.scan("I prefer concise bullet points and I am building an Android application in Kotlin.")
        self.assertTrue(res.is_safe)
        self.assertEqual(len(res.flagged_categories), 0)
        self.assertEqual(res.redacted_text, "I prefer concise bullet points and I am building an Android application in Kotlin.")


class TestConversationContext(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.conv_mgr = ConversationContextManager()
        self.conv_id = f"test_conv_{id(self)}"
        self.user_id = "test_user_alice"

    def tearDown(self):
        self.loop.close()

    def test_add_and_retrieve_messages(self):
        # Add messages
        msg1 = self.loop.run_until_complete(
            self.conv_mgr.add_message(self.conv_id, self.user_id, "user", "Hello, how does the memory system work?")
        )
        msg2 = self.loop.run_until_complete(
            self.conv_mgr.add_message(self.conv_id, self.user_id, "model", "It organizes memory into 4 distinct layers.")
        )

        ctx = self.loop.run_until_complete(self.conv_mgr.get_context(self.conv_id))
        self.assertEqual(ctx.conversation_id, self.conv_id)
        self.assertEqual(len(ctx.recent_messages), 2)
        self.assertEqual(ctx.recent_messages[0]["content"], "Hello, how does the memory system work?")
        self.assertEqual(ctx.recent_messages[1]["content"], "It organizes memory into 4 distinct layers.")

    def test_long_conversation_rolling_summarization(self):
        """Tests that long conversations condense older turns into a rolling summary."""
        # Lower summary threshold for unit testing
        self.conv_mgr.summary_threshold = 4
        self.conv_mgr.window_size = 2

        # Add 6 turns
        for i in range(6):
            role = "user" if i % 2 == 0 else "model"
            self.loop.run_until_complete(
                self.conv_mgr.add_message(self.conv_id, self.user_id, role, f"Turn number {i}: discussing architectural topic {i}")
            )

        ctx = self.loop.run_until_complete(self.conv_mgr.get_context(self.conv_id, window=2))
        self.assertEqual(len(ctx.recent_messages), 2)
        self.assertIsNotNone(ctx.rolling_summary)
        self.assertIn("Prior discussion recap", ctx.rolling_summary)


class TestUserApprovedLongTermMemory(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.mem_mgr = LongTermMemoryManager()
        self.user_id = f"user_bob_{id(self)}"

    def tearDown(self):
        # Clean up user records
        self.loop.run_until_complete(self.mem_mgr.clear_all_memories(self.user_id))
        self.loop.close()

    def test_propose_and_approve_memory(self):
        # 1. Propose memory (unapproved by default)
        success, item, err = self.loop.run_until_complete(
            self.mem_mgr.propose_memory(
                user_id=self.user_id,
                fact="User prefers Python with FastAPI for backend services",
                category="preference"
            )
        )
        self.assertTrue(success)
        self.assertFalse(item.is_approved)

        # 2. Verify it does not appear in active approved memories
        approved_before = self.loop.run_until_complete(
            self.mem_mgr.list_memories(self.user_id, only_approved=True)
        )
        self.assertEqual(len(approved_before), 0)

        # 3. User approves memory
        approved_item = self.loop.run_until_complete(
            self.mem_mgr.approve_memory(item.id, self.user_id)
        )
        self.assertIsNotNone(approved_item)
        self.assertTrue(approved_item.is_approved)

        # 4. Verify it now appears in active approved memories
        approved_after = self.loop.run_until_complete(
            self.mem_mgr.list_memories(self.user_id, only_approved=True)
        )
        self.assertEqual(len(approved_after), 1)
        self.assertEqual(approved_after[0].fact, "User prefers Python with FastAPI for backend services")

    def test_sensitive_data_rejected_from_memory(self):
        """Verifies Privacy Guard prevents storing credentials in long-term memory."""
        success, item, reason = self.loop.run_until_complete(
            self.mem_mgr.propose_memory(
                user_id=self.user_id,
                fact="User API key is sk-123456789012345678901234567890",
                category="credentials"
            )
        )
        self.assertFalse(success)
        self.assertIsNone(item)
        self.assertIn("Privacy Guard rejected", reason)

    def test_user_memory_deletion_and_gdpr_clear(self):
        # Propose and auto-approve 2 memories
        self.loop.run_until_complete(
            self.mem_mgr.propose_memory(self.user_id, "User lives in Vancouver", "location", auto_approve=True)
        )
        _, item2, _ = self.loop.run_until_complete(
            self.mem_mgr.propose_memory(self.user_id, "User uses Neovim editor", "tools", auto_approve=True)
        )

        # Delete 1 item
        del_res = self.loop.run_until_complete(self.mem_mgr.delete_memory(item2.id, self.user_id))
        self.assertTrue(del_res)

        remaining = self.loop.run_until_complete(self.mem_mgr.list_memories(self.user_id))
        self.assertEqual(len(remaining), 1)

        # GDPR clear all
        cleared_count = self.loop.run_until_complete(self.mem_mgr.clear_all_memories(self.user_id))
        self.assertEqual(cleared_count, 1)

        final_check = self.loop.run_until_complete(self.mem_mgr.list_memories(self.user_id))
        self.assertEqual(len(final_check), 0)


class TestTemporaryTaskContext(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.task_mgr = TemporaryTaskContextManager()
        self.task_id = f"task_{id(self)}"

    def tearDown(self):
        self.loop.run_until_complete(self.task_mgr.delete_context(self.task_id))
        self.loop.close()

    def test_save_and_retrieve_task_context(self):
        ctx = self.loop.run_until_complete(
            self.task_mgr.save_context(
                task_id=self.task_id,
                variables={"step": 2, "target_language": "kotlin", "model": "gemini-3.5-flash"},
                scratchpad="Analyzing Android project dependencies",
                ttl_seconds=3600
            )
        )
        self.assertEqual(ctx.task_id, self.task_id)
        self.assertEqual(ctx.variables["target_language"], "kotlin")

        # Retrieve
        fetched = self.loop.run_until_complete(self.task_mgr.get_context(self.task_id))
        self.assertIsNotNone(fetched)
        self.assertEqual(fetched.scratchpad, "Analyzing Android project dependencies")

        # Update variable
        self.loop.run_until_complete(self.task_mgr.update_variable(self.task_id, "step", 3))
        updated = self.loop.run_until_complete(self.task_mgr.get_context(self.task_id))
        self.assertEqual(updated.variables["step"], 3)


class TestKnowledgeBase(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.kb_mgr = KnowledgeBaseManager()

    def tearDown(self):
        self.loop.close()

    def test_add_and_search_knowledge(self):
        item = self.loop.run_until_complete(
            self.kb_mgr.add_knowledge(
                title="PostgreSQL Memory Architecture Guidelines",
                content="Relational tables store conversation summaries, user memories, and structured knowledge docs.",
                category="architecture",
                tags=["postgresql", "memory", "database"]
            )
        )
        self.assertIsNotNone(item.id)

        # Search by keyword
        search_res = self.loop.run_until_complete(
            self.kb_mgr.search_knowledge("PostgreSQL memory guidelines")
        )
        self.assertGreater(len(search_res), 0)
        found_titles = [k.title for k in search_res]
        self.assertIn("PostgreSQL Memory Architecture Guidelines", found_titles)


class TestUnifiedMemoryService(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.user_id = f"user_eve_{id(self)}"
        self.conv_id = f"conv_eve_{id(self)}"
        self.task_id = f"task_eve_{id(self)}"

    def tearDown(self):
        self.loop.run_until_complete(memory_service.long_term.clear_all_memories(self.user_id))
        self.loop.run_until_complete(memory_service.task_context.delete_context(self.task_id))
        self.loop.close()

    def test_assembled_context_generation(self):
        # 1. Populate long-term memory
        self.loop.run_until_complete(
            memory_service.long_term.propose_memory(
                user_id=self.user_id,
                fact="User specializes in Android Jetpack Compose and Kotlin",
                category="skills",
                auto_approve=True
            )
        )

        # 2. Populate conversation turn
        self.loop.run_until_complete(
            memory_service.conversations.add_message(
                conversation_id=self.conv_id,
                user_id=self.user_id,
                role="user",
                content="How should I design the UI layout?"
            )
        )

        # 3. Populate task context
        self.loop.run_until_complete(
            memory_service.task_context.save_context(
                task_id=self.task_id,
                variables={"framework": "Jetpack Compose", "theme": "Material 3"}
            )
        )

        # 4. Populate knowledge base
        self.loop.run_until_complete(
            memory_service.knowledge.add_knowledge(
                title="Material 3 Jetpack Compose Standards",
                content="Always utilize Scaffold, dynamic color schemes, and 48dp minimum touch targets.",
                category="android"
            )
        )

        # 5. Assemble unified context
        assembled = self.loop.run_until_complete(
            memory_service.assemble_context(
                user_id=self.user_id,
                conversation_id=self.conv_id,
                query="Jetpack Compose standards",
                task_id=self.task_id
            )
        )

        self.assertEqual(assembled.user_id, self.user_id)
        self.assertEqual(len(assembled.recent_messages), 1)
        self.assertEqual(len(assembled.user_approved_memories), 1)
        self.assertIsNotNone(assembled.temporary_task_context)
        self.assertIn("USER-APPROVED MEMORY", assembled.formatted_system_prompt)
        self.assertIn("ACTIVE TEMPORARY TASK CONTEXT", assembled.formatted_system_prompt)
        self.assertIn("VERIFIED KNOWLEDGE-BASE CONTEXT", assembled.formatted_system_prompt)


if __name__ == "__main__":
    unittest.main()
