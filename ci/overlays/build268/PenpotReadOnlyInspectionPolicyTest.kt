package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotReadOnlyInspectionPolicyTest {
    @Test fun exposesOnlyFixedTypedOperations() {
        PenpotReadOnlyInspectionPolicy.Operation.entries.forEach { operation ->
            val script = PenpotReadOnlyInspectionPolicy.scriptFor(operation.toolName)
            assertNotNull(script)
            assertTrue(script!!.contains("return {"))
            assertFalse(script.contains("createRectangle"))
            assertFalse(script.contains("setPluginData"))
        }
        assertNull(PenpotReadOnlyInspectionPolicy.scriptFor("execute_code"))
        assertNull(PenpotReadOnlyInspectionPolicy.scriptFor("delete_file"))
    }

    @Test fun parsesBoundedFileOverview() {
        val parsed = PenpotReadOnlyInspectionPolicy.parseResponse(
            """{"result":{"kind":"file_overview","file":{"id":"f1","name":"Design","revision":3},"currentPage":{"id":"p1","name":"Home"},"pageCount":1,"pages":[{"id":"p1","name":"Home"}],"truncated":false},"log":""}""",
            PenpotReadOnlyInspectionPolicy.Operation.FILE_OVERVIEW
        )
        assertTrue(parsed.contains("\"file_overview\""))
        assertTrue(parsed.contains("\"Home\""))
    }

    @Test fun parsesLayerInventoryWithoutTextContent() {
        val parsed = PenpotReadOnlyInspectionPolicy.parseResponse(
            """{"result":{"kind":"layer_inventory","page":{"id":"p1","name":"Home"},"totalShapes":1,"shapes":[{"id":"s1","parentId":null,"parentIndex":0,"name":"Header","type":"board","x":0,"y":0,"width":320,"height":80,"rotation":0,"visible":true,"opacity":1,"tokens":{}}],"truncated":false},"log":""}""",
            PenpotReadOnlyInspectionPolicy.Operation.LAYER_INVENTORY
        )
        assertTrue(parsed.contains("\"Header\""))
        assertFalse(parsed.contains("textContent"))
    }

    @Test fun rejectsWrongKindMissingFieldsAndOversizedPayloads() {
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                """{"result":{"kind":"layer_inventory","pages":[],"pageCount":0}}""",
                PenpotReadOnlyInspectionPolicy.Operation.FILE_OVERVIEW
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                """{"result":{"kind":"file_overview","pages":[],"pageCount":-1}}""",
                PenpotReadOnlyInspectionPolicy.Operation.FILE_OVERVIEW
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                "x".repeat(PenpotReadOnlyInspectionPolicy.MAX_RESPONSE_CHARS + 1),
                PenpotReadOnlyInspectionPolicy.Operation.FILE_OVERVIEW
            )
        }.isFailure)
    }

    @Test fun rejectsInvalidLayerNumbersAndOversizedTokenValues() {
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                """{"result":{"kind":"layer_inventory","page":{"id":"p1","name":"Home"},"totalShapes":1,"shapes":[{"id":"s1","parentId":null,"parentIndex":0,"name":"Header","type":"board","x":"NaN","y":0,"width":320,"height":80,"rotation":0,"visible":true,"opacity":1,"tokens":{}}],"truncated":false}}""",
                PenpotReadOnlyInspectionPolicy.Operation.LAYER_INVENTORY
            )
        }.isFailure)
        val longValue = "v".repeat(513)
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                """{"result":{"kind":"token_inventory","libraries":[],"tokenCount":1,"tokens":[{"id":"t1","name":"space.1","type":"dimension","description":"","resolvedValue":"$longValue","libraryId":"l1","libraryName":"Local","setName":"base"}],"truncated":false}}""",
                PenpotReadOnlyInspectionPolicy.Operation.TOKEN_INVENTORY
            )
        }.isFailure)
    }
    @Test fun usesDocumentedPenpotHelpersAndHonorsTheShapeLimit() {
        val layerScript = PenpotReadOnlyInspectionPolicy.scriptFor("nous_penpot_layer_inventory")!!
        assertTrue(layerScript.contains("penpotUtils.findShapes(() => true, page.root)"))
        assertTrue(layerScript.contains("allShapes.slice(0, 40)"))
        assertFalse(layerScript.contains("page.findShapes()"))
        val tokenScript = PenpotReadOnlyInspectionPolicy.scriptFor("nous_penpot_token_inventory")!!
        assertTrue(tokenScript.contains("penpotUtils.tokenOverview()"))
        assertFalse(tokenScript.contains("lib.tokens"))
        assertFalse(tokenScript.contains("resolvedValueString"))
        assertFalse(tokenScript.contains("penpot.openPage"))
    }

    @Test fun parsesTokenOverviewWithoutInventingTokenIdsOrValues() {
        val parsed = PenpotReadOnlyInspectionPolicy.parseResponse(
            """{"result":{"kind":"token_inventory","libraries":[{"id":"lib1","name":"Local"}],"tokenCount":2,"tokens":[{"name":"primary","type":"color","setName":"core"},{"name":"spacing.1","type":"dimension","setName":"core"}],"truncated":false}}""",
            PenpotReadOnlyInspectionPolicy.Operation.TOKEN_INVENTORY
        )
        assertTrue(parsed.contains("primary"))
        assertFalse(parsed.contains("resolvedValue"))
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(
                """{"result":{"kind":"token_inventory","libraries":[],"tokenCount":1,"tokens":[{"name":"primary","type":"color"}]}}""",
                PenpotReadOnlyInspectionPolicy.Operation.TOKEN_INVENTORY
            )
        }.isFailure)
    }

    @Test fun rejectsMoreThanFortyShapesEvenWhenMcpPayloadIsUnderByteLimit() {
        val shapes = (0..40).joinToString(",") { i ->
            """{"id":"s$i","name":"Layer","type":"rect","x":0,"y":0,"width":1,"height":1,"rotation":0,"opacity":1,"parentIndex":0}"""
        }
        val payload = """{"result":{"kind":"layer_inventory","page":{"id":"p1","name":"Home"},"totalShapes":41,"shapes":[$shapes],"truncated":true}}"""
        assertTrue(runCatching {
            PenpotReadOnlyInspectionPolicy.parseResponse(payload, PenpotReadOnlyInspectionPolicy.Operation.LAYER_INVENTORY)
        }.isFailure)
    }

}
