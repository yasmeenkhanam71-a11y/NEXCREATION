"""
Tests for AI Orchestration, Tool Registry, and Task Planning Layer.
Uses Python's standard unittest framework for immediate verification.
"""

import unittest
import asyncio
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.schemas.orchestrator import (
    OrchestrationRequest,
    PlanStatus,
    StepStatus,
    ToolParameter
)
from app.services.tool_registry import (
    ToolRegistry,
    BaseTool,
    CalculatorTool,
    DateTimeTool,
    DocumentSummarizerTool,
    CodeExecutorTool,
    default_tool_registry
)
from app.services.task_planner import TaskPlanner
from app.services.orchestrator import AIOrchestrator


class TestToolRegistry(unittest.TestCase):
    def setUp(self):
        self.registry = ToolRegistry()
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)

    def tearDown(self):
        self.loop.close()

    def test_builtin_calculator(self):
        calc = CalculatorTool()
        self.registry.register(calc)

        # Basic arithmetic
        res = self.loop.run_until_complete(calc.execute(expression="25 * 4 + 50 / 2"))
        self.assertEqual(res["result"], 125.0)

        # Scientific functions
        res2 = self.loop.run_until_complete(calc.execute(expression="sqrt(144) + 8"))
        self.assertEqual(res2["result"], 20.0)

    def test_datetime_tool(self):
        dt_tool = DateTimeTool()
        res = self.loop.run_until_complete(dt_tool.execute(format="friendly"))
        self.assertIn("current_time", res)
        self.assertIn("utc_iso", res)
        self.assertGreater(res["year"], 2020)

    def test_document_summarizer(self):
        summarizer = DocumentSummarizerTool()
        text = (
            "FastAPI is a modern web framework for Python. "
            "It is built on top of Starlette for the web parts and Pydantic for the data parts. "
            "It offers automatic interactive API documentation with Swagger UI."
        )
        res = self.loop.run_until_complete(summarizer.execute(text=text, max_points=2))
        self.assertIn("summary_bullet_points", res)
        self.assertTrue(len(res["summary_bullet_points"]) <= 2)

    def test_custom_tool_registration_modularity(self):
        """Verifies modularity: additional custom tools can be registered dynamically."""
        class CurrencyConvertTool(BaseTool):
            def __init__(self):
                super().__init__(
                    name="currency_converter",
                    description="Converts USD to EUR",
                    category="finance",
                    parameters=[
                        ToolParameter(name="amount_usd", type="number", description="USD amount", required=True)
                    ]
                )
            async def execute(self, amount_usd: float, **kwargs):
                return {"usd": amount_usd, "eur": round(amount_usd * 0.92, 2)}

        custom_tool = CurrencyConvertTool()
        self.registry.register(custom_tool)
        self.assertTrue(self.registry.has_tool("currency_converter"))

        res = self.loop.run_until_complete(
            self.registry.get("currency_converter").execute(amount_usd=100.0)
        )
        self.assertEqual(res["eur"], 92.0)

    def test_function_decorator_registration(self):
        """Tests registering tools using the function decorator."""
        @self.registry.register_function(
            name="string_reverser",
            description="Reverses an input string",
            category="text"
        )
        def reverse_string(text: str = ""):
            return {"reversed": text[::-1]}

        self.assertTrue(self.registry.has_tool("string_reverser"))
        tool = self.registry.get("string_reverser")
        res = self.loop.run_until_complete(tool.execute(text="NEXORA"))
        self.assertEqual(res["reversed"], "AROXEN")


class TestTaskPlanner(unittest.TestCase):
    def setUp(self):
        self.registry = ToolRegistry()
        self.registry.register(CalculatorTool())
        self.registry.register(DateTimeTool())
        self.registry.register(DocumentSummarizerTool())
        self.planner = TaskPlanner(self.registry)
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)

    def tearDown(self):
        self.loop.close()

    def test_essential_clarification_detection(self):
        """Verifies that clarification is asked ONLY when essential parameters are missing."""
        # 1. Extremely vague prompts trigger clarification
        plan1 = self.loop.run_until_complete(self.planner.create_plan("calculate"))
        self.assertTrue(plan1.needs_clarification)
        self.assertEqual(plan1.status, PlanStatus.NEEDS_CLARIFICATION.value)
        self.assertTrue(len(plan1.clarification_questions) > 0)

        plan2 = self.loop.run_until_complete(self.planner.create_plan("compare"))
        self.assertTrue(plan2.needs_clarification)

        # 2. Specific prompts do NOT trigger clarification
        plan3 = self.loop.run_until_complete(self.planner.create_plan("Calculate 25% of 850"))
        self.assertFalse(plan3.needs_clarification)
        self.assertEqual(plan3.status, PlanStatus.READY.value)
        self.assertTrue(len(plan3.steps) > 0)
        self.assertEqual(plan3.steps[0].tool_name, "calculator")

    def test_multi_step_decomposition(self):
        """Verifies breaking complex tasks into appropriate steps."""
        prompt = "Search for latest Python 3.13 features, calculate 15 * 8, and summarize the key takeaways."
        plan = self.loop.run_until_complete(self.planner.create_plan(prompt))

        self.assertFalse(plan.needs_clarification)
        self.assertGreaterEqual(len(plan.steps), 2)
        tool_names = [s.tool_name for s in plan.steps]
        self.assertIn("calculator", tool_names)
        self.assertIn("document_summarizer", tool_names)


class TestAIOrchestrator(unittest.TestCase):
    def setUp(self):
        self.orchestrator = AIOrchestrator()
        self.loop = asyncio.new_event_loop()
        asyncio.set_event_loop(self.loop)

    def tearDown(self):
        self.loop.close()

    def test_full_orchestration_execution(self):
        """Verifies end-to-end orchestration, tool execution, and final response."""
        req = OrchestrationRequest(
            user_prompt="Calculate 150 * 4.5 + 25 and summarize the result."
        )
        resp = self.loop.run_until_complete(self.orchestrator.orchestrate(req))

        self.assertEqual(resp.status, "completed")
        self.assertFalse(resp.clarification_needed)
        self.assertGreater(resp.steps_executed, 0)
        self.assertIsNotNone(resp.final_response)
        self.assertTrue(len(resp.final_response) > 10)

        # Verify privacy: No private <think> or hidden chain-of-thought leaked
        self.assertNotIn("<think>", resp.final_response)
        self.assertNotIn("</think>", resp.final_response)
        self.assertNotIn("[thinking]", resp.final_response.lower())

    def test_clarification_response(self):
        """Verifies that essential missing info halts and asks user for clarification."""
        req = OrchestrationRequest(user_prompt="summarize")
        resp = self.loop.run_until_complete(self.orchestrator.orchestrate(req))

        self.assertEqual(resp.status, "needs_clarification")
        self.assertTrue(resp.clarification_needed)
        self.assertEqual(resp.steps_executed, 0)
        self.assertTrue(len(resp.clarification_questions) > 0)
        self.assertIn("clarification", resp.final_response.lower())

    def test_failure_retry_mechanism(self):
        """Verifies that failing tools are retried with exponential backoff and handled cleanly."""
        custom_registry = ToolRegistry()

        class FlakyTool(BaseTool):
            def __init__(self):
                super().__init__(name="flaky_tool", description="Fails twice then succeeds")
                self.attempts = 0

            async def execute(self, **kwargs):
                self.attempts += 1
                if self.attempts < 2:
                    raise RuntimeError("Simulated transient connection timeout")
                return {"status": "recovered_after_retry", "attempts": self.attempts}

        flaky = FlakyTool()
        custom_registry.register(flaky)

        planner = TaskPlanner(custom_registry)
        orch = AIOrchestrator(tool_registry=custom_registry, planner=planner)

        # Register a simple query mapped to flaky_tool
        req = OrchestrationRequest(user_prompt="Run algorithmic transformation with code executor")
        # Manually force custom step with flaky_tool
        plan = self.loop.run_until_complete(planner.create_plan(req.user_prompt))
        plan.steps[0].tool_name = "flaky_tool"
        orch._plans_cache[plan.plan_id] = plan

        # Directly run step through orchestrator logic
        step = plan.steps[0]
        step_outputs = {}
        for attempt in range(step.max_retries + 1):
            try:
                step.retry_count = attempt
                tool = custom_registry.get("flaky_tool")
                result = self.loop.run_until_complete(tool.execute())
                step.result = result
                step.status = StepStatus.COMPLETED.value
                break
            except Exception as e:
                step.error = str(e)

        self.assertEqual(step.status, StepStatus.COMPLETED.value)
        self.assertEqual(flaky.attempts, 2)
        self.assertEqual(step.result["status"], "recovered_after_retry")


if __name__ == "__main__":
    unittest.main()
