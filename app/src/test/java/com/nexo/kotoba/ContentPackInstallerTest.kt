package com.nexo.kotoba

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest

class ContentPackInstallerTest {
    @Test
    fun installsVerifiedPackAndPreservesItOnDuplicateAttempt() {
        val root = Files.createTempDirectory("giyo-installer-test").toFile()
        try {
            val filesDirectory = File(root, "app-files").apply { mkdirs() }
            val source = File(root, "source").apply { mkdirs() }
            val payload = """{"id":"hello","term":"こんにちは","meaning":"hello"}"""
            File(source, "words.jsonl").writeText(payload)
            writeManifest(source, payload, approved = true)

            val first = ContentPackInstaller.installInto(filesDirectory, source)
            assertTrue("Expected install success: ${first.rejectionReason}", first.isInstalled)
            val installedFile = File(filesDirectory, "content-packs/test-ja/1.0.0/words.jsonl")
            assertTrue(installedFile.isFile)
            assertEquals(payload, installedFile.readText())

            val second = ContentPackInstaller.installInto(filesDirectory, source)
            assertFalse(second.isInstalled)
            assertTrue(second.rejectionReason.orEmpty().contains("already installed"))
            assertEquals(payload, installedFile.readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsPackWithoutRedistributionApproval() {
        val root = Files.createTempDirectory("giyo-installer-blocked").toFile()
        try {
            val filesDirectory = File(root, "app-files").apply { mkdirs() }
            val source = File(root, "source").apply { mkdirs() }
            val payload = """{"id":"hello"}"""
            File(source, "words.jsonl").writeText(payload)
            writeManifest(source, payload, approved = false)

            val result = ContentPackInstaller.installInto(filesDirectory, source)
            assertFalse(result.isInstalled)
            assertTrue(result.rejectionReason.orEmpty().contains("not approved"))
            assertFalse(File(filesDirectory, "content-packs/test-ja/1.0.0").exists())
        } finally {
            root.deleteRecursively()
        }
    }

    private fun writeManifest(source: File, payload: String, approved: Boolean) {
        val checksum = MessageDigest.getInstance("SHA-256")
            .digest(payload.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val sourceObject = JSONObject()
            .put("name", "Test dataset")
            .put("url", "https://example.org/data")
            .put("version", "1")
            .put("retrievedAt", "2026-12-25")
        val licenseObject = JSONObject()
            .put("spdxId", "CC0-1.0")
            .put("licenseUrl", "https://example.org/license")
            .put("attribution", "Test attribution")
            .put("licenseEvidence", "https://example.org/license")
            .put("redistributionStatus", if (approved) "approved" else "blocked")
        val manifest = JSONObject()
            .put("schemaVersion", "1.0.0")
            .put("packId", "test-ja")
            .put("packVersion", "1.0.0")
            .put("title", "Test Japanese Pack")
            .put("language", "ja")
            .put("contentType", "vocabulary")
            .put("source", sourceObject)
            .put("license", licenseObject)
            .put("distribution", JSONObject()
                .put("delivery", "user-import")
                .put("offlineAvailable", true))
            .put("payload", JSONObject()
                .put("fileName", "words.jsonl")
                .put("format", "jsonl"))
            .put("quality", JSONObject().put("validationStatus", "passed"))
            .put("integrity", JSONObject()
                .put("algorithm", "SHA-256")
                .put("checksum", checksum))
        File(source, "manifest.json").writeText(manifest.toString())
    }
}
