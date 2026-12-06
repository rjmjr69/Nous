package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotHierarchyTreePolicyTest {
    @Test fun parsesBoundedNestedTree() {
        val payload = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p1","name":"Home"},"nodeCount":2,"truncated":false,"roots":[{"id":"b1","name":"Board","type":"board","children":[{"id":"s1","name":"Title","type":"text","children":[]}]}]}}"""
        val parsed = PenpotHierarchyTreePolicy.parseResponse(payload)
        assertEquals("p1", parsed.pageId)
        assertEquals(2, parsed.nodeCount)
        assertFalse(parsed.truncated)
    }

    @Test fun rejectsDuplicateIdsAndUnknownFields() {
        val duplicate = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":2,"roots":[{"id":"x","type":"board","children":[{"id":"x","type":"text"}]]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(duplicate) }.isFailure)
        val unknown = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":1,"roots":[{"id":"x","type":"board","textContent":"secret"}]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(unknown) }.isFailure)
    }

    @Test fun rejectsExcessiveDepthAndBreadth() {
        val deep = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":5,"roots":[{"id":"1","type":"x","children":[{"id":"2","type":"x","children":[{"id":"3","type":"x","children":[{"id":"4","type":"x","children":[{"id":"5","type":"x"}]}]}]}]}]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(deep) }.isFailure)
        val nodes = (1..61).joinToString(",") { """{"id":"s$it","type":"rect"}""" }
        val wide = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":61,"roots":[$nodes]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(wide) }.isFailure)
    }

    @Test fun rejectsMalformedChildAndMetadataShapes() {
        val badChildren = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":1,"roots":[{"id":"x","type":"board","children":"not-an-array"}]}}"""
        val badComponent = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":1,"roots":[{"id":"x","type":"board","component":"not-an-object"}]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(badChildren) }.isFailure)
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(badComponent) }.isFailure)
    }

    @Test fun rejectsInconsistentNodeCountAndMissingTruncationFlag() {
        val wrongCount = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":2,"truncated":false,"roots":[{"id":"x","type":"board","children":[]}]}}"""
        val missingTruncated = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":1,"roots":[{"id":"x","type":"board","children":[]}]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(wrongCount) }.isFailure)
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(missingTruncated) }.isFailure)
    }

    @Test fun rejectsInvalidLayoutNumbersAndOversizedResponses() {
        val badLayout = """{"result":{"kind":"hierarchy_inventory","page":{"id":"p","name":"P"},"nodeCount":1,"roots":[{"id":"x","type":"board","layout":{"gap":"NaN"}}]}}"""
        assertTrue(runCatching { PenpotHierarchyTreePolicy.parseResponse(badLayout) }.isFailure)
        assertTrue(runCatching {
            PenpotHierarchyTreePolicy.parseResponse("x".repeat(PenpotHierarchyTreePolicy.MAX_RESPONSE_CHARS + 1))
        }.isFailure)
    }
}
