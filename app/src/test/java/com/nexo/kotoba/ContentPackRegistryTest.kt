package com.nexo.kotoba

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackRegistryTest {
    @Test
    fun acceptsSafePackIdentifiers() {
        assertTrue(ContentPackRegistry.isValidPackId("ja-jmdict"))
        assertTrue(ContentPackRegistry.isValidPackId("english.cefr"))
        assertFalse(ContentPackRegistry.isValidPackId("../outside"))
        assertFalse(ContentPackRegistry.isValidPackId("UpperCase"))
        assertFalse(ContentPackRegistry.isValidPackId("double..dot"))
    }

    @Test
    fun acceptsOnlySemanticVersions() {
        assertTrue(ContentPackRegistry.isValidVersion("1.0.0"))
        assertTrue(ContentPackRegistry.isValidVersion("12.3.45"))
        assertFalse(ContentPackRegistry.isValidVersion("../1.0.0"))
        assertFalse(ContentPackRegistry.isValidVersion("1.0"))
        assertFalse(ContentPackRegistry.isValidVersion("v1.0.0"))
    }

    @Test
    fun acceptsOnlySafePayloadFileNames() {
        assertTrue(ContentPackRegistry.isValidPayloadFileName("words.tsv"))
        assertTrue(ContentPackRegistry.isValidPayloadFileName("pack-v2.jsonl"))
        assertFalse(ContentPackRegistry.isValidPayloadFileName("../outside.tsv"))
        assertFalse(ContentPackRegistry.isValidPayloadFileName("manifest.json"))
        assertFalse(ContentPackRegistry.isValidPayloadFileName("nested/file.tsv"))
    }

    @Test
    fun validatesSha256Shape() {
        assertTrue(ContentPackRegistry.isValidSha256("a".repeat(64)))
        assertTrue(ContentPackRegistry.isValidSha256("0123456789abcdef".repeat(4)))
        assertFalse(ContentPackRegistry.isValidSha256("abc"))
        assertFalse(ContentPackRegistry.isValidSha256("g".repeat(64)))
    }
}
