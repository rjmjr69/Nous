package com.aetherai.app.agent

/** A provider-neutral plan. All fields are untrusted until validated by the app. */
data class AgentTaskStep(
    val id: String,
    val toolName: String,
    val description: String,
    val arguments: Map<String, Any?>,
    val dependsOn: List<String> = emptyList()
)

data class AgentTaskPlan(
    val taskId: String,
    val goal: String,
    val steps: List<AgentTaskStep>,
    val acceptanceCriteria: List<String> = emptyList()
)

data class AgentPlanValidationResult(val valid: Boolean, val errors: List<String>)

class AgentTaskPlanValidator(
    private val registry: AgentToolRegistry,
    private val maxSteps: Int = 12,
    private val ownerSessionIdProvider: () -> String = { "" }
) {
    init { require(maxSteps in 1..32) { "Maximum task steps must be between 1 and 32." } }
    fun validate(plan: AgentTaskPlan): AgentPlanValidationResult {
        val errors = mutableListOf<String>()
        if (plan.taskId.isBlank() || plan.taskId.length > 128) errors += "Task ID must contain 1–128 characters."
        if (plan.goal.isBlank() || plan.goal.length > 4_000) errors += "Task goal must contain 1–4,000 characters."
        if (plan.steps.isEmpty() || plan.steps.size > maxSteps) errors += "A task must contain between 1 and $maxSteps steps."
        if (plan.acceptanceCriteria.size > 10 || plan.acceptanceCriteria.any { it.isBlank() || it.length > 500 }) {
            errors += "A task may contain at most 10 acceptance criteria of 500 characters each."
        }
        val ids = plan.steps.map { it.id }
        if (ids.any { !it.matches(Regex("[A-Za-z0-9_-]{1,64}")) }) errors += "Step IDs must be 1–64 safe identifier characters."
        if (ids.size != ids.toSet().size) errors += "Step IDs must be unique."
        val indexById = ids.withIndex().associate { it.value to it.index }
        plan.steps.forEachIndexed { index, step ->
            if (step.description.length > 500) errors += "Step '${step.id}' description is too long."
            if (step.dependsOn.size != step.dependsOn.toSet().size) errors += "Step '${step.id}' has duplicate dependencies."
            step.dependsOn.forEach { dependency ->
                val dependencyIndex = indexById[dependency]
                if (dependencyIndex == null) errors += "Step '${step.id}' depends on unknown step '$dependency'."
                else if (dependencyIndex >= index) errors += "Step '${step.id}' must depend only on earlier steps; '$dependency' is not earlier."
            }
            val spec = registry.find(step.toolName)
            if (spec == null) {
                errors += "Step '${step.id}' references unknown tool '${step.toolName}'."
            } else {
                val resolution = registry.resolveToolCapability(spec, ownerSessionIdProvider())
                if (resolution.kind != CapabilityResolutionKind.READY) {
                    errors += "Tool '${step.toolName}' is not ready (${resolution.kind.name.lowercase()}): ${resolution.explanation}"
                }
                registry.validateArgumentsFor(step.toolName, step.arguments).forEach { errors += "Step '${step.id}': $it" }
                if (spec.requiresApproval && !registry.hasValidApprovalMetadata(step.toolName, step.arguments)) {
                    errors += "Step '${step.id}' is missing the declared target/destination metadata required for owner approval."
                }
            }
        }
        return AgentPlanValidationResult(errors.isEmpty(), errors.distinct())
    }
}
