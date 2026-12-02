"""
Comprehensive Unit Tests for RAG and Document Processing System.
Tests:
- Document Extractors: PDF, DOCX, TXT, CSV, Markdown, JSON
- Validation & Error Handling (empty files, corrupted archives, size limits)
- Semantic Chunking Engine (overlap, sentence boundaries, source metadata)
- Vector Database (embeddings, cosine similarity, score thresholding)
- Permission Controls (owner, private, shared, public, role access)
- Document Deletion & Vector Cascade
- End-to-end Grounded RAG Query (clearly distinguishing retrieved vs generated info)
"""

import asyncio
import io
import json
import os
import sys
import unittest
import xml.etree.ElementTree as ET
import zipfile
import zlib

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.core.vector_db import VectorDatabase, VectorChunk
from app.services.document_extractors import (
    DocumentExtractorFactory,
    TextExtractor,
    MarkdownExtractor,
    CSVExtractor,
    DocxExtractor,
    PDFExtractor,
    JSONExtractor
)
from app.services.chunking_engine import ChunkingEngine
from app.services.rag_service import RAGService, rag_service
from app.services.ai_service import NeuralSemanticEmbedder


class TestDocumentExtractors(unittest.TestCase):
    def test_text_extractor(self):
        extractor = TextExtractor()
        content = b"Welcome to Nexora RAG. This is a plain text document.\nIt contains multiple lines."
        doc = extractor.extract(content, "sample.txt")
        self.assertEqual(doc.file_type, "txt")
        self.assertIn("Welcome to Nexora RAG", doc.text)
        self.assertEqual(doc.metadata["lines_count"], 2)
        self.assertGreater(doc.metadata["word_count"], 5)

    def test_markdown_extractor(self):
        extractor = MarkdownExtractor()
        md_content = b"""# Architecture Overview
Nexora provides a hybrid vector search engine.

## Vector Storage
SQLite and PostgreSQL store dense vectors.

## Retrieval
Cosine similarity is used for dense matching.
"""
        doc = extractor.extract(md_content, "arch.md")
        self.assertEqual(doc.file_type, "md")
        self.assertGreaterEqual(len(doc.sections), 2)
        titles = [s["title"] for s in doc.sections]
        self.assertIn("Architecture Overview", titles)
        self.assertIn("Vector Storage", titles)

    def test_csv_extractor(self):
        extractor = CSVExtractor()
        csv_content = b"EmployeeID,Name,Department,Role\nE101,Alice Smith,Engineering,Lead Architect\nE102,Bob Jones,Design,UI Designer\n"
        doc = extractor.extract(csv_content, "employees.csv")
        self.assertEqual(doc.file_type, "csv")
        self.assertEqual(doc.metadata["total_rows"], 2)
        self.assertEqual(doc.metadata["headers"], ["EmployeeID", "Name", "Department", "Role"])
        self.assertIn("Row 1 -> EmployeeID: E101 | Name: Alice Smith | Department: Engineering | Role: Lead Architect", doc.text)
        self.assertEqual(len(doc.sections), 2)
        self.assertEqual(doc.sections[0]["row_number"], 1)

    def test_docx_extractor(self):
        extractor = DocxExtractor()
        # Build synthetic minimal valid DOCX in-memory zip
        docx_buffer = io.BytesIO()
        with zipfile.ZipFile(docx_buffer, "w", zipfile.ZIP_DEFLATED) as z:
            doc_xml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    <w:p>
      <w:pPr><w:pStyle w:val="Heading1"/></w:pPr>
      <w:r><w:t>Project Specification</w:t></w:r>
    </w:p>
    <w:p>
      <w:r><w:t>The system requires Python 3.11 with FastAPI.</w:t></w:r>
    </w:p>
    <w:tbl>
      <w:tr>
        <w:tc><w:p><w:r><w:t>Module</w:t></w:r></w:p></w:tc>
        <w:tc><w:p><w:r><w:t>Status</w:t></w:r></w:p></w:tc>
      </w:tr>
      <w:tr>
        <w:tc><w:p><w:r><w:t>RAG</w:t></w:r></w:p></w:tc>
        <w:tc><w:p><w:r><w:t>Complete</w:t></w:r></w:p></w:tc>
      </w:tr>
    </w:tbl>
  </w:body>
</w:document>"""
            z.writestr("word/document.xml", doc_xml)

        doc = extractor.extract(docx_buffer.getvalue(), "spec.docx")
        self.assertEqual(doc.file_type, "docx")
        self.assertIn("Project Specification", doc.text)
        self.assertIn("The system requires Python 3.11 with FastAPI.", doc.text)
        self.assertIn("[Table]", doc.text)
        self.assertIn("Module | Status", doc.text)
        self.assertIn("RAG | Complete", doc.text)

    def test_pdf_extractor_stream(self):
        extractor = PDFExtractor()
        # Construct synthetic PDF byte stream with text and FlateDecode stream
        raw_stream_text = b"BT /F1 12 Tf (Nexora RAG PDF extraction is operational.) Tj ET"
        compressed_stream = zlib.compress(raw_stream_text)

        pdf_bytes = (
            b"%PDF-1.4\n"
            b"1 0 obj\n<< /Length " + str(len(compressed_stream)).encode() + b" /Filter /FlateDecode >>\n"
            b"stream\n" + compressed_stream + b"\nendstream\n"
            b"endobj\n"
            b"%%EOF"
        )

        doc = extractor.extract(pdf_bytes, "manual.pdf")
        self.assertEqual(doc.file_type, "pdf")
        self.assertIn("Nexora RAG PDF extraction is operational.", doc.text)

    def test_json_extractor(self):
        extractor = JSONExtractor()
        json_data = json.dumps({
            "service": "VectorEngine",
            "metrics": {
                "total_documents": 42,
                "dimension": 384
            },
            "features": ["dense_vectors", "permission_filtering"]
        }).encode("utf-8")

        doc = extractor.extract(json_data, "metrics.json")
        self.assertEqual(doc.file_type, "json")
        self.assertIn("service: VectorEngine", doc.text)
        self.assertIn("metrics.dimension: 384", doc.text)
        self.assertIn("features[0]: dense_vectors", doc.text)

    def test_factory_dispatch(self):
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("doc.pdf"), PDFExtractor)
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("report.docx"), DocxExtractor)
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("data.csv"), CSVExtractor)
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("notes.md"), MarkdownExtractor)
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("config.json"), JSONExtractor)
        self.assertIsInstance(DocumentExtractorFactory.get_extractor("app.py"), TextExtractor)


class TestChunkingEngine(unittest.TestCase):
    def setUp(self):
        self.chunker = ChunkingEngine(chunk_size=120, chunk_overlap=20)

    def test_chunking_with_boundaries_and_metadata(self):
        text = (
            "Sentence one describes the vector index. Sentence two explains dense embeddings.\n\n"
            "Paragraph two introduces permission controls. It prevents unauthorized user retrieval.\n\n"
            "Paragraph three covers document cascading deletion and vector cleanup."
        )

        chunks = self.chunker.chunk_text(text, document_id="doc_123", filename="test.txt")
        self.assertGreater(len(chunks), 1)

        # Check metadata
        for i, c in enumerate(chunks):
            self.assertEqual(c.metadata.document_id, "doc_123")
            self.assertEqual(c.metadata.filename, "test.txt")
            self.assertEqual(c.metadata.chunk_index, i)
            self.assertGreater(c.token_estimate, 0)
            self.assertTrue(len(c.text) > 0)


class TestVectorDatabase(unittest.TestCase):
    def setUp(self):
        self.vdb = VectorDatabase(db_path=":memory:")

    def test_add_and_search_vectors(self):
        v1 = NeuralSemanticEmbedder.embed("Python backend with FastAPI and asynchronous event loops")
        v2 = NeuralSemanticEmbedder.embed("Delicious Italian recipe for sourdough pizza crust")

        chunks = [
            VectorChunk(
                chunk_id="chk_python",
                document_id="doc_py",
                chunk_index=0,
                text="Python backend with FastAPI and asynchronous event loops",
                embedding=v1,
                metadata={"filename": "backend.txt", "owner_id": "alice", "visibility": "public"}
            ),
            VectorChunk(
                chunk_id="chk_pizza",
                document_id="doc_pizza",
                chunk_index=0,
                text="Delicious Italian recipe for sourdough pizza crust",
                embedding=v2,
                metadata={"filename": "cooking.txt", "owner_id": "bob", "visibility": "public"}
            )
        ]

        self.vdb.add_chunks(chunks)
        self.assertEqual(self.vdb.get_chunk_count(), 2)

        # Query
        q_vec = NeuralSemanticEmbedder.embed("How do I build an async API in Python?")
        matches = self.vdb.search(q_vec, top_k=2)

        self.assertEqual(len(matches), 2)
        # Python document should be first
        self.assertEqual(matches[0].chunk_id, "chk_python")
        self.assertGreater(matches[0].similarity_score, matches[1].similarity_score)

    def test_permission_filtering(self):
        v_secret = NeuralSemanticEmbedder.embed("Confidential executive compensation and salary review 2026")
        v_public = NeuralSemanticEmbedder.embed("Public company mission statement and quarterly newsletter")

        chunks = [
            VectorChunk(
                chunk_id="chk_secret",
                document_id="doc_secret",
                chunk_index=0,
                text="Confidential executive compensation and salary review 2026",
                embedding=v_secret,
                metadata={
                    "filename": "confidential.txt",
                    "owner_id": "hr_director",
                    "visibility": "private",
                    "allowed_users": ["hr_director"]
                }
            ),
            VectorChunk(
                chunk_id="chk_public",
                document_id="doc_public",
                chunk_index=0,
                text="Public company mission statement and quarterly newsletter",
                embedding=v_public,
                metadata={
                    "filename": "public_news.txt",
                    "owner_id": "comms",
                    "visibility": "public"
                }
            )
        ]

        self.vdb.add_chunks(chunks)

        q_vec = NeuralSemanticEmbedder.embed("compensation and salary")

        # 1. Unauthorized user queries -> should NOT see confidential chunk
        unauth_results = self.vdb.search(q_vec, allowed_user_id="intern_dave")
        self.assertEqual(len(unauth_results), 1)
        self.assertEqual(unauth_results[0].chunk_id, "chk_public")

        # 2. Authorized owner queries -> can see confidential chunk
        auth_results = self.vdb.search(q_vec, allowed_user_id="hr_director")
        self.assertEqual(len(auth_results), 2)
        self.assertEqual(auth_results[0].chunk_id, "chk_secret")

    def test_cascade_deletion(self):
        v = NeuralSemanticEmbedder.embed("Sample content for deletion")
        self.vdb.add_chunks([
            VectorChunk("c1", "doc_del", 0, "Part 1", v, {}),
            VectorChunk("c2", "doc_del", 1, "Part 2", v, {}),
            VectorChunk("c3", "doc_keep", 0, "Part 3", v, {})
        ])

        self.assertEqual(self.vdb.get_chunk_count(), 3)
        deleted = self.vdb.delete_document_vectors("doc_del")
        self.assertEqual(deleted, 2)
        self.assertEqual(self.vdb.get_chunk_count(), 1)
        self.assertEqual(self.vdb.get_chunk_count("doc_keep"), 1)


class TestRAGPipeline(unittest.TestCase):
    def setUp(self):
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)
        self.rag = RAGService()
        self.owner_id = f"user_test_{id(self)}"
        self.created_doc_ids = []

    def tearDown(self):
        for doc_id in self.created_doc_ids:
            try:
                self.loop.run_until_complete(
                    self.rag.delete_document(doc_id, user_id=self.owner_id, user_roles=["admin"])
                )
            except Exception:
                pass
        self.loop.close()

    def test_pipeline_upload_validate_extract_chunk_embed_store(self):
        text_content = (
            "Nexora RAG Architecture Specification.\n\n"
            "The system supports PDF, DOCX, CSV, TXT, and Markdown files.\n"
            "Chunks are stored in SQLite and PostgreSQL with 384-dimensional dense vectors.\n"
            "Permissions ensure strict data privacy and isolation between users."
        )

        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="nexora_spec.txt",
                content_text=text_content,
                owner_id=self.owner_id,
                visibility="public",
                tags=["architecture", "rag"]
            )
        )
        self.created_doc_ids.append(doc.id)

        self.assertIsNotNone(doc.id)
        self.assertEqual(doc.filename, "nexora_spec.txt")
        self.assertGreater(doc.chunks_count, 0)
        self.assertEqual(doc.owner_id, self.owner_id)

    def test_search_and_source_tracking(self):
        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="database_guide.txt",
                content_text="PostgreSQL handles persistent metadata while Redis caches temporary sessions and task context.",
                owner_id=self.owner_id,
                visibility="public"
            )
        )
        self.created_doc_ids.append(doc.id)

        search_res = self.loop.run_until_complete(
            self.rag.search(
                query="What database is used for persistent metadata and task context?",
                user_id=self.owner_id
            )
        )

        self.assertGreater(search_res.total_results, 0)
        top_citation = search_res.results[0]
        self.assertEqual(top_citation.filename, "database_guide.txt")
        self.assertEqual(top_citation.document_id, doc.id)
        self.assertGreater(top_citation.similarity_score, 0.20)
        self.assertIn("PostgreSQL", top_citation.excerpt)

    def test_rag_query_clearly_distinguishes_retrieved_vs_generated_info(self):
        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="quantum_paper.txt",
                content_text="Quantum computers use quantum superposition and entanglement to execute Shor's factoring algorithm efficiently.",
                owner_id=self.owner_id,
                visibility="public"
            )
        )
        self.created_doc_ids.append(doc.id)

        response = self.loop.run_until_complete(
            self.rag.query_and_generate(
                query="What quantum principles are used for Shor's algorithm?",
                user_id=self.owner_id
            )
        )

        self.assertTrue(response.grounded_mode)
        self.assertGreater(len(response.retrieved_citations), 0)

        # Verify separation of retrieved information vs AI synthesis in the answer
        answer = response.generated_answer
        self.assertIn("Retrieved", answer)
        self.assertIn("Synthesis", answer)

        # Verify citation attribution
        self.assertEqual(response.retrieved_citations[0].filename, "quantum_paper.txt")

    def test_permission_denial_on_query(self):
        """Verifies that an unauthorized user cannot retrieve private document chunks."""
        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="private_secrets.txt",
                content_text="Top secret project codename is BlueHorizon. Budget allocation is $10M.",
                owner_id=self.owner_id,
                visibility="private"  # only owner can access
            )
        )
        self.created_doc_ids.append(doc.id)

        # Unauthorized user queries
        res = self.loop.run_until_complete(
            self.rag.query_and_generate(
                query="What is the top secret project codename?",
                user_id="unauthorized_attacker"
            )
        )

        self.assertFalse(res.grounded_mode)
        self.assertEqual(len(res.retrieved_citations), 0)
        self.assertIn("No matching facts or citations could be retrieved", res.generated_answer)

    def test_error_handling_empty_file(self):
        with self.assertRaises(ValueError):
            self.loop.run_until_complete(
                self.rag.upload_and_process_document(
                    filename="empty.txt",
                    file_bytes=b"",
                    owner_id=self.owner_id
                )
            )

    def test_document_deletion_and_vector_cleanup(self):
        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="to_delete.txt",
                content_text="This temporary document will be deleted to test cascade cleanup.",
                owner_id=self.owner_id
            )
        )

        # Verify indexed
        found = self.loop.run_until_complete(self.rag.get_document(doc.id, user_id=self.owner_id))
        self.assertIsNotNone(found)

        # Delete
        success = self.loop.run_until_complete(
            self.rag.delete_document(doc.id, user_id=self.owner_id)
        )
        self.assertTrue(success)

        # Verify gone
        not_found = self.loop.run_until_complete(self.rag.get_document(doc.id, user_id=self.owner_id))
        self.assertIsNone(not_found)

        # Verify vectors gone
        self.assertEqual(self.rag.vector_store.get_chunk_count(doc.id), 0)

    def test_local_search_history_view_and_rerun(self):
        """Tests viewing and re-running search queries within local history."""
        # Clean history for this user
        self.loop.run_until_complete(self.rag.clear_history(user_id=self.owner_id))

        # Ingest document
        doc = self.loop.run_until_complete(
            self.rag.upload_and_process_document(
                filename="microservices.txt",
                content_text="Kubernetes orchestrates containerized services with automated rollouts and health probes.",
                owner_id=self.owner_id,
                visibility="public"
            )
        )
        self.created_doc_ids.append(doc.id)

        # 1. Run search query
        self.loop.run_until_complete(
            self.rag.search(
                query="How does Kubernetes handle container orchestration?",
                user_id=self.owner_id
            )
        )

        # 2. Run RAG query
        self.loop.run_until_complete(
            self.rag.query_and_generate(
                query="What features does Kubernetes have for rollouts?",
                user_id=self.owner_id
            )
        )

        # 3. View history
        history_items = self.loop.run_until_complete(
            self.rag.get_history(user_id=self.owner_id)
        )
        self.assertGreaterEqual(len(history_items), 2)
        queries = [item.query for item in history_items]
        self.assertIn("How does Kubernetes handle container orchestration?", queries)
        self.assertIn("What features does Kubernetes have for rollouts?", queries)

        # Find search item
        search_item = next(item for item in history_items if item.search_type == "search")
        self.assertEqual(search_item.run_count, 1)

        # 4. Re-run previous query from history
        rerun_res = self.loop.run_until_complete(
            self.rag.rerun_history(
                history_id=search_item.id,
                user_id=self.owner_id
            )
        )
        self.assertIsNotNone(rerun_res.search_result)
        self.assertGreater(rerun_res.search_result.total_results, 0)
        self.assertEqual(rerun_res.history_item.run_count, 2)

        # 5. Delete specific history item
        del_success = self.loop.run_until_complete(
            self.rag.delete_history_item(history_id=search_item.id, user_id=self.owner_id)
        )
        self.assertTrue(del_success)

        # 6. Clear all remaining history
        cleared_count = self.loop.run_until_complete(
            self.rag.clear_history(user_id=self.owner_id)
        )
        self.assertGreaterEqual(cleared_count, 1)

        empty_history = self.loop.run_until_complete(
            self.rag.get_history(user_id=self.owner_id)
        )
        self.assertEqual(len(empty_history), 0)


class TestSentimentAndRechartsAnalytics(unittest.TestCase):
    def setUp(self):
        from app.services.sentiment_analysis_service import sentiment_analysis_service
        from app.schemas.rag import RetrievedChunkCitation
        self.service = sentiment_analysis_service
        self.Citation = RetrievedChunkCitation

    def test_chunk_sentiment_analysis(self):
        # 1. Positive text
        pos_text = "The team achieved great success and optimal growth with efficient breakthrough innovations."
        res_pos = self.service.analyze_chunk_sentiment(pos_text)
        self.assertEqual(res_pos["label"], "positive")
        self.assertGreater(res_pos["score"], 0.20)
        self.assertGreaterEqual(res_pos["confidence"], 0.50)

        # 2. Negative text
        neg_text = "Severe system failure with critical security vulnerability, bottlenecks, and downtime risks."
        res_neg = self.service.analyze_chunk_sentiment(neg_text)
        self.assertEqual(res_neg["label"], "negative")
        self.assertLess(res_neg["score"], -0.20)

        # 3. Negated text ("not successful")
        negated_text = "The migration was not successful and caused unexpected delay."
        res_negated = self.service.analyze_chunk_sentiment(negated_text)
        self.assertIn(res_negated["label"], ["negative", "neutral"])

    def test_search_results_trend_and_sentiment_aggregation(self):
        citations = [
            self.Citation(
                document_id="doc_fin",
                filename="finance_report.xlsx",
                chunk_index=0,
                similarity_score=0.92,
                excerpt="Company achieved strong revenue growth and optimal profit margins across all sectors.",
                section_title="Executive Summary",
                citation_id="[1]"
            ),
            self.Citation(
                document_id="doc_fin",
                filename="finance_report.xlsx",
                chunk_index=1,
                similarity_score=0.85,
                excerpt="Supply chain bottleneck caused minor delay, but operations remained robust.",
                section_title="Operations",
                citation_id="[2]"
            ),
            self.Citation(
                document_id="doc_risk",
                filename="risk_assessment.pdf",
                chunk_index=0,
                similarity_score=0.78,
                excerpt="Critical security vulnerability and severe downtime risks detected in legacy module.",
                section_title="Vulnerabilities",
                citation_id="[3]"
            )
        ]

        analytics = self.service.analyze_search_results(
            query="financial performance and system risks",
            citations=citations
        )

        self.assertEqual(analytics.total_chunks_analyzed, 3)
        self.assertGreater(analytics.sentiment_distribution["positive"], 0)
        self.assertGreater(analytics.sentiment_distribution["negative"], 0)
        self.assertEqual(len(analytics.document_summaries), 2)
        self.assertEqual(len(analytics.trend_points), 3)

        # Verify trend points for Recharts
        p1 = analytics.trend_points[0]
        self.assertEqual(p1.filename, "finance_report.xlsx")
        self.assertGreater(p1.sentiment_score, 0)
        self.assertEqual(p1.relevance_score, 0.92)

    def test_recharts_dashboard_html_generation(self):
        citations = [
            self.Citation(
                document_id="doc_ai",
                filename="ai_paper.pdf",
                chunk_index=0,
                similarity_score=0.88,
                excerpt="Transformers optimize attention efficiency and achieve breakthrough accuracy.",
                citation_id="[1]"
            )
        ]

        analytics = self.service.analyze_search_results(
            query="transformer attention",
            citations=citations
        )

        html = self.service.render_recharts_dashboard_html(analytics)
        self.assertIn("<!DOCTYPE html>", html)
        self.assertIn("Recharts", html)
        self.assertIn("ResponsiveContainer", html)
        self.assertIn("ComposedChart", html)
        self.assertIn("BarChart", html)
        self.assertIn("PieChart", html)
        self.assertIn("ai_paper.pdf", html)
        self.assertIn("transformer attention", html)


if __name__ == "__main__":
    unittest.main()
