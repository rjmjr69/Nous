package com.aetherai.app.data

data class NousPromptTemplate(
    val id: String,
    val title: String,
    val category: String,
    val starterPrompt: String
)

object PromptTemplateLibrary {
    val builtInTemplates: List<NousPromptTemplate> = listOf(
        NousPromptTemplate(
            id = "deep_research",
            title = "Deep Web Research",
            category = "Research",
            starterPrompt = "/research "
        ),
        NousPromptTemplate(
            id = "create_image",
            title = "Generate Image",
            category = "Creative",
            starterPrompt = "Generate a detailed image of "
        ),
        NousPromptTemplate(
            id = "multi_image",
            title = "3 Image Variations",
            category = "Creative",
            starterPrompt = "Generate 3 images of "
        ),
        NousPromptTemplate(
            id = "code_debug",
            title = "Debug & Optimize Code",
            category = "Coding",
            starterPrompt = "Review this code for bugs, edge cases, and performance improvements, then provide the fixed version:\n\n```\n"
        ),
        NousPromptTemplate(
            id = "study_quiz",
            title = "Practice Quiz (5 Qs)",
            category = "Learning",
            starterPrompt = "Create a 5-question multiple-choice quiz with an answer key and explanations on: "
        ),
        NousPromptTemplate(
            id = "exec_summary",
            title = "Structured Action Plan",
            category = "Productivity",
            starterPrompt = "Break this goal down into a phased step-by-step action plan with milestones and risks: "
        ),
        NousPromptTemplate(
            id = "local_calc",
            title = "Math & Stats Sandbox",
            category = "Sandbox",
            starterPrompt = "/calc "
        )
    )

    fun formatCatalogMarkdown(): String = buildString {
        appendLine("### NOUS Prompt & Command Templates")
        appendLine("| Category | Template | Command / Starter |")
        appendLine("| :--- | :--- | :--- |")
        for (t in builtInTemplates) {
            val preview = t.starterPrompt.replace("\n", " ").trim()
            appendLine("| ${t.category} | **${t.title}** | `$preview` |")
        }
        appendLine()
        appendLine("> Tip: You can also run `/calc`, `/stats`, `/json`, `/hash`, `/research`, or `/imagine` anytime.")
    }
}
