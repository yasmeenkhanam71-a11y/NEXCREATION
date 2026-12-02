"""
Orchestration Router
API endpoints for AI task planning, tool registry inspection, and dynamic workflow execution.
"""

from typing import List, Dict, Any, Optional
from ..schemas.orchestrator import (
    OrchestrationRequest,
    OrchestrationResponse,
    ExecutionPlan,
    ToolDefinition
)
from ..services.orchestrator import ai_orchestrator
from ..services.tool_registry import default_tool_registry

try:
    from fastapi import APIRouter, HTTPException, Query

    router = APIRouter(prefix="/api/v1/orchestrator", tags=["AI Orchestration & Task Planning"])

    @router.post(
        "/run",
        response_model=OrchestrationResponse,
        summary="Orchestrate and execute a multi-step task"
    )
    async def run_orchestration(request: OrchestrationRequest):
        """
        Executes complete cognitive orchestration:
        1. Analyzes the user request and verifies if clarification is essential.
        2. Breaks down complex tasks into sequential steps with appropriate tool selections.
        3. Executes tools with dynamic output chaining and automated failure retries.
        4. Combines results and synthesizes a direct final response.
        5. Does not expose private chain-of-thought or hidden reasoning to the user.
        """
        return await ai_orchestrator.orchestrate(request)

    @router.post(
        "/plan",
        response_model=ExecutionPlan,
        summary="Generate a task plan without executing"
    )
    async def create_plan_only(request: OrchestrationRequest):
        """
        Decomposes the user request into an ExecutionPlan and identifies tool selections
        without running the actual tools.
        """
        return await ai_orchestrator.planner.create_plan(
            user_prompt=request.user_prompt,
            context=request.context,
            allowed_tools=request.allowed_tools,
            max_steps=request.max_steps
        )

    @router.get(
        "/tools",
        response_model=List[ToolDefinition],
        summary="List all registered tools in the ToolRegistry"
    )
    async def list_tools():
        """
        Returns schemas and descriptions for all registered tools in the active ToolRegistry.
        """
        return default_tool_registry.list_tools()

    @router.get(
        "/plans/{plan_id}",
        response_model=ExecutionPlan,
        summary="Retrieve an execution plan by ID"
    )
    async def get_plan(plan_id: str):
        """
        Retrieves step statuses and execution results for a cached execution plan.
        """
        plan = ai_orchestrator.get_plan(plan_id)
        if not plan:
            raise HTTPException(status_code=404, detail=f"Execution plan '{plan_id}' not found.")
        return plan

except ImportError:
    router = None
