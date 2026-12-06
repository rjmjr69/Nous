package com.aetherai.app

import com.aetherai.app.data.GitHubAppBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GitHubAppBuilderTest {
    @Test
    fun parsesStructuredAppBundleAndSanitizesSlug() {
        val sample = """
            === APP_NAME: Weather Lookup Pro! ===
            === FILE: settings.gradle.kts ===
            ```kotlin
            rootProject.name = "WeatherLookupPro"
            ```
            === FILE: app/src/main/AndroidManifest.xml ===
            <manifest package="com.example.weather" />
        """.trimIndent()

        val bundle = GitHubAppBuilder.parseAppBundle(sample)
        assertNotNull(bundle)
        assertEquals("weather-lookup-pro", bundle!!.appSlug)
        assertEquals(2, bundle.files.size)
        assertEquals("settings.gradle.kts", bundle.files[0].relativePath)
        assertEquals("app/src/main/AndroidManifest.xml", bundle.files[1].relativePath)
    }

    @Test
    fun returnsNullForNormalChatMessages() {
        assertNull(GitHubAppBuilder.parseAppBundle("Hello, here is a normal answer."))
    }
}
