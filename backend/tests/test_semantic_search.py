"""
Tests for Semantic Search Service.
Verifies natural language querying across stored chat history and analyzed files.
"""

import unittest
import asyncio
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.services.chat_service import ChatService
from app.services.file_service import FileService
from app.services.semantic_search_service import SemanticSearchService
from app.schemas.chat import ChatRequest
from app.schemas.file import AnalyzedFileCreate
from app.schemas.search import SemanticSearchRequest


class TestSemanticSearch(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.search_service = SemanticSearchService()

    def tearDown(self):
        self.loop.close()

    def test_semantic_query_across_chat_and_files(self):
        # 1. Index a chat conversation about machine learning optimization
        self.loop.run_until_complete(
            self.search_service.index_chat_message(
                conversation_id="conv_ai_101",
                message_id="msg_001",
                role="user",
                content="How do gradient descent and learning rate decay improve neural network convergence?",
                conversation_title="Machine Learning Optimization"
            )
        )

        # 2. Index another chat conversation about baking
        self.loop.run_until_complete(
            self.search_service.index_chat_message(
                conversation_id="conv_cook_202",
                message_id="msg_002",
                role="user",
                content="What is the best oven temperature and yeast hydration for baking sourdough bread?",
                conversation_title="Artisanal Bread Baking"
            )
        )

        # 3. Index an analyzed document about database indexing
        self.loop.run_until_complete(
            self.search_service.index_file_chunk(
                file_id="doc_db_303",
                filename="postgres_architecture.md",
                file_type="markdown",
                chunk_index=0,
                chunk_text="B-Tree indexes in relational databases optimize logarithmic lookup times for ranged queries and primary keys.",
                tags=["database", "performance", "sql"]
            )
        )

        # 4. Perform natural language semantic query for machine learning:
        ml_query = SemanticSearchRequest(
            query="neural network optimizer and learning rate adjustments",
            min_score=0.20
        )
        ml_response = self.loop.run_until_complete(self.search_service.search(ml_query))

        self.assertGreater(ml_response.total_results, 0)
        top_result = ml_response.results[0]
        self.assertEqual(top_result.source_type, "chat_message")
        self.assertIn("gradient descent", top_result.full_content)
        self.assertGreater(top_result.similarity_score, 0.40)

        # 5. Perform natural language query for database storage:
        db_query = SemanticSearchRequest(
            query="relational database indexing and B-Tree lookups",
            min_score=0.20
        )
        db_response = self.loop.run_until_complete(self.search_service.search(db_query))

        self.assertGreater(db_response.total_results, 0)
        top_db_result = db_response.results[0]
        self.assertEqual(top_db_result.source_type, "analyzed_file")
        self.assertIn("postgres_architecture.md", top_db_result.title)

        # 6. Test source filtering (only files)
        files_only_query = SemanticSearchRequest(
            query="neural network or database",
            filter_source="files",
            min_score=0.10
        )
        files_response = self.loop.run_until_complete(self.search_service.search(files_only_query))
        for item in files_response.results:
            self.assertEqual(item.source_type, "analyzed_file")


if __name__ == "__main__":
    unittest.main()
