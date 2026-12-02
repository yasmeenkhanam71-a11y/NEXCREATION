"""
Privacy Guard & Sensitive Data Filter
Prevents storage of sensitive credentials, payment details, personal identifiable information (PII),
and cryptographic keys in memory layers.
"""

import re
from typing import Tuple, List, Optional
from ..schemas.memory import PrivacyScanResult


class PrivacyGuard:
    """
    Automated sensitive data scanner and PII protection engine.
    Ensures memory persistence adheres to strict privacy standards.
    """

    # 1. API Keys & Secrets
    API_KEY_PATTERNS = [
        (re.compile(r'(?i)(?:api[_-]?key|secret|token|bearer|auth|access[_-]?token)[\s:=]+["\']?([a-zA-Z0-9_\-\.]{16,})["\']?'), "API_KEY_OR_TOKEN"),
        (re.compile(r'sk-[a-zA-Z0-9]{24,}'), "OPENAI_API_KEY"),
        (re.compile(r'ghp_[a-zA-Z0-9]{36}'), "GITHUB_PERSONAL_TOKEN"),
        (re.compile(r'AIza[0-9A-Za-z-_]{35}'), "GOOGLE_API_KEY"),
        (re.compile(r'eyJ[a-zA-Z0-9_-]{10,}\.eyJ[a-zA-Z0-9_-]{10,}\.[a-zA-Z0-9_-]{10,}'), "JWT_TOKEN"),
    ]

    # 2. Credit Card Numbers (13 to 19 digits)
    CREDIT_CARD_PATTERN = re.compile(r'\b(?:\d{4}[-\s]?){3}\d{1,4}\b|\b\d{13,19}\b')

    # 3. CVV Security Codes
    CVV_PATTERN = re.compile(r'(?i)\b(?:cvv|cvc|security\s+code)[\s:=]+(\d{3,4})\b')

    # 4. Social Security Numbers (US SSN)
    SSN_PATTERN = re.compile(r'\b\d{3}[-\s]\d{2}[-\s]\d{4}\b')

    # 5. Passwords in plaintext
    PASSWORD_PATTERN = re.compile(r'(?i)\b(?:password|passwd|pwd)[\s:=]+["\']?([^\s,;]{6,})["\']?')

    # 6. Bank Account Numbers & IBAN
    BANK_ACCOUNT_PATTERN = re.compile(r'(?i)\b(?:account\s*number|bank\s*account|routing\s*number)[\s:=]+(\d{6,17})\b')
    IBAN_PATTERN = re.compile(r'\b[A-Z]{2}\d{2}[A-Z0-9]{11,30}\b')

    def scan(self, text: str) -> PrivacyScanResult:
        """
        Scans input text for sensitive patterns.
        Returns a PrivacyScanResult containing safety flag, detected categories, and redacted text.
        """
        if not text:
            return PrivacyScanResult(is_safe=True, flagged_categories=[], redacted_text="")

        flagged = []
        redacted = text

        # Check Passwords
        if self.PASSWORD_PATTERN.search(text):
            flagged.append("PASSWORD")
            redacted = self.PASSWORD_PATTERN.sub("[REDACTED_PASSWORD]", redacted)

        # Check API Keys and Tokens
        for pattern, label in self.API_KEY_PATTERNS:
            if pattern.search(text):
                flagged.append(label)
                redacted = pattern.sub(f"[REDACTED_{label}]", redacted)

        # Check Credit Cards
        if self.CREDIT_CARD_PATTERN.search(text):
            # Verify basic digit length
            matches = self.CREDIT_CARD_PATTERN.findall(text)
            for m in matches:
                clean_digits = re.sub(r'\D', '', m)
                if 13 <= len(clean_digits) <= 19:
                    flagged.append("CREDIT_CARD")
                    redacted = redacted.replace(m, "[REDACTED_PAYMENT_CARD]")

        # Check CVV
        if self.CVV_PATTERN.search(text):
            flagged.append("CARD_CVV")
            redacted = self.CVV_PATTERN.sub("[REDACTED_CVV]", redacted)

        # Check SSN
        if self.SSN_PATTERN.search(text):
            flagged.append("GOVERNMENT_ID")
            redacted = self.SSN_PATTERN.sub("[REDACTED_SSN]", redacted)

        # Check Bank Account & IBAN
        if self.BANK_ACCOUNT_PATTERN.search(text):
            flagged.append("BANK_ACCOUNT")
            redacted = self.BANK_ACCOUNT_PATTERN.sub("[REDACTED_BANK_ACCOUNT]", redacted)

        if self.IBAN_PATTERN.search(text):
            flagged.append("IBAN")
            redacted = self.IBAN_PATTERN.sub("[REDACTED_IBAN]", redacted)

        is_safe = len(flagged) == 0
        reason = None
        if not is_safe:
            unique_flags = list(set(flagged))
            reason = f"Contains restricted sensitive elements: {', '.join(unique_flags)}"

        return PrivacyScanResult(
            is_safe=is_safe,
            flagged_categories=list(set(flagged)),
            redacted_text=redacted,
            rejection_reason=reason
        )

    def is_safe_for_storage(self, text: str) -> Tuple[bool, Optional[str]]:
        """
        Determines if a text is safe to persist in long-term memory.
        Rejects storage if passwords, credentials, or financial details are present.
        """
        res = self.scan(text)
        if not res.is_safe:
            return False, res.rejection_reason
        return True, None


privacy_guard = PrivacyGuard()
