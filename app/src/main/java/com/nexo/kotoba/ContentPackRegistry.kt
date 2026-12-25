package com.nexo.kotoba

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * Read-only discovery and verification for already-installed content packs.
 *
 * Packs are staged under:
 * files/content-packs/{packId}/{packVersion}/manifest.json
 * files/content-packs/{packId}/{packVersion}/{payloadFile}
 *
 * This class deliberately does not download, install, activate, or delete packs.
 * A future installer must stage to a temporary directory and only publish the
 * directory after this verifier accepts it.
 */
object ContentPackRegistry {
    private val packIdPattern = Regex("^[a-z0-9]+([.-][a-z0-9]+)*$")
    private val versionPattern = Regex("^[0-9]+\\.[0-9]+\\.[0-9]+$")
    private val fileNamePattern = Regex("^[A-Za-z0-9][A-Za-z0-9._-]*$")

    data class InstalledPack(
        val packId: String,
        val version: String,
        val title: String,
        val language: String,
        val contentType: String,
        val licenseId: String,
        val payloadFile: File,
        val payloadFormat: String,
        val sha256: String
    )

    data class RejectedPack(
        val directory: String,
        val reason: String
    )

    data class ScanResult(
        val accepted: List<InstalledPack>,
        val rejected: List<RejectedPack>
    )

    fun isValidPackId(value: String): Boolean = packIdPattern.matches(value)

    fun isValidVersion(value: String): Boolean = versionPattern.matches(value)

    fun isValidPayloadFileName(value: String): Boolean =\n        fileNamePattern.matches(value) && value != "manifest.json"\n\n    fun isValidSha256(value: String): Boolean =
        value.length == 64 && value.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }

    /** Scan app-private pack storage; invalid or unapproved packs are never returned as usable. */
    fun scan(context: Context): ScanResult {
        val root = File(context.filesDir, "content-packs")
        if (!root.exists()) return ScanResult(emptyList(), emptyList())
        if (!root.isDirectory) {
            return ScanResult(emptyList(), listOf(RejectedPack(root.name, "Content-pack path is not a directory.")))
        }

        val accepted = mutableListOf<InstalledPack>()
        val rejected = mutableListOf<RejectedPack>()
        val rootCanonical = root.canonicalFile
        require(rootCanonical.parentFile == context.filesDir.canonicalFile) {
            "Content-pack root resolves outside app-private storage."
        }

        root.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }?.forEach { packDirectory ->
            packDirectory.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }?.forEach { versionDirectory ->
                try {
                    val pack = verifyDirectory(rootCanonical, packDirectory, versionDirectory)
                    accepted += pack
                } catch (error: Exception) {
                    rejected += RejectedPack(
                        directory = "${packDirectory.name}/${versionDirectory.name}",
                        reason = error.message ?: "Pack validation failed."
                    )
                }
            }
        }
        return ScanResult(accepted, rejected)
    }

    internal fun verifyDirectory(
        rootCanonical: File,
        packDirectory: File,
        versionDirectory: File
    ): InstalledPack {
        val packCanonical = packDirectory.canonicalFile
        val versionCanonical = versionDirectory.canonicalFile
        require(packCanonical.parentFile == rootCanonical) { "Pack directory escapes the content-pack root." }
        require(versionCanonical.parentFile == packCanonical) { "Version directory escapes its pack directory." }

        val manifestFile = File(versionCanonical, "manifest.json")
        require(manifestFile.isFile && manifestFile.canonicalFile.parentFile == versionCanonical) {
            "Missing or unsafe manifest.json."
        }
        val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))

        val schemaVersion = manifest.optString("schemaVersion")
        require(schemaVersion == "1.0.0") { "Unsupported manifest schema version: $schemaVersion" }

        val packId = manifest.optString("packId")
        val version = manifest.optString("packVersion")
        require(isValidPackId(packId) && packId == packDirectory.name) { "Invalid pack ID or directory mismatch." }
        require(isValidVersion(version) && version == versionDirectory.name) { "Invalid pack version or directory mismatch." }

        val title = manifest.optString("title").trim()
        val language = manifest.optString("language").trim()
        val contentType = manifest.optString("contentType").trim()
        require(title.isNotEmpty() && language.matches(Regex("^[a-z]{2,3}(-[A-Z]{2})?$")) &&
            contentType in setOf("dictionary", "vocabulary", "kanji", "grammar", "sentences", "pronunciation", "course", "mixed")) {
            "Pack title, language, and content type are required."
        }

        val source = manifest.optJSONObject("source")
            ?: throw IllegalArgumentException("Missing source metadata.")
        require(listOf("name", "url", "version", "retrievedAt").all { source.optString(it).isNotBlank() } &&
            source.optString("url").startsWith("https://")) {
            "Source name, URL, version, and retrieval date are required."
        }

        val license = manifest.optJSONObject("license")
            ?: throw IllegalArgumentException("Missing license metadata.")
        val licenseId = license.optString("spdxId").trim()
        require(licenseId.isNotEmpty() && licenseId != "NOASSERTION") { "A verified license identifier is required." }
        require(license.optString("licenseUrl").startsWith("https://")) { "A secure license URL is required." }
        require(license.optString("attribution").isNotBlank()) { "Required attribution is missing." }
        require(license.optString("licenseEvidence").startsWith("https://")) {
            "Evidence for the data license is required."
        }
        require(license.optString("redistributionStatus") == "approved") {
            "Pack is not approved for redistribution."
        }

        val distribution = manifest.optJSONObject("distribution")
            ?: throw IllegalArgumentException("Missing distribution metadata.")
        require(distribution.optString("delivery") in setOf("bundled", "optional-download", "user-import")) {
            "Unsupported pack delivery mode."
        }
        require(distribution.optBoolean("offlineAvailable", false)) {
            "This app accepts only packs marked as available offline."
        }

        val payload = manifest.optJSONObject("payload")
            ?: throw IllegalArgumentException("Missing payload metadata.")
        val payloadName = payload.optString("fileName")
        require(isValidPayloadFileName(payloadName)) {
            "Invalid payload file name."
        }
        val format = payload.optString("format")
        require(format in setOf("json", "jsonl", "tsv")) { "Unsupported payload format." }

        val quality = manifest.optJSONObject("quality")
            ?: throw IllegalArgumentException("Missing quality validation metadata.")
        require(quality.optString("validationStatus") == "passed") {
            "Pack content quality checks have not passed."
        }

        val integrity = manifest.optJSONObject("integrity")
            ?: throw IllegalArgumentException("Missing integrity metadata.")
        require(integrity.optString("algorithm") == "SHA-256") { "Unsupported integrity algorithm." }
        val expectedHash = integrity.optString("checksum")
        require(isValidSha256(expectedHash)) { "Invalid SHA-256 checksum in manifest." }

        val payloadFile = File(versionCanonical, payloadName)
        require(payloadFile.isFile && payloadFile.canonicalFile.parentFile == versionCanonical) {
            "Payload is missing or resolves outside the pack directory."
        }
        val actualHash = sha256(payloadFile)
        require(actualHash.equals(expectedHash, ignoreCase = true)) { "Payload checksum mismatch." }

        return InstalledPack(
            packId = packId,
            version = version,
            title = title,
            language = language,
            contentType = contentType,
            licenseId = licenseId,
            payloadFile = payloadFile,
            payloadFormat = format,
            sha256 = actualHash
        )
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
