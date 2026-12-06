package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.ImageAttachment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Persists staged composer attachments in app cacheDir so camera captures and selected files
 * survive Android background process death before the user taps Send.
 */
object PendingAttachmentStore {
    private const val FILE_NAME = "pending_composer_attachments.json"

    fun save(context: Context, attachments: List<ImageAttachment>) {
        runCatching {
            val target = File(context.cacheDir, FILE_NAME)
            if (attachments.isEmpty()) {
                if (target.exists()) target.delete()
                return
            }
            val arr = JSONArray()
            attachments.forEach { item ->
                arr.put(
                    JSONObject()
                        .put("dataBase64", item.dataBase64)
                        .put("mimeType", item.mimeType)
                        .put("previewBase64", item.previewBase64)
                        .put("label", item.label)
                )
            }
            target.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun load(context: Context): List<ImageAttachment> = runCatching {
        val target = File(context.cacheDir, FILE_NAME)
        if (!target.exists()) return emptyList()
        val arr = JSONArray(target.readText(Charsets.UTF_8))
        (0 until arr.length()).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val data = obj.optString("dataBase64")
            val mime = obj.optString("mimeType", "image/jpeg")
            val preview = obj.optString("previewBase64", data)
            val label = obj.optString("label", "")
            if (data.isBlank()) null
            else ImageAttachment(
                dataBase64 = data,
                mimeType = mime,
                previewBase64 = preview,
                label = label
            )
        }
    }.getOrDefault(emptyList())

    fun clear(context: Context) {
        runCatching {
            val target = File(context.cacheDir, FILE_NAME)
            if (target.exists()) target.delete()
        }
    }
}
