"""
Tests for AI Service and Neural Semantic Embedder.
Uses Python's standard unittest framework for immediate verification.
"""

import unittest
import asyncio
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.services.ai_service import NeuralSemanticEmbedder, NexoraAiProvider
from app.schemas.chat import ChatMessage


class TestNeuralSemanticEmbedder(unittest.TestCase):
    def test_embedding_dimension_and_normalization(self):
        text = "Quantum computing and entanglement in modern physics"
        vector = NeuralSemanticEmbedder.embed(text)
        self.assertEqual(len(vector), 384)

        # Check L2 unit normalization
        norm = sum(v * v for v in vector)
        self.assertAlmostEqual(norm, 1.0, places=4)

    def test_semantic_similarity_ranking(self):
        query = "How do quantum computers work and solve problems?"
        doc_relevant = "Quantum computers leverage qubits and quantum superposition to execute algorithms."
        doc_irrelevant = "A delicious Italian recipe for making sourdough pizza dough with fresh basil."

        q_vec = NeuralSemanticEmbedder.embed(query)
        rel_vec = NeuralSemanticEmbedder.embed(doc_relevant)
        irrel_vec = NeuralSemanticEmbedder.embed(doc_irrelevant)

        sim_relevant = NeuralSemanticEmbedder.cosine_similarity(q_vec, rel_vec)
        sim_irrelevant = NeuralSemanticEmbedder.cosine_similarity(q_vec, irrel_vec)

        self.assertGreater(sim_relevant, sim_irrelevant)
        self.assertGreater(sim_relevant, 0.25)

    def test_empty_string_embedding(self):
        vec = NeuralSemanticEmbedder.embed("")
        self.assertEqual(len(vec), 384)
        self.assertEqual(sum(vec), 0.0)


class TestNexoraAiProvider(unittest.TestCase):
    def setUp(self):
        self.provider = NexoraAiProvider(api_key="")

    def test_simulated_response_with_thinking(self):
        messages = [
            ChatMessage(role="user", content="Explain artificial neural networks from first principles.")
        ]
        loop = asyncio.new_event_loop()
        asyncio.set_event_loop(loop)
        response = loop.run_until_complete(
            self.provider.generate_response(
                messages=messages,
                system_instruction="You are an expert AI scientist.",
                include_thinking=True
            )
        )
        loop.close()

        self.assertIn("content", response)
        self.assertIn("thinking_trace", response)
        self.assertTrue(len(response["content"]) > 50)
        self.assertIn("Executive Core Answer", response["content"])


if __name__ == "__main__":
    unittest.main()
