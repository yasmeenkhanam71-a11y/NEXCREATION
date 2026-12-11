package com.example

import com.example.builder.BuilderFile
import com.example.builder.DiffLineType
import com.example.builder.NexoraAppBuilderBundler
import com.example.builder.NexoraAppBuilderTemplates
import com.example.prompt.NexoraPromptGeneratorEngine
import com.example.prompt.PromptCategory
import com.example.prompt.PromptDetailLevel
import com.example.prompt.PromptFramework
import com.example.prompt.PromptGeneratorConfig
import com.example.prompt.PromptOutputFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class NexoraPromptAndAppBuilderTest {

    @Test
    fun promptGeneratorSupportsAllCategoriesAndFormats() {
        assertEquals(7, PromptCategory.entries.size)
        val visualPrompt = NexoraPromptGeneratorEngine.buildOfflineExpertPrompt(
            PromptGeneratorConfig(
                category = PromptCategory.VIDEO_FILM,
                rawIdea = "Aerial drone shot over glowing glacial fjords",
                framework = PromptFramework.CINEMATIC_VISUAL,
                tone = "Cinematic",
                detailLevel = PromptDetailLevel.ULTRA_DETAILED,
                outputFormat = PromptOutputFormat.PROMPT_WITH_NEGATIVE
            )
        )
        assertTrue(visualPrompt.contains("PROMPT:"))
        assertTrue(visualPrompt.contains("NEGATIVE PROMPT:"))
        assertTrue(visualPrompt.contains("Aerial drone shot over glowing glacial fjords"))

        val jsonPrompt = NexoraPromptGeneratorEngine.buildOfflineExpertPrompt(
            PromptGeneratorConfig(
                category = PromptCategory.CODE_APPS,
                rawIdea = "Build a Compose habit tracker",
                outputFormat = PromptOutputFormat.JSON_SPEC
            )
        )
        assertTrue(jsonPrompt.contains("\"objective\": \"Build a Compose habit tracker\""))

        val quality = NexoraPromptGeneratorEngine.scorePrompt(visualPrompt)
        assertTrue("Expected high prompt quality score, got ${quality.score}", quality.score >= 80)
    }

    @Test
    fun appBuilderParsesGeminiDelimitedMultiFileOutput() {
        val rawResponse = """
            ===SUMMARY===
            Built a responsive neon calculator app with live history.
            ===PLAN===
            1. Design dark layout
            2. Build semantic HTML keypad
            3. Style glass buttons
            4. Wire calculator math state
            5. Verify zero runtime errors
            ===FILE:index.html===
            <!DOCTYPE html><html><head><title>Calc</title></head><body><div id="calc">0</div></body></html>
            ===FILE:styles.css===
            body { background: #080d19; color: #fff; }
            ===FILE:app.js===
            console.log('Calc loaded');
            ===END===
        """.trimIndent()

        val parsed = NexoraAppBuilderTemplates.parseGeminiBuildResponse(rawResponse, emptyList())
        assertNotNull(parsed)
        assertEquals(5, parsed!!.planSteps.size)
        assertEquals(3, parsed.files.size)
        assertTrue(parsed.modifiedFileNames.contains("index.html"))
        assertTrue(parsed.modifiedFileNames.contains("styles.css"))
        assertTrue(parsed.modifiedFileNames.contains("app.js"))
    }

    @Test
    fun appBuilderAssemblesHtmlExportsValidZipAndComputesDiff() {
        val project = NexoraAppBuilderTemplates.createProjectFromTemplate("saas")
        assertEquals(3, project.files.size)
        assertEquals(1, project.checkpoints.size)

        val html = NexoraAppBuilderBundler.assembleHtmlDocument(project.files, includeConsoleBridge = true)
        assertTrue(html.contains("NexoraConsole"))
        assertTrue(html.contains("<style>"))
        assertTrue(html.contains("<script>"))

        val zipBytes = NexoraAppBuilderBundler.exportProjectAsZipBytes(project)
        val entryNames = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entryNames += entry.name
                entry = zis.nextEntry
            }
        }
        assertTrue(entryNames.contains("index.html"))
        assertTrue(entryNames.contains("styles.css"))
        assertTrue(entryNames.contains("app.js"))
        assertTrue(entryNames.contains("standalone-preview.html"))

        val diff = NexoraAppBuilderBundler.computeSimpleDiff(
            oldText = "const a = 1;\nconst b = 2;",
            newText = "const a = 1;\nconst b = 3;"
        )
        assertTrue(diff.any { it.type == DiffLineType.REMOVED && it.text.contains("const b = 2;") })
        assertTrue(diff.any { it.type == DiffLineType.ADDED && it.text.contains("const b = 3;") })
    }

    @Test
    fun appBuilderAutoFixFallbackGuardsJavascriptErrors() {
        val buggyFiles = listOf(
            BuilderFile("index.html", "html", "<body></body>"),
            BuilderFile("app.js", "javascript", "nonExistentFn();")
        )
        val fixed = NexoraAppBuilderTemplates.synthesizeLocalFallbackBuild(
            userPrompt = "Fix this runtime error: ReferenceError nonExistentFn is not defined",
            existingFiles = buggyFiles
        )
        val fixedJs = fixed.files.first { it.name == "app.js" }.content
        assertTrue(fixedJs.contains("try {"))
        assertTrue(fixedJs.contains("catch (err)"))
    }
}
