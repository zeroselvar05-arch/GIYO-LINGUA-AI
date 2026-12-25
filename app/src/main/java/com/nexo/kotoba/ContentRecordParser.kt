package com.nexo.kotoba

import org.json.JSONArray
import org.json.JSONObject

/** Typed representation of the versioned JSONL content-record contract. */
sealed class ContentRecord {
    abstract val id: String
    abstract val language: String
    abstract val level: String?
    abstract val tags: List<String>

    data class Example(
        val text: String,
        val reading: String?,
        val translation: String?,
        val translationLanguage: String?,
        val audioAssetId: String?
    )

    data class Vocabulary(
        override val id: String,
        override val language: String,
        override val level: String?,
        override val tags: List<String>,
        val term: String,
        val reading: String?,
        val romanization: String?,
        val meaning: String,
        val partOfSpeech: String?,
        val examples: List<Example>
    ) : ContentRecord()

    data class Kanji(
        override val id: String,
        override val language: String,
        override val level: String?,
        override val tags: List<String>,
        val character: String,
        val meanings: List<String>,
        val onReadings: List<String>,
        val kunReadings: List<String>,
        val grade: Int?,
        val jlptLevel: Int?,
        val strokeCount: Int?
    ) : ContentRecord()

    data class Grammar(
        override val id: String,
        override val language: String,
        override val level: String?,
        override val tags: List<String>,
        val pattern: String,
        val explanation: String,
        val formation: String?,
        val prerequisiteIds: List<String>,
        val examples: List<Example>
    ) : ContentRecord()

    data class Sentence(
        override val id: String,
        override val language: String,
        override val level: String?,
        override val tags: List<String>,
        val text: String,
        val reading: String?,
        val translation: String?,
        val translationLanguage: String?,
        val difficulty: String?,
        val audioAssetId: String?
    ) : ContentRecord()

    data class Dictionary(
        override val id: String,
        override val language: String,
        override val level: String?,
        override val tags: List<String>,
        val headword: String,
        val reading: String?,
        val partsOfSpeech: List<String>,
        val senses: List<Sense>
    ) : ContentRecord()

    data class Sense(val gloss: String, val language: String?, val tags: List<String>)
}

/**
 * Strict JSONL parser. It rejects malformed rows and duplicate IDs instead of
 * silently dropping or overwriting educational content.
 */
object ContentRecordParser {
    fun parseJsonl(input: String): List<ContentRecord> {
        val records = mutableListOf<ContentRecord>()
        val seenIds = HashSet<String>()
        input.lineSequence().forEachIndexed { index, raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEachIndexed
            val record = try {
                parseObject(JSONObject(line))
            } catch (error: Exception) {
                throw IllegalArgumentException("Invalid content record at line ${index + 1}: ${error.message}", error)
            }
            require(seenIds.add(record.id)) {
                "Duplicate content record ID '${record.id}' at line ${index + 1}."
            }
            records += record
        }
        return records
    }

    fun parseObject(json: JSONObject): ContentRecord {
        val id = required(json, "id")
        require(id.matches(Regex("^[A-Za-z0-9][A-Za-z0-9._:-]{1,127}$"))) { "Invalid record ID." }
        val language = required(json, "language")
        require(language.matches(Regex("^[a-z]{2,3}(-[A-Z]{2})?$"))) { "Invalid language code." }
        val level = optional(json, "level")
        val tags = stringArray(json.optJSONArray("tags"))
        return when (required(json, "type")) {
            "vocabulary" -> ContentRecord.Vocabulary(
                id, language, level, tags,
                required(json, "term"), optional(json, "reading"), optional(json, "romanization"),
                required(json, "meaning"), optional(json, "partOfSpeech"),
                examples(json.optJSONArray("examples"))
            )
            "kanji" -> {
                val character = required(json, "character")
                require(character.length <= 2) { "Kanji character must contain one ideograph (or a variation sequence)." }
                val meanings = stringArray(json.optJSONArray("meanings"))
                require(meanings.isNotEmpty()) { "Kanji meanings are required." }
                ContentRecord.Kanji(
                    id, language, level, tags, character, meanings,
                    stringArray(json.optJSONArray("onReadings")),
                    stringArray(json.optJSONArray("kunReadings")),
                    optionalInt(json, "grade", 1..12),
                    optionalInt(json, "jlptLevel", 1..5),
                    optionalInt(json, "strokeCount", 1..1000)
                )
            }
            "grammar" -> ContentRecord.Grammar(
                id, language, level, tags,
                required(json, "pattern"), required(json, "explanation"),
                optional(json, "formation"), stringArray(json.optJSONArray("prerequisiteIds")),
                examples(json.optJSONArray("examples"))
            )
            "sentence" -> ContentRecord.Sentence(
                id, language, level, tags, required(json, "text"),
                optional(json, "reading"), optional(json, "translation"),
                optional(json, "translationLanguage"), optional(json, "difficulty"),
                optional(json, "audioAssetId")
            )
            "dictionary" -> {
                val sensesJson = json.optJSONArray("senses")
                    ?: throw IllegalArgumentException("Dictionary senses are required.")
                require(sensesJson.length() > 0) { "Dictionary senses cannot be empty." }
                val senses = (0 until sensesJson.length()).map { index ->
                    val sense = sensesJson.optJSONObject(index)
                        ?: throw IllegalArgumentException("Dictionary sense $index must be an object.")
                    ContentRecord.Sense(
                        required(sense, "gloss"),
                        optional(sense, "language"),
                        stringArray(sense.optJSONArray("tags"))
                    )
                }
                ContentRecord.Dictionary(
                    id, language, level, tags, required(json, "headword"),
                    optional(json, "reading"), stringArray(json.optJSONArray("partOfSpeech")), senses
                )
            }
            else -> throw IllegalArgumentException("Unsupported content record type.")
        }
    }

    private fun examples(array: JSONArray?): List<ContentRecord.Example> {
        if (array == null) return emptyList()
        return (0 until array.length()).map { index ->
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Example $index must be an object.")
            ContentRecord.Example(
                required(item, "text"), optional(item, "reading"), optional(item, "translation"),
                optional(item, "translationLanguage"), optional(item, "audioAssetId")
            )
        }
    }

    private fun required(json: JSONObject, key: String): String =
        json.optString(key).trim().also {
            require(it.isNotEmpty() && it != "null") { "Required field '$key' is missing." }
        }

    private fun optional(json: JSONObject, key: String): String? =
        if (!json.has(key) || json.isNull(key)) null else json.optString(key).trim().ifEmpty { null }

    private fun optionalInt(json: JSONObject, key: String, range: IntRange): Int? {
        if (!json.has(key) || json.isNull(key)) return null
        val value = json.optInt(key, Int.MIN_VALUE)
        require(value in range) { "Field '$key' is outside its supported range." }
        return value
    }

    private fun stringArray(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).map { index ->
            array.optString(index).trim().also {
                require(it.isNotEmpty() && it != "null") { "Array values must be non-empty strings." }
            }
        }
    }
}
