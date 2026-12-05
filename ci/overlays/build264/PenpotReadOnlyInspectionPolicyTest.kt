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
}
