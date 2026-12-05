package com.example.nexarvis.core

import kotlinx.coroutines.withTimeout

fun interface NexarvisToolHandler {
    suspend fun execute(arguments: Map<String, String>): NexarvisToolResult
}

data class NexarvisRegisteredTool(
    val spec: NexarvisToolSpec,
    val handler: NexarvisToolHandler
)

data class NexarvisValidationResult(
    val valid: Boolean,
    val sanitizedArgs: Map<String, String> = emptyMap(),
    val error: String? = null
)

/**
 * Central security-enforcing Tool Registry for NEXARVIS Core.
 * - Rejects unregistered tools (prevents arbitrary OS/shell execution).
 * - Strictly validates and sanitizes every tool argument against the declared input schema.
 * - Enforces permission requirements and per-tool execution timeouts.
 */
class NexarvisToolRegistry {

    private val tools = LinkedHashMap<String, NexarvisRegisteredTool>()

    fun register(spec: NexarvisToolSpec, handler: NexarvisToolHandler) {
        require(spec.toolId.isNotBlank()) { "toolId must not be blank" }
        tools[spec.toolId] = NexarvisRegisteredTool(spec, handler)
    }

    fun getSpec(toolId: String): NexarvisToolSpec? = tools[toolId]?.spec

    fun listSpecs(): List<NexarvisToolSpec> = tools.values.map { it.spec }

    fun listByCapability(domain: NexarvisCapabilityDomain): List<NexarvisToolSpec> =
        tools.values.map { it.spec }.filter { it.capability == domain }

    fun validateArguments(toolId: String, rawArguments: Map<String, String>): NexarvisValidationResult {
        val registered = tools[toolId]
            ?: return NexarvisValidationResult(false, error = "Unknown or unauthorized tool: $toolId")

        val sanitized = mutableMapOf<String, String>()
        val schemaMap = registered.spec.inputSchema.associateBy { it.name }

        // Reject shell injection metacharacters on any argument
        val forbiddenShellPattern = Regex("(\\$\\(|`|;\\s*(rm|sh|bash|su|chmod|curl|wget)\\b)")

        for (param in registered.spec.inputSchema) {
            val rawVal = rawArguments[param.name]?.trim()
            if (rawVal.isNullOrEmpty()) {
                if (param.required) {
                    return NexarvisValidationResult(false, error = "Missing required argument '${param.name}' for $toolId")
                }
                continue
            }
            if (rawVal.length > param.maxLength) {
                return NexarvisValidationResult(
                    false,
                    error = "Argument '${param.name}' exceeds max length ${param.maxLength}"
                )
            }
            if (forbiddenShellPattern.containsMatchIn(rawVal)) {
                return NexarvisValidationResult(
                    false,
                    error = "Blocked unsafe command sequence in argument '${param.name}'"
                )
            }
            when (param.type) {
                NexarvisParamType.NUMBER -> {
                    if (rawVal.toDoubleOrNull() == null) {
                        return NexarvisValidationResult(false, error = "Argument '${param.name}' must be a valid number")
                    }
                }
                NexarvisParamType.BOOLEAN -> {
                    val lower = rawVal.lowercase()
                    if (lower != "true" && lower != "false") {
                        return NexarvisValidationResult(false, error = "Argument '${param.name}' must be true or false")
                    }
                }
                NexarvisParamType.ENUM -> {
                    if (param.allowedValues.isNotEmpty() && rawVal.lowercase() !in param.allowedValues.map { it.lowercase() }) {
                        return NexarvisValidationResult(
                            false,
                            error = "Argument '${param.name}' must be one of ${param.allowedValues.joinToString()}"
                        )
                    }
                }
                NexarvisParamType.STRING -> Unit
            }
            sanitized[param.name] = rawVal
        }

        // Preserve no undeclared extra arguments
        for (extraKey in rawArguments.keys) {
            if (extraKey !in schemaMap) {
                // Explicitly drop unknown keys rather than passing unvalidated payloads
            }
        }

        return NexarvisValidationResult(valid = true, sanitizedArgs = sanitized)
    }

    suspend fun invoke(
        toolId: String,
        arguments: Map<String, String>,
        isApproved: Boolean
    ): NexarvisToolResult {
        val registered = tools[toolId]
            ?: return NexarvisToolResult(
                success = false,
                toolId = toolId,
                summary = "Blocked unauthorized tool call '$toolId'.",
                error = "Tool not registered"
            )

        if (registered.spec.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL && !isApproved) {
            return NexarvisToolResult(
                success = false,
                toolId = toolId,
                summary = "Approval required before executing ${registered.spec.displayName}.",
                error = "APPROVAL_REQUIRED"
            )
        }

        val validation = validateArguments(toolId, arguments)
        if (!validation.valid) {
            return NexarvisToolResult(
                success = false,
                toolId = toolId,
                summary = validation.error ?: "Invalid tool arguments",
                error = validation.error ?: "VALIDATION_FAILED"
            )
        }

        return try {
            withTimeout(registered.spec.timeoutMs) {
                registered.handler.execute(validation.sanitizedArgs)
            }
        } catch (e: Exception) {
            NexarvisToolResult(
                success = false,
                toolId = toolId,
                summary = "Tool ${registered.spec.displayName} failed: ${e.message ?: "Execution error"}",
                error = e.message ?: "EXECUTION_ERROR"
            )
        }
    }
}
