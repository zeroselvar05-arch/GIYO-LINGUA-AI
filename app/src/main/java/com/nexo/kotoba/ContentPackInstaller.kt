package com.nexo.kotoba

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

/**
 * Installs a locally supplied, already-reviewed content pack.
 *
 * The caller should run this blocking operation on Dispatchers.IO.
 * Only manifest.json and its single declared payload are copied. The staged
 * version is published with an atomic same-filesystem move after verification.
 */
object ContentPackInstaller {
    data class InstallResult(
        val installed: ContentPackRegistry.InstalledPack? = null,
        val rejectionReason: String? = null
    ) {
        val isInstalled: Boolean get() = installed != null
    }

    private val installLock = Any()

    /**
     * Source directory must contain manifest.json and the payload named by it.
     * Existing installed versions are never overwritten.
     */
    fun install(context: Context, sourceDirectory: File): InstallResult = synchronized(installLock) {
        var stagingRoot: File? = null
        try {
            val sourceRoot = sourceDirectory.canonicalFile
            require(sourceRoot.isDirectory) { "Selected source is not a directory." }

            val sourceManifest = File(sourceRoot, "manifest.json")
            require(sourceManifest.isFile && sourceManifest.canonicalFile.parentFile == sourceRoot) {
                "Source manifest is missing or unsafe."
            }

            val manifest = JSONObject(sourceManifest.readText(Charsets.UTF_8))
            val packId = manifest.optString("packId")
            val version = manifest.optString("packVersion")
            require(ContentPackRegistry.isValidPackId(packId)) { "Invalid pack ID." }
            require(ContentPackRegistry.isValidVersion(version)) { "Invalid pack version." }

            val payloadObject = manifest.optJSONObject("payload")
                ?: throw IllegalArgumentException("Missing payload metadata.")
            val payloadName = payloadObject.optString("fileName")
            require(ContentPackRegistry.isValidPayloadFileName(payloadName)) {
                "Invalid payload file name."
            }

            val sourcePayload = File(sourceRoot, payloadName)
            require(sourcePayload.isFile && sourcePayload.canonicalFile.parentFile == sourceRoot) {
                "Source payload is missing or unsafe."
            }

            val filesRoot = context.filesDir.canonicalFile
            val packsRoot = File(filesRoot, "content-packs")
            if (packsRoot.exists()) {
                require(packsRoot.isDirectory && packsRoot.canonicalFile.parentFile == filesRoot) {
                    "Content-pack storage path is unsafe."
                }
            } else {
                require(packsRoot.mkdir()) { "Could not create content-pack storage." }
            }

            val destinationPack = File(packsRoot, packId)
            val destinationVersion = File(destinationPack, version)
            require(!destinationVersion.exists()) {
                "This pack version is already installed; existing versions are never overwritten."
            }

            val stageRoot = File(filesRoot, ".giyo-pack-stage-${UUID.randomUUID()}")
            stagingRoot = stageRoot
            require(stageRoot.mkdir()) { "Could not create a private staging directory." }

            val stagedPack = File(stageRoot, packId)
            require(stagedPack.mkdir()) { "Could not create staged pack directory." }
            val stagedVersion = File(stagedPack, version)
            require(stagedVersion.mkdir()) { "Could not create staged version directory." }

            File(stagedVersion, "manifest.json").outputStream().buffered().use { output ->
                sourceManifest.inputStream().buffered().use { it.copyTo(output) }
            }
            File(stagedVersion, payloadName).outputStream().buffered().use { output ->
                sourcePayload.inputStream().buffered().use { it.copyTo(output) }
            }

            ContentPackRegistry.verifyDirectory(
                stageRoot.canonicalFile,
                stagedPack,
                stagedVersion
            )

            require(!destinationVersion.exists()) {
                "This pack version was installed concurrently; existing data was preserved."
            }
            if (!destinationPack.exists()) {
                require(destinationPack.mkdir()) { "Could not create destination pack directory." }
            }
            require(destinationPack.canonicalFile.parentFile == packsRoot.canonicalFile) {
                "Destination pack directory resolves outside content-pack storage."
            }

            // Staging and destination are both under filesDir, so ATOMIC_MOVE
            // publishes the fully verified directory in one filesystem operation.
            Files.move(stagedVersion.toPath(), destinationVersion.toPath(), StandardCopyOption.ATOMIC_MOVE)

            val installed = ContentPackRegistry.verifyDirectory(
                packsRoot.canonicalFile,
                destinationPack,
                destinationVersion
            )
            InstallResult(installed = installed)
        } catch (error: Exception) {
            InstallResult(rejectionReason = error.message ?: "Content pack installation failed.")
        } finally {
            stagingRoot?.deleteRecursively()
        }
    }
}
