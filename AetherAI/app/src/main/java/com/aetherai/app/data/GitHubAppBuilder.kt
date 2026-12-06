package com.aetherai.app.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class GeneratedProjectFile(
    val relativePath: String,
    val content: String
)

data class GeneratedAppBundle(
    val appSlug: String,
    val appTitle: String,
    val files: List<GeneratedProjectFile>
)

data class GitHubBuildDispatchResult(
    val appDir: String,
    val filesCommitted: Int,
    val workflowTriggered: Boolean,
    val actionsUrl: String,
    val summary: String
)

/**
 * Isolated GitHub-only App Factory bridge.
 * Parses generated standalone Android project files from assistant responses, commits them
 * under `apps/<appSlug>/` in a user-configured GitHub App Factory repository, and triggers
 * `.github/workflows/build-app.yml` via `workflow_dispatch` to compile a full APK.
 */
object GitHubAppBuilder {
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    fun sanitizeAppSlug(rawName: String): String {
        val cleaned = rawName.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "-")
            .trim('-')
        return cleaned.ifBlank { "nous-generated-app" }.take(48)
    }

    /**
     * Parses assistant output formatted with `=== FILE: relative/path ===` blocks
     * (with optional fenced code blocks inside).
     */
    fun parseAppBundle(rawResponse: String, fallbackName: String = "nous-app"): GeneratedAppBundle? {
        val appTitleMatch = Regex("(?im)^===\\s*APP_NAME:\\s*(.+?)\\s*===\\s*$").find(rawResponse)
        val rawTitle = appTitleMatch?.groupValues?.getOrNull(1)?.trim().orEmpty().ifBlank { fallbackName }
        val appSlug = sanitizeAppSlug(rawTitle)

        val fileHeaderRegex = Regex("(?m)^===\\s*FILE:\\s*([^=\\r\\n]+?)\\s*===\\s*$")
        val matches = fileHeaderRegex.findAll(rawResponse).toList()
        if (matches.isEmpty()) return null

        val files = mutableListOf<GeneratedProjectFile>()
        for (i in matches.indices) {
            val rawPath = matches[i].groupValues[1].trim().replace("\\", "/").trimStart('/')
            if (rawPath.isBlank() || rawPath.contains("..")) continue
            val startIdx = matches[i].range.last + 1
            val endIdx = if (i + 1 < matches.size) matches[i + 1].range.first else rawResponse.length
            var body = rawResponse.substring(startIdx, endIdx).trim()
            if (body.startsWith("```")) {
                val firstNewline = body.indexOf('\n')
                if (firstNewline > 0) {
                    body = body.substring(firstNewline + 1)
                }
                if (body.endsWith("```")) {
                    body = body.removeSuffix("```").trimEnd()
                }
            }
            if (body.isNotBlank()) {
                files.add(GeneratedProjectFile(relativePath = rawPath, content = body + "\n"))
            }
        }
        if (files.isEmpty()) return null
        return GeneratedAppBundle(appSlug = appSlug, appTitle = rawTitle, files = files)
    }

    /**
     * System instructions injected only when App Factory mode is active so the model
     * emits complete, standalone Android Gradle + Kotlin files ready for GitHub Actions.
     */
    fun buildAppFactorySystemPrompt(): String = """
        You are in NOUS App Factory mode. Your job is to generate a COMPLETE, standalone, compilable Android app project (Kotlin + Jetpack Compose or Android Views, Gradle Kotlin DSL, AndroidManifest.xml, resources) that will be pushed to `apps/<app-slug>/` in a GitHub App Factory repository and compiled into a full APK by GitHub Actions.

        Output rules (STRICT):
        1. Start with a header line: `=== APP_NAME: <short-kebab-case-name> ===`
        2. Output EVERY file needed to compile with `./gradlew assembleDebug` using exact headers:
           `=== FILE: settings.gradle.kts ===`
           `=== FILE: build.gradle.kts ===`
           `=== FILE: gradle.properties ===`
           `=== FILE: app/build.gradle.kts ===`
           `=== FILE: app/src/main/AndroidManifest.xml ===`
           `=== FILE: app/src/main/java/com/example/<slug>/MainActivity.kt ===`
           (plus any additional Kotlin files and `res/values/strings.xml` / `themes.xml`).
        3. Use standard Android Gradle Plugin 8.7.2, Kotlin 2.0.21, compileSdk = 35, minSdk = 26, targetSdk = 35, and no local wrapper binary dependency (GitHub Actions invokes `gradle assembleDebug` directly).
        4. Keep every file complete—never use `// TODO` or elided placeholders.
    """.trimIndent()

    /**
     * Returns a ready-to-paste `.github/workflows/build-app.yml` workflow for the user's
     * standalone GitHub App Factory repository.
     */
    fun starterFactoryWorkflowYaml(): String = """
        name: Build Standalone App APK

        on:
          workflow_dispatch:
            inputs:
              app_dir:
                description: 'Subdirectory containing generated app (e.g. apps/weather-lookup)'
                required: true
                type: string

        jobs:
          build-apk:
            runs-on: ubuntu-latest
            steps:
              - name: Checkout App Factory repo
                uses: actions/checkout@v4

              - name: Set up JDK 17
                uses: actions/setup-java@v4
                with:
                  distribution: 'temurin'
                  java-version: '17'

              - name: Set up Android SDK
                uses: android-actions/setup-android@v3

              - name: Setup Gradle
                uses: gradle/actions/setup-gradle@v4
                with:
                  gradle-version: '8.10.2'

              - name: Build Debug APK
                working-directory: ${{ '$' }}{{ inputs.app_dir }}
                run: gradle assembleDebug --no-daemon

              - name: Upload Built APK Artifact
                uses: actions/upload-artifact@v4
                with:
                  name: ${{ '$' }}{{ github.run_id }}-app-debug-apk
                  path: ${{ '$' }}{{ inputs.app_dir }}/app/build/outputs/apk/debug/*.apk
    """.trimIndent()

    suspend fun pushBundleAndTriggerBuild(
        ownerRepo: String,
        branch: String,
        githubToken: String,
        bundle: GeneratedAppBundle,
        workflowFileName: String = "build-app.yml"
    ): GitHubBuildDispatchResult = withContext(Dispatchers.IO) {
        val cleanRepo = ownerRepo.trim().removePrefix("https://github.com/").trim('/')
        require(cleanRepo.contains("/") && cleanRepo.split("/").size == 2) {
            "Enter your GitHub App Factory repository as owner/repo (for example: myuser/nous-app-factory)."
        }
        val token = githubToken.trim()
        require(token.isNotBlank()) {
            "Add a fine-grained GitHub Personal Access Token (with Contents & Actions read/write) in App Factory settings."
        }
        val targetBranch = branch.trim().ifBlank { "main" }
        val appDir = "apps/${bundle.appSlug}"

        var committed = 0
        for (file in bundle.files) {
            val repoPath = "$appDir/${file.relativePath}"
            val encodedPath = repoPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
            val apiUrl = "https://api.github.com/repos/$cleanRepo/contents/$encodedPath"

            // Check existing file SHA so updates overwrite cleanly
            val getReq = Request.Builder()
                .url("$apiUrl?ref=$targetBranch")
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .get()
                .build()
            var existingSha: String? = null
            client.newCall(getReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val bodyStr = resp.body?.string().orEmpty()
                    existingSha = runCatching { JSONObject(bodyStr).optString("sha", "") }.getOrNull()?.takeIf { it.isNotBlank() }
                }
            }

            val b64Content = Base64.encodeToString(file.content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val putJson = JSONObject()
                .put("message", "NOUS App Factory: ${file.relativePath} (${bundle.appSlug})")
                .put("content", b64Content)
                .put("branch", targetBranch)
            if (!existingSha.isNullOrBlank()) {
                putJson.put("sha", existingSha)
            }

            val putReq = Request.Builder()
                .url(apiUrl)
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .put(putJson.toString().toRequestBody(jsonMedia))
                .build()

            client.newCall(putReq).execute().use { resp ->
                val respBody = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val msg = runCatching { JSONObject(respBody).optString("message") }.getOrNull().orEmpty()
                    throw IOException("GitHub rejected ${file.relativePath} (HTTP ${resp.code}): ${msg.ifBlank { respBody.take(180) }}")
                }
                committed++
            }
        }

        // Trigger workflow_dispatch on the dedicated App Factory workflow
        val dispatchUrl = "https://api.github.com/repos/$cleanRepo/actions/workflows/${workflowFileName.trim()}/dispatches"
        val dispatchPayload = JSONObject()
            .put("ref", targetBranch)
            .put("inputs", JSONObject().put("app_dir", appDir))

        val dispatchReq = Request.Builder()
            .url(dispatchUrl)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .post(dispatchPayload.toString().toRequestBody(jsonMedia))
            .build()

        var dispatched = false
        var dispatchNote = ""
        client.newCall(dispatchReq).execute().use { resp ->
            if (resp.isSuccessful || resp.code == 204) {
                dispatched = true
            } else {
                val errBody = resp.body?.string().orEmpty()
                dispatchNote = " (Workflow dispatch returned HTTP ${resp.code}: make sure .github/workflows/${workflowFileName.trim()} exists on '$targetBranch'.)"
            }
        }

        val actionsUrl = "https://github.com/$cleanRepo/actions"
        GitHubBuildDispatchResult(
            appDir = appDir,
            filesCommitted = committed,
            workflowTriggered = dispatched,
            actionsUrl = actionsUrl,
            summary = if (dispatched) {
                "Committed $committed files to $cleanRepo/$appDir and triggered GitHub Actions APK build. Check $actionsUrl to download the finished APK artifact."
            } else {
                "Committed $committed files to $cleanRepo/$appDir.$dispatchNote"
            }
        )
    }

    suspend fun fetchLatestRunStatus(
        ownerRepo: String,
        githubToken: String
    ): String = withContext(Dispatchers.IO) {
        val cleanRepo = ownerRepo.trim().removePrefix("https://github.com/").trim('/')
        require(cleanRepo.contains("/")) { "Configure owner/repo first." }
        val token = githubToken.trim()
        require(token.isNotBlank()) { "Configure your GitHub token first." }

        val req = Request.Builder()
            .url("https://api.github.com/repos/$cleanRepo/actions/runs?per_page=3")
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IOException("GitHub Actions status check failed (HTTP ${resp.code}).")
            }
            val runs = JSONObject(body).optJSONArray("workflow_runs") ?: JSONArray()
            if (runs.length() == 0) return@withContext "No GitHub Actions runs found yet for $cleanRepo."
            buildString {
                for (i in 0 until runs.length()) {
                    val run = runs.optJSONObject(i) ?: continue
                    val name = run.optString("name", "Workflow")
                    val status = run.optString("status", "unknown")
                    val conclusion = run.optString("conclusion", "").ifBlank { "in-progress" }
                    val htmlUrl = run.optString("html_url", "")
                    appendLine("• $name: $status ($conclusion)")
                    if (htmlUrl.isNotBlank()) appendLine("  $htmlUrl")
                }
            }.trim()
        }
    }
}
