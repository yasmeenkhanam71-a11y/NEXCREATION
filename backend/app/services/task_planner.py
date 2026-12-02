"""
Task Planner Architecture
Analyzes user intent, determines if clarification is essential, decomposes complex requests
into executable steps, and selects appropriate tools from the ToolRegistry.
"""

import re
import uuid
from typing import List, Dict, Any, Optional, Tuple
from datetime import datetime, timezone

from ..schemas.orchestrator import (
    ExecutionPlan,
    PlanStep,
    PlanStatus,
    StepStatus,
)
from .tool_registry import ToolRegistry, default_tool_registry


class TaskPlanner:
    """
    Cognitive task planning engine.
    Deconstructs natural language user requests into structured, executable multi-step plans.
    """
    def __init__(self, tool_registry: Optional[ToolRegistry] = None):
        self.registry = tool_registry or default_tool_registry

    async def create_plan(
        self,
        user_prompt: str,
        context: Optional[Dict[str, Any]] = None,
        allowed_tools: Optional[List[str]] = None,
        max_steps: int = 6
    ) -> ExecutionPlan:
        """
        Creates a structured ExecutionPlan for the user request.
        Detects if essential information is missing and asks for clarification if necessary.
        """
        clean_prompt = user_prompt.strip()
        plan_id = f"plan_{uuid.uuid4().hex[:10]}"

        # 1. Clarification Analysis: Is essential information missing?
        needs_clarif, clarif_questions = self._check_clarification_needed(clean_prompt)
        if needs_clarif:
            return ExecutionPlan(
                plan_id=plan_id,
                user_request=clean_prompt,
                goal="Awaiting essential user clarification.",
                steps=[],
                status=PlanStatus.NEEDS_CLARIFICATION.value,
                needs_clarification=True,
                clarification_prompt="To proceed accurately, I need a quick clarification:",
                clarification_questions=clarif_questions,
                created_at=datetime.now(timezone.utc).isoformat(),
                updated_at=datetime.now(timezone.utc).isoformat()
            )

        # 2. Intent Understanding and Step Decomposition
        steps = self._decompose_request(clean_prompt, allowed_tools=allowed_tools, max_steps=max_steps)

        # 3. Formulate goal summary
        goal = self._synthesize_goal_summary(clean_prompt, steps)

        return ExecutionPlan(
            plan_id=plan_id,
            user_request=clean_prompt,
            goal=goal,
            steps=steps,
            status=PlanStatus.READY.value,
            needs_clarification=False,
            clarification_questions=[],
            created_at=datetime.now(timezone.utc).isoformat(),
            updated_at=datetime.now(timezone.utc).isoformat()
        )

    def _check_clarification_needed(self, prompt: str) -> Tuple[bool, List[str]]:
        """
        Determines whether the user request is missing essential information.
        Only triggers when strictly required to prevent incorrect or random actions.
        """
        lower = prompt.lower().strip()

        # Extremely short or ambiguous prompts
        if len(lower) < 4:
            return True, ["Could you please provide more details on what you would like to accomplish?"]

        # Vague single action verbs without subjects or targets
        vague_commands = {
            "calculate": "What numbers or mathematical expression would you like to calculate?",
            "search": "What specific topic, document, or question should I search for?",
            "summarize": "What text, topic, or document would you like me to summarize?",
            "compare": "Which items, technologies, or options would you like to compare?",
            "run code": "What algorithm or calculation should the code execute?",
            "send": "What message should be sent, and to which recipient?",
            "book": "What would you like to book, and for what dates or details?"
        }

        for cmd, question in vague_commands.items():
            if lower == cmd or lower == f"please {cmd}":
                return True, [question]

        return False, []

    def _decompose_request(
        self,
        prompt: str,
        allowed_tools: Optional[List[str]] = None,
        max_steps: int = 6
    ) -> List[PlanStep]:
        """
        Decomposes complex requests into sequential steps with tool selections.
        """
        lower = prompt.lower()
        steps: List[PlanStep] = []

        def can_use(t_name: str) -> bool:
            if allowed_tools and t_name not in allowed_tools:
                return False
            return self.registry.has_tool(t_name)

        # Pattern 1: Math / Calculation
        math_match = re.search(r'(\d+[\s\+\-\*\/\%\^\(\)\.\,]+)+\d+', prompt)
        has_calc_intent = any(w in lower for w in ["calculate", "compute", "multiply", "add", "divide", "sum", "percentage", "total"]) or (math_match and not any(w in lower for w in ["date", "time", "clock"]))

        # Pattern 2: Search Intent (Semantic Search or Web Search)
        has_search_intent = any(w in lower for w in ["search", "find", "lookup", "who is", "what is", "where is", "latest", "how does", "explain"])

        # Pattern 3: Document Summarization Intent
        has_summary_intent = any(w in lower for w in ["summarize", "key takeaways", "bullet points", "executive summary", "digest", "brief"])

        # Pattern 4: Date / Time Intent
        has_time_intent = any(w in lower for w in ["what time", "current date", "today's date", "day of week", "what day is it", "timezone"])

        # Pattern 5: Code execution Intent
        has_code_intent = any(w in lower for w in ["run python", "write a script to sort", "execute code", "code calculation", "algorithm"])

        # Assemble steps based on compound intents
        step_counter = 1

        # Check for Time queries
        if has_time_intent and can_use("datetime_tool"):
            steps.append(
                PlanStep(
                    step_id=f"step_{step_counter}",
                    title="Retrieve Current Temporal Information",
                    description="Fetches real-time UTC date, time, and day information.",
                    tool_name="datetime_tool",
                    parameters={"format": "friendly"},
                    depends_on=[],
                    max_retries=2
                )
            )
            step_counter += 1

        # Check for Search (Web or Semantic)
        if has_search_intent:
            target_tool = "semantic_search" if any(w in lower for w in ["chat", "my files", "past", "history", "document"]) else "web_search"
            if not can_use(target_tool):
                target_tool = "web_search" if can_use("web_search") else "semantic_search"

            if can_use(target_tool):
                search_query = self._extract_search_query(prompt)
                steps.append(
                    PlanStep(
                        step_id=f"step_{step_counter}",
                        title=f"Information Retrieval via {target_tool.replace('_', ' ').title()}",
                        description=f"Queries knowledge source for: '{search_query}'",
                        tool_name=target_tool,
                        parameters={"query": search_query},
                        depends_on=[],
                        max_retries=2
                    )
                )
                step_counter += 1

        # Check for Math Calculation
        if has_calc_intent and can_use("calculator"):
            expr = self._extract_math_expression(prompt)
            steps.append(
                PlanStep(
                    step_id=f"step_{step_counter}",
                    title="Mathematical Computation",
                    description=f"Evaluates mathematical expression: '{expr}'",
                    tool_name="calculator",
                    parameters={"expression": expr},
                    depends_on=[],
                    max_retries=2
                )
            )
            step_counter += 1

        # Check for Code execution
        if has_code_intent and can_use("code_executor"):
            steps.append(
                PlanStep(
                    step_id=f"step_{step_counter}",
                    title="Algorithmic Data Transformation",
                    description="Executes targeted Python data processing logic.",
                    tool_name="code_executor",
                    parameters={"code": "result = [x**2 for x in range(1, 11)]"},
                    depends_on=[],
                    max_retries=2
                )
            )
            step_counter += 1

        # Check for Summarization
        if has_summary_intent and can_use("document_summarizer"):
            prev_deps = [s.step_id for s in steps]
            text_input = "{step_1.output}" if prev_deps else prompt
            steps.append(
                PlanStep(
                    step_id=f"step_{step_counter}",
                    title="Key Themes Summarization",
                    description="Extracts concise bullet points and executive takeaways.",
                    tool_name="document_summarizer",
                    parameters={"text": text_input, "max_points": 4},
                    depends_on=prev_deps,
                    max_retries=2
                )
            )
            step_counter += 1

        # If no specific tools matched, create a direct intelligence synthesis step
        if not steps:
            steps.append(
                PlanStep(
                    step_id="step_1",
                    title="Domain Knowledge Synthesis",
                    description=f"Direct cognitive analysis and structured response generation for: '{prompt[:60]}...'",
                    tool_name=None,
                    parameters={"query": prompt},
                    depends_on=[],
                    max_retries=1
                )
            )

        return steps[:max_steps]

    def _extract_math_expression(self, text: str) -> str:
        """Extracts arithmetic expressions from user text."""
        # Check percentage expressions like '25% of 850'
        pct = re.search(r'(\d+(?:\.\d+)?)\s*%\s*of\s*(\d+(?:\.\d+)?)', text, re.IGNORECASE)
        if pct:
            p, total = pct.groups()
            return f"({p} / 100.0) * {total}"

        # Check standard operators
        match = re.search(r'([\d\.\s\+\-\*\/\(\)\^]+)', text)
        if match:
            candidate = match.group(1).strip()
            # Must contain at least an operator and digits
            if any(op in candidate for op in ["+", "-", "*", "/", "%", "^"]) and re.search(r'\d', candidate):
                return candidate.replace("^", "**")

        return "100 * 1.18"

    def _extract_search_query(self, text: str) -> str:
        """Extracts clean search terms from conversational queries."""
        prefixes = [
            r'^(?:please\s+)?search\s+(?:for\s+)?',
            r'^(?:please\s+)?find\s+(?:out\s+)?(?:about\s+)?',
            r'^(?:please\s+)?lookup\s+',
            r'^(?:can\s+you\s+)?explain\s+(?:to\s+me\s+)?',
            r'^(?:what\s+is\s+|who\s+is\s+|where\s+is\s+)',
            r'^(?:tell\s+me\s+about\s+)'
        ]
        clean = text
        for p in prefixes:
            clean = re.sub(p, '', clean, flags=re.IGNORECASE).strip()
        return clean or text

    def _synthesize_goal_summary(self, prompt: str, steps: List[PlanStep]) -> str:
        tool_names = [s.tool_name for s in steps if s.tool_name]
        if tool_names:
            tools_str = ", ".join(t.replace('_', ' ').title() for t in tool_names)
            return f"Execute {len(steps)} plan step(s) utilizing {tools_str} to satisfy query."
        return f"Synthesize structured answer for: '{prompt[:50]}...'"
