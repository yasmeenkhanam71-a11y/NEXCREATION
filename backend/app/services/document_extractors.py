"""
Document Extractors
Extracts text and structured metadata from PDF, DOCX, TXT, CSV, Markdown, and JSON documents.
Uses standard Python libraries with zero external C-dependencies.
"""

import csv
import io
import json
import logging
import os
import re
import xml.etree.ElementTree as ET
import zipfile
import zlib
from typing import Dict, Any, List, Optional, Tuple

logger = logging.getLogger("nexora.extractors")


class ExtractedDocument:
    """Represents the raw extraction result from a file."""
    def __init__(
        self,
        text: str,
        file_type: str,
        metadata: Dict[str, Any],
        sections: Optional[List[Dict[str, Any]]] = None
    ):
        self.text = text.strip()
        self.file_type = file_type
        self.metadata = metadata
        self.sections = sections or []


class BaseExtractor:
    """Base class for document extractors."""
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        raise NotImplementedError


class TextExtractor(BaseExtractor):
    """Extracts text from plain text (.txt) and log files."""
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        text = ""
        # Try multiple encodings
        for enc in ("utf-8", "utf-8-sig", "latin-1", "cp1252", "ascii"):
            try:
                text = file_bytes.decode(enc)
                break
            except (UnicodeDecodeError, LookupError):
                continue

        if not text:
            raise ValueError(f"Could not decode text file '{filename}' with supported encodings.")

        lines = text.splitlines()
        word_count = len(text.split())

        return ExtractedDocument(
            text=text,
            file_type="txt",
            metadata={
                "filename": filename,
                "lines_count": len(lines),
                "word_count": word_count,
                "character_count": len(text)
            }
        )


class MarkdownExtractor(BaseExtractor):
    """Extracts text from Markdown (.md) documents while parsing section headers."""
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        text = file_bytes.decode("utf-8", errors="replace")
        sections = []

        current_header = "Introduction"
        current_lines: List[str] = []

        for line in text.splitlines():
            header_match = re.match(r'^(#{1,6})\s+(.*)$', line)
            if header_match:
                if current_lines:
                    sections.append({
                        "title": current_header,
                        "content": "\n".join(current_lines).strip()
                    })
                    current_lines = []
                current_header = header_match.group(2).strip()
            else:
                current_lines.append(line)

        if current_lines:
            sections.append({
                "title": current_header,
                "content": "\n".join(current_lines).strip()
            })

        return ExtractedDocument(
            text=text,
            file_type="md",
            metadata={
                "filename": filename,
                "sections_count": len(sections),
                "word_count": len(text.split())
            },
            sections=sections
        )


class CSVExtractor(BaseExtractor):
    """
    Extracts tabular data from CSV files.
    Converts rows into human-readable semantic key-value strings suitable for dense vector embedding.
    """
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        # Decode bytes
        text_content = ""
        for enc in ("utf-8", "utf-8-sig", "latin-1"):
            try:
                text_content = file_bytes.decode(enc)
                break
            except UnicodeDecodeError:
                continue

        if not text_content.strip():
            raise ValueError(f"CSV file '{filename}' is empty.")

        # Detect delimiter
        sample = text_content[:2048]
        try:
            dialect = csv.Sniffer().sniff(sample, delimiters=",\t;|")
            delimiter = dialect.delimiter
        except Exception:
            delimiter = ","

        reader = csv.reader(io.StringIO(text_content), delimiter=delimiter)
        rows = list(reader)

        if not rows:
            raise ValueError(f"CSV file '{filename}' has no data rows.")

        headers = [h.strip() for h in rows[0]]
        data_rows = rows[1:]

        semantic_lines = []
        sections = []

        for row_idx, row in enumerate(data_rows, start=1):
            if not any(cell.strip() for cell in row):
                continue
            row_items = []
            for col_idx, cell in enumerate(row):
                header_name = headers[col_idx] if col_idx < len(headers) else f"Column_{col_idx+1}"
                row_items.append(f"{header_name}: {cell.strip()}")
            row_text = f"Row {row_idx} -> " + " | ".join(row_items)
            semantic_lines.append(row_text)
            sections.append({
                "title": f"Row {row_idx}",
                "content": row_text,
                "row_number": row_idx
            })

        full_text = f"CSV Document: {filename}\nHeaders: {', '.join(headers)}\n\n" + "\n".join(semantic_lines)

        return ExtractedDocument(
            text=full_text,
            file_type="csv",
            metadata={
                "filename": filename,
                "total_rows": len(data_rows),
                "headers": headers,
                "delimiter": delimiter
            },
            sections=sections
        )


class DocxExtractor(BaseExtractor):
    """
    Extracts paragraphs, headings, and tables from DOCX files using standard zipfile and XML parsing.
    Requires no external dependencies.
    """
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        try:
            docx_zip = zipfile.ZipFile(io.BytesIO(file_bytes))
        except zipfile.BadZipFile:
            raise ValueError(f"File '{filename}' is not a valid or intact DOCX archive.")

        # Word document XML is located at word/document.xml
        try:
            xml_content = docx_zip.read("word/document.xml")
        except KeyError:
            raise ValueError(f"File '{filename}' does not contain word/document.xml.")

        root = ET.fromstring(xml_content)
        # XML Namespace mapping for WordprocessingML
        ns = {
            "w": "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
        }

        paragraphs = []
        sections = []
        current_heading = "Main"
        current_section_texts = []

        # Iterate through paragraphs and tables in order
        for elem in root.iter():
            tag = elem.tag.split("}")[-1] if "}" in elem.tag else elem.tag
            
            if tag == "p":
                # Paragraph
                text_elems = elem.findall(".//w:t", ns)
                p_text = "".join([t.text for t in text_elems if t.text]).strip()
                if p_text:
                    # Check if paragraph has heading style
                    p_style = elem.find(".//w:pStyle", ns)
                    style_val = p_style.get(f"{{{ns['w']}}}val") if p_style is not None else ""
                    if "heading" in (style_val or "").lower():
                        if current_section_texts:
                            sections.append({
                                "title": current_heading,
                                "content": "\n".join(current_section_texts)
                            })
                            current_section_texts = []
                        current_heading = p_text

                    paragraphs.append(p_text)
                    current_section_texts.append(p_text)

            elif tag == "tbl":
                # Table
                table_lines = []
                for row_elem in elem.findall(".//w:tr", ns):
                    cells = []
                    for cell_elem in row_elem.findall(".//w:tc", ns):
                        c_text = "".join([t.text for t in cell_elem.findall(".//w:t", ns) if t.text]).strip()
                        cells.append(c_text)
                    if any(cells):
                        table_lines.append(" | ".join(cells))
                if table_lines:
                    t_str = "[Table]\n" + "\n".join(table_lines)
                    paragraphs.append(t_str)
                    current_section_texts.append(t_str)

        if current_section_texts:
            sections.append({
                "title": current_heading,
                "content": "\n".join(current_section_texts)
            })

        full_text = "\n\n".join(paragraphs).strip()
        if not full_text:
            raise ValueError(f"No readable text found in DOCX file '{filename}'.")

        return ExtractedDocument(
            text=full_text,
            file_type="docx",
            metadata={
                "filename": filename,
                "paragraphs_count": len(paragraphs),
                "word_count": len(full_text.split())
            },
            sections=sections
        )


class PDFExtractor(BaseExtractor):
    """
    Pure-Python PDF parser.
    Extracts text streams, decompresses /FlateDecode streams using zlib,
    and extracts text operators (Tj, TJ, ') across PDF content streams.
    """
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        if not file_bytes.startswith(b"%PDF-"):
            raise ValueError(f"File '{filename}' does not start with standard PDF header (%PDF-).")

        extracted_text_blocks = []
        page_count = len(re.findall(rb'/Type\s*/Page\b', file_bytes))

        # Find all stream ... endstream blocks
        stream_pattern = re.compile(rb'stream[\r\n]+(.*?)[\r\n]+endstream', re.DOTALL)
        streams = stream_pattern.findall(file_bytes)

        for s_bytes in streams:
            decompressed = None
            # Check if flate decoded
            try:
                decompressed = zlib.decompress(s_bytes)
            except Exception:
                try:
                    # Try raw deflate
                    decompressed = zlib.decompress(s_bytes, -15)
                except Exception:
                    decompressed = s_bytes

            if decompressed:
                text = self._extract_text_from_pdf_stream(decompressed)
                if text.strip():
                    extracted_text_blocks.append(text.strip())

        # If stream extraction yielded little or nothing, extract readable ASCII strings
        if not extracted_text_blocks:
            clean_str = self._extract_raw_pdf_strings(file_bytes)
            if clean_str.strip():
                extracted_text_blocks.append(clean_str.strip())

        full_text = "\n\n".join(extracted_text_blocks).strip()
        if not full_text:
            raise ValueError(f"PDF file '{filename}' contains no extractable text or is password-protected/scanned.")

        return ExtractedDocument(
            text=full_text,
            file_type="pdf",
            metadata={
                "filename": filename,
                "estimated_pages": max(1, page_count),
                "word_count": len(full_text.split())
            }
        )

    def _extract_text_from_pdf_stream(self, stream: bytes) -> str:
        """Parses BT ... ET text blocks and text operators from a PDF content stream."""
        lines = []
        # Find all BT ... ET blocks
        bt_blocks = re.findall(rb'BT(.*?)ET', stream, re.DOTALL)
        for block in bt_blocks:
            # 1. Look for Tj operators: (text) Tj
            tj_matches = re.findall(rb'\((.*?)\)\s*Tj', block, re.DOTALL)
            for m in tj_matches:
                t = self._clean_pdf_string(m)
                if t:
                    lines.append(t)

            # 2. Look for TJ operators: [ (text1) 20 (text2) ] TJ
            array_matches = re.findall(rb'\[(.*?)\]\s*TJ', block, re.DOTALL)
            for arr in array_matches:
                arr_texts = re.findall(rb'\((.*?)\)', arr, re.DOTALL)
                combined = "".join([self._clean_pdf_string(x) for x in arr_texts])
                if combined:
                    lines.append(combined)

            # 3. Look for ' operator: (text) '
            quote_matches = re.findall(rb'\((.*?)\)\s*\'', block, re.DOTALL)
            for m in quote_matches:
                t = self._clean_pdf_string(m)
                if t:
                    lines.append(t)

        return " ".join(lines)

    def _clean_pdf_string(self, raw: bytes) -> str:
        """Decodes escaped characters in PDF string."""
        s = raw.decode("latin-1", errors="replace")
        s = s.replace(r'\(', '(').replace(r'\)', ')').replace(r'\\', '\\')
        s = s.replace(r'\n', '\n').replace(r'\r', '\r').replace(r'\t', '\t')
        return s

    def _extract_raw_pdf_strings(self, data: bytes) -> str:
        """Fallback: extracts readable text literals from PDF structure."""
        strings = re.findall(rb'\(([a-zA-Z0-9\s.,!?:;\-_/\'\"]{4,})\)', data)
        valid = []
        for s in strings:
            decoded = s.decode("latin-1", errors="ignore").strip()
            if len(decoded) > 3 and not decoded.startswith("/"):
                valid.append(decoded)
        return " ".join(valid)


class JSONExtractor(BaseExtractor):
    """Extracts text and path hierarchies from JSON files."""
    def extract(self, file_bytes: bytes, filename: str) -> ExtractedDocument:
        try:
            data = json.loads(file_bytes.decode("utf-8"))
        except Exception as e:
            raise ValueError(f"File '{filename}' contains invalid JSON: {e}")

        lines = []
        self._flatten_json(data, "", lines)
        full_text = "\n".join(lines)

        return ExtractedDocument(
            text=full_text,
            file_type="json",
            metadata={
                "filename": filename,
                "elements_count": len(lines),
                "word_count": len(full_text.split())
            }
        )

    def _flatten_json(self, obj: Any, prefix: str, lines: List[str]):
        if isinstance(obj, dict):
            for k, v in obj.items():
                new_prefix = f"{prefix}.{k}" if prefix else k
                self._flatten_json(v, new_prefix, lines)
        elif isinstance(obj, list):
            for i, item in enumerate(obj):
                new_prefix = f"{prefix}[{i}]"
                self._flatten_json(item, new_prefix, lines)
        else:
            lines.append(f"{prefix}: {str(obj)}")


class DocumentExtractorFactory:
    """Factory that selects the appropriate extractor based on extension and mime type."""
    @staticmethod
    def get_extractor(filename: str, mime_type: Optional[str] = None) -> BaseExtractor:
        ext = os.path.splitext(filename)[1].lower().lstrip(".")

        if ext == "pdf" or mime_type == "application/pdf":
            return PDFExtractor()
        elif ext in ("docx", "doc") or mime_type in (
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/msword"
        ):
            return DocxExtractor()
        elif ext == "csv" or mime_type in ("text/csv", "application/csv"):
            return CSVExtractor()
        elif ext in ("md", "markdown"):
            return MarkdownExtractor()
        elif ext == "json" or mime_type == "application/json":
            return JSONExtractor()
        elif ext in ("txt", "log", "py", "kt", "js", "html", "xml", "yaml", "yml", "ini", "env"):
            return TextExtractor()
        else:
            # Default to text extractor
            return TextExtractor()
