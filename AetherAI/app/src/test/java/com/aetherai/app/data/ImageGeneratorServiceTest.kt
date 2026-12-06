package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageGeneratorServiceTest {
    @Test fun recognizesNaturalLanguageImageRequestsWithoutImageNoun() {
        assertEquals("horse on a cow", ImageGeneratorService.extractImagePrompt("generate a horse on a cow"))
        assertEquals("red vintage truck", ImageGeneratorService.extractImagePrompt("Please create a red vintage truck"))
        assertEquals("dragon flying over a castle", ImageGeneratorService.extractImagePrompt("Could you generate a dragon flying over a castle?"))
    }
    @Test fun recognizesExplicitImageAndDrawingRequests() {
        assertEquals("a horse", ImageGeneratorService.extractImagePrompt("generate an image of a horse"))
        assertEquals("a mountain lake", ImageGeneratorService.extractImagePrompt("draw a mountain lake"))
        assertEquals("an old barn", ImageGeneratorService.extractImagePrompt("create a photorealistic picture of an old barn"))
    }
    @Test fun doesNotRouteOrdinaryWritingRequestsToImageGeneration() {
        assertNull(ImageGeneratorService.extractImagePrompt("generate a report about sales"))
        assertNull(ImageGeneratorService.extractImagePrompt("create a list of weekend chores"))
        assertNull(ImageGeneratorService.extractImagePrompt("write a story about a horse"))
    }
    @Test fun preservesActualRasterMimeTypeAndRejectsUnsupportedImageFormats() {
        assertEquals("image/png", ImageGeneratorService.normalizedImageMimeType("image/png; charset=binary"))
        assertEquals("image/jpeg", ImageGeneratorService.normalizedImageMimeType("image/jpeg"))
        assertEquals("image/jpeg", ImageGeneratorService.normalizedImageMimeType("image/jpg"))
        assertEquals("image/jpeg", ImageGeneratorService.normalizedImageMimeType("image/pjpeg"))
        assertEquals("image/webp", ImageGeneratorService.normalizedImageMimeType("image/webp"))
        assertNull(ImageGeneratorService.normalizedImageMimeType("image/svg+xml"))
        assertNull(ImageGeneratorService.normalizedImageMimeType("text/html"))
    }

}
