"""
AI Orchestration and Task-Planning Schemas
Defines data models for tools, plan steps, task plans, and orchestration results.
"""

from typing import List, Dict, Any, Optional
from enum import Enum
from datetime import datetime, timezone

try:
    from pydantic import BaseModel, Field
except ImportError:
    class BaseModel:
        def __init__(self, **kwargs):
            for k, v in kwargs.items():
                setattr(self, k, v)
        def dict(self):
            return self.__dict__
    def Field(default=None, **kwargs):
        return default


class StepStatus(str, Enum):
    PENDING = "pending"
    RUNNING = "running"
    COMPLETED = "completed"
    FAILED = "failed"
    SKIPPED = "skipped"
    RETRYING = "retrying"


class PlanStatus(str, Enum):
    PLANNING = "planning"
    READY = "ready"
    EXECUTING = "executing"
    COMPLETED = "completed"
    FAILED = "failed"
    NEEDS_CLARIFICATION = "needs_clarification"


class ToolParameter(BaseModel):
    name: str
    type: str
    description: str
    required: bool = True
    default: Optional[Any] = None


class ToolDefinition(BaseModel):
    name: str
    description: str
    category: str
    parameters: List[ToolParameter]
    return_type: str = "any"


class PlanStep(BaseModel):
    step_id: str
    title: str
    description: str
    tool_name: Optional[str] = None
    parameters: Dict[str, Any] = {}
    depends_on: List[str] = []
    status: str = StepStatus.PENDING.value
    result: Optional[Any] = None
    error: Optional[str] = None
    retry_count: int = 0
    max_retries: int = 2
    execution_time_ms: float = 0.0


class ExecutionPlan(BaseModel):
    plan_id: str
    user_request: str
    goal: str
    steps: List[PlanStep]
    status: str = PlanStatus.PLANNING.value
    needs_clarification: bool = False
    clarification_prompt: Optional[str] = None
    clarification_questions: List[str] = []
    created_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())
    updated_at: str = Field(default_factory=lambda: datetime.now(timezone.utc).isoformat())


class OrchestrationRequest(BaseModel):
    user_prompt: str
    context: Optional[Dict[str, Any]] = None
    conversation_id: Optional[str] = None
    allowed_tools: Optional[List[str]] = None
    max_steps: int = 6
    model: Optional[str] = None
    temperature: Optional[float] = None


class ToolExecutionSummary(BaseModel):
    step_id: str
    tool_name: str
    title: str
    status: str
    execution_time_ms: float
    output_preview: Optional[str] = None


class OrchestrationResponse(BaseModel):
    request_id: str
    status: str  # "completed", "needs_clarification", "failed"
    clarification_needed: bool = False
    clarification_questions: List[str] = []
    plan_summary: Optional[str] = None  # Concise user-facing explanation of actions taken
    final_response: str  # Direct final answer (no hidden chain-of-thought reasoning exposed)
    steps_executed: int = 0
    execution_time_ms: float = 0.0
    tool_executions: List[ToolExecutionSummary] = []
    plan: Optional[ExecutionPlan] = None
