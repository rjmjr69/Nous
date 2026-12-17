package com.aetherai.app.agent

import android.content.Context
import java.io.File

/** Full-flavor composition factory. The model path must be supplied by the owner's explicit import. */
object FunctionGemmaToolRouterFactory {
    fun create(
        context: Context,
        runtime: NousAgentToolRuntime,
        modelFileProvider: () -> File?
    ): FunctionGemmaToolRouter {
        val appContext = context.applicationContext
        return FunctionGemmaToolRouter(
            modelsDirectory = File(appContext.filesDir, "models"),
            modelFileProvider = modelFileProvider,
            currentOwnerSessionId = runtime::currentOwnerSessionId,
            availableTools = { intent -> runtime.availableToolDefinitions(intent) },
            riskForTool = { name -> runtime.registry.find(name)?.risk },
            inference = LiteRtFunctionGemmaInference(File(appContext.cacheDir, "functiongemma"))
        )
    }
}
