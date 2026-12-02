"""
Tests for Chat Service.
Verifies multi-turn conversation sessions, history tracking, and validation.
"""

import unittest
import asyncio
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.services.chat_service import ChatService
from app.schemas.chat import ChatRequest
from app.core.exceptions import ValidationException, ConversationNotFoundException


class TestChatService(unittest.TestCase):
    def setUp(self):
        self.chat_service = ChatService()
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)

    def tearDown(self):
        self.loop.close()

    def test_multi_turn_conversation_flow(self):
        # Turn 1
        req1 = ChatRequest(
            message="What is the speed of light in vacuum?",
            system_instruction="You are a precise physics professor."
        )
        resp1 = self.loop.run_until_complete(self.chat_service.process_chat(req1))

        conv_id = resp1.conversation_id
        self.assertIsNotNone(conv_id)
        self.assertEqual(resp1.message.role, "model")
        self.assertTrue(len(resp1.message.content) > 10)

        # Turn 2 in the same conversation
        req2 = ChatRequest(
            conversation_id=conv_id,
            message="How long does light take to travel from the Sun to Earth?"
        )
        resp2 = self.loop.run_until_complete(self.chat_service.process_chat(req2))

        self.assertEqual(resp2.conversation_id, conv_id)

        # Verify conversation history has all 4 messages (2 user + 2 model)
        conv = self.loop.run_until_complete(self.chat_service.get_conversation(conv_id))
        self.assertEqual(len(conv.messages), 4)
        self.assertEqual(conv.messages[0].role, "user")
        self.assertEqual(conv.messages[1].role, "model")
        self.assertEqual(conv.messages[2].role, "user")
        self.assertEqual(conv.messages[3].role, "model")

    def test_empty_message_validation_error(self):
        req = ChatRequest(message="   ")
        with self.assertRaises(ValidationException):
            self.loop.run_until_complete(self.chat_service.process_chat(req))

    def test_delete_conversation(self):
        req = ChatRequest(message="Temporary note to delete.")
        resp = self.loop.run_until_complete(self.chat_service.process_chat(req))
        conv_id = resp.conversation_id

        # Delete conversation
        success = self.loop.run_until_complete(self.chat_service.delete_conversation(conv_id))
        self.assertTrue(success)

        # Verify 404 when querying deleted conversation
        with self.assertRaises(ConversationNotFoundException):
            self.loop.run_until_complete(self.chat_service.get_conversation(conv_id))


if __name__ == "__main__":
    unittest.main()
