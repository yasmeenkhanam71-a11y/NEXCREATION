"""
AI Orchestrator Architecture
Coordinates intent understanding, step-by-step task execution, tool invocation,
dependency parameter resolution, failure recovery/retries, and final answer synthesis.

IMPORTANT: Does NOT expose private chain-of-thought or hidden reasoning to the user.
Returns only concise user-facing explanations when appropriate.
"""

import asyncio
import json
import re
import time
import uuid
from typing import Dict, Any, List, Optional
from datetime import datetime, timezone

from ..schemas.orchestrator import (
    OrchestrationRequest,
    OrchestrationResponse,
    ExecutionPlan,
    PlanStep,
    StepStatus,
    PlanStatus,
    ToolExecutionSummary,
)
from .tool_registry import ToolRegistry, default_tool_registry
from .task_planner import TaskPlanner
from .ai_service import AIServiceFactory, BaseAIProvider
from ..schemas.chat import ChatMessage


class AIOrchestrator:
    """
    Modular AI Orchestration Engine.
    Executes multi-step plans with dynamic tool routing, automatic retries,
    and user-facing synthesis.
    """
    def __init__(
        self,
        tool_registry: Optional[ToolRegistry] = None,
        planner: Optional[TaskPlanner] = None,
        ai_provider: Optional[BaseAIProvider] = None
    ):
        self.registry = tool_registry or default_tool_registry
        self.planner = planner or TaskPlanner(self.registry)
        self.ai_provider = ai_provider or AIServiceFactory.get_provider()
        self._plans_cache: Dict[str, ExecutionPlan] = {}

    async def orchestrate(self, request: OrchestrationRequest) -> OrchestrationResponse:
        """
        Main orchestration loop:
        1. Understand request & check if clarification is essential.
        2. Generate multi-step task plan and select tools.
        3. Execute steps with dependency chaining and retries.
        4. Combine tool results.
        5. Synthesize final user-facing response (without hidden chain-of-thought).
        """
        start_time = time.perf_counter()
        request_id = f"orch_{uuid.uuid4().hex[:10]}"

        # 1. Create plan / Clarification Check
        plan = await self.planner.create_plan(
            user_prompt=request.user_prompt,
            context=request.context,
            allowed_tools=request.allowed_tools,
            max_steps=request.max_steps
        )
        self._plans_cache[plan.plan_id] = plan

        # If essential information is missing, halt and ask for clarification
        if plan.needs_clarification:
            elapsed_ms = (time.perf_counter() - start_time) * 1000.0
            questions_formatted = "\n".join(f"• {q}" for q in plan.clarification_questions)
            return OrchestrationResponse(
                request_id=request_id,
                status="needs_clarification",
                clarification_needed=True,
                clarification_questions=plan.clarification_questions,
                plan_summary="Clarification required before executing task.",
                final_response=(
                    f"To assist you accurately, I need a quick clarification:\n\n"
                    f"{questions_formatted}\n\n"
                    f"Please provide these details so I can proceed."
                ),
                steps_executed=0,
                execution_time_ms=round(elapsed_ms, 2),
                tool_executions=[],
                plan=plan
            )

        # 2. Execute Steps
        plan.status = PlanStatus.EXECUTING.value
        tool_summaries: List[ToolExecutionSummary] = []
        step_outputs: Dict[str, Any] = {}
        executed_count = 0

        for step in plan.steps:
            step_start = time.perf_counter()
            step.status = StepStatus.RUNNING.value

            # Resolve parameters from prior step outputs (e.g. '{step_1.output}')
            resolved_params = self._resolve_parameters(step.parameters, step_outputs)

            success = False
            last_error = None

            # Retry loop with exponential backoff
            for attempt in range(step.max_retries + 1):
                try:
                    step.retry_count = attempt
                    if attempt > 0:
                        step.status = StepStatus.RETRYING.value
                        await asyncio.sleep(0.05 * (2 ** attempt))

                    if step.tool_name:
                        tool = self.registry.get(step.tool_name)
                        if not tool:
                            raise ValueError(f"Tool '{step.tool_name}' not found in registry.")

                        validated = tool.validate_inputs(resolved_params)
                        result = await tool.execute(**validated)
                    else:
                        # Direct cognitive reasoning step
                        result = await self._execute_reasoning_step(
                            query=resolved_params.get("query", request.user_prompt),
                            model=request.model
                        )

                    step.result = result
                    step.status = StepStatus.COMPLETED.value
                    step.error = None
                    step_outputs[step.step_id] = result
                    success = True
                    break

                except Exception as e:
                    last_error = str(e)
                    step.error = last_error

            step_time = (time.perf_counter() - step_start) * 1000.0
            step.execution_time_ms = round(step_time, 2)

            if not success:
                step.status = StepStatus.FAILED.value
                # Attempt graceful fallback if possible
                step_outputs[step.step_id] = {"error": last_error, "status": "failed"}

            executed_count += 1

            # Build user-facing tool summary
            preview = None
            if step.result:
                if isinstance(step.result, dict):
                    preview = json.dumps(step.result)[:140]
                else:
                    preview = str(step.result)[:140]

            tool_summaries.append(
                ToolExecutionSummary(
                    step_id=step.step_id,
                    tool_name=step.tool_name or "intelligence_synthesis",
                    title=step.title,
                    status=step.status,
                    execution_time_ms=step.execution_time_ms,
                    output_preview=preview
                )
            )

        plan.status = PlanStatus.COMPLETED.value
        plan.updated_at = datetime.now(timezone.utc).isoformat()

        # 3. Combine Tool Results & Synthesize Final User-Facing Response
        final_answer = await self._synthesize_final_response(
            user_prompt=request.user_prompt,
            plan=plan,
            step_outputs=step_outputs,
            model=request.model,
            temperature=request.temperature
        )

        # 4. Generate Concise User-Facing Plan Summary (No private reasoning exposed)
        plan_summary = self._create_user_facing_summary(plan)

        total_elapsed = (time.perf_counter() - start_time) * 1000.0

        return OrchestrationResponse(
            request_id=request_id,
            status="completed",
            clarification_needed=False,
            clarification_questions=[],
            plan_summary=plan_summary,
            final_response=final_answer,
            steps_executed=executed_count,
            execution_time_ms=round(total_elapsed, 2),
            tool_executions=tool_summaries,
            plan=plan
        )

    def get_plan(self, plan_id: str) -> Optional[ExecutionPlan]:
        """Retrieves a previously generated or executed plan."""
        return self._plans_cache.get(plan_id)

    def _resolve_parameters(
        self,
        parameters: Dict[str, Any],
        step_outputs: Dict[str, Any]
    ) -> Dict[str, Any]:
        """
        Replaces dynamic placeholder tokens like '{step_1.output}' or '{step_1.result}'
        with the actual output of prior steps.
        """
        resolved = {}
        for key, val in parameters.items():
            if isinstance(val, str) and "{" in val and "}" in val:
                resolved[key] = self._interpolate_string(val, step_outputs)
            else:
                resolved[key] = val
        return resolved

    def _interpolate_string(self, text: str, outputs: Dict[str, Any]) -> Any:
        """Interpolates step output values into a parameter string."""
        for step_id, out in outputs.items():
            token_output = f"{{{step_id}.output}}"
            token_result = f"{{{step_id}.result}}"

            if text == token_output or text == token_result:
                if isinstance(out, dict) and "result" in out:
                    return out["result"]
                return out

            if token_output in text or token_result in text:
                out_str = json.dumps(out) if isinstance(out, (dict, list)) else str(out)
                text = text.replace(token_output, out_str).replace(token_result, out_str)
        return text

    async def _execute_reasoning_step(self, query: str, model: Optional[str]) -> Dict[str, Any]:
        """Executes a direct AI synthesis step."""
        messages = [ChatMessage(role="user", content=query)]
        resp = await self.ai_provider.generate_response(
            messages=messages,
            model=model,
            include_thinking=False
        )
        return {"analysis": resp.get("content", "")}

    async def _synthesize_final_response(
        self,
        user_prompt: str,
        plan: ExecutionPlan,
        step_outputs: Dict[str, Any],
        model: Optional[str],
        temperature: Optional[float]
    ) -> str:
        """
        Combines all tool outputs and produces a final direct answer.
        Enforces privacy: Never includes raw hidden reasoning or chain-of-thought tokens.
        """
        # Format tool outputs cleanly for synthesis
        results_context = []
        for step in plan.steps:
            res = step_outputs.get(step.step_id)
            if res is not None:
                if isinstance(res, dict):
                    if "formatted" in res:
                        results_context.append(f"• {step.title}: {res['formatted']}")
                    elif "results" in res and isinstance(res["results"], list):
                        snippets = [r.get("snippet", "") for r in res["results"][:2]]
                        results_context.append(f"• {step.title}: {' '.join(snippets)}")
                    elif "summary_bullet_points" in res:
                        bullets = " ".join(res["summary_bullet_points"])
                        results_context.append(f"• {step.title}: {bullets}")
                    elif "output" in res:
                        results_context.append(f"• {step.title}: {res['output']}")
                    elif "current_time" in res:
                        results_context.append(f"• {step.title}: {res['current_time']}")
                    else:
                        results_context.append(f"• {step.title}: {json.dumps(res)}")
                else:
                    results_context.append(f"• {step.title}: {str(res)}")

        context_block = "\n".join(results_context)

        # Synthesize clear, articulate user-facing answer
        synthesis_prompt = (
            f"User Question: {user_prompt}\n\n"
            f"Verified Tool & Data Findings:\n{context_block}\n\n"
            f"Instructions:\n"
            f"Provide a clear, direct, and helpful answer for the user based on the tool findings. "
            f"Do not expose any private chain-of-thought, internal deliberations, or hidden scratchpads."
        )

        messages = [
            ChatMessage(
                role="user",
                content=synthesis_prompt
            )
        ]

        system_instruction = (
            "You are a helpful AI assistant. Provide concise, clear, and direct answers to the user. "
            "Never expose private chain-of-thought or hidden reasoning tokens."
        )

        response = await self.ai_provider.generate_response(
            messages=messages,
            system_instruction=system_instruction,
            model=model,
            temperature=temperature,
            include_thinking=False
        )

        raw_content = response.get("content", "")
        # Sanitize to strictly ensure no <think> or hidden reasoning leak
        clean_content = self._sanitize_response(raw_content)
        return clean_content

    def _sanitize_response(self, text: str) -> str:
        """Strips any potential hidden reasoning or think blocks from the user response."""
        # Strip <think>...</think>
        cleaned = re.sub(r'<think>.*?</think>', '', text, flags=re.DOTALL)
        # Strip [Thinking]...[/Thinking]
        cleaned = re.sub(r'\[thinking\].*?\[/thinking\]', '', cleaned, flags=re.IGNORECASE | re.DOTALL)
        return cleaned.strip()

    def _create_user_facing_summary(self, plan: ExecutionPlan) -> str:
        """
        Creates a concise, user-friendly explanation of actions taken.
        Avoids technical noise or private thoughts.
        """
        actions = []
        for step in plan.steps:
            if step.status == StepStatus.COMPLETED.value:
                actions.append(step.title)
        if actions:
            return "Actions completed: " + "; ".join(actions) + "."
        return "Task processed successfully."


# Global singleton instance
ai_orchestrator = AIOrchestrator()
