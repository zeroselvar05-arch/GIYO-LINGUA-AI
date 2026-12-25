package com.nexo.kotoba

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentRecordParserTest {
    @Test
    fun parsesJapaneseVocabularyWithReadingAndExamples() {
        val records = ContentRecordParser.parseJsonl(
            """{"id":"ja.word.1","type":"vocabulary","language":"ja","term":"食べる","reading":"たべる","meaning":"to eat","examples":[{"text":"りんごを食べる。","translation":"I eat an apple."}]}"""
        )
        val word = records.single() as ContentRecord.Vocabulary
        assertEquals("食べる", word.term)
        assertEquals("たべる", word.reading)
        assertEquals("りんごを食べる。", word.examples.single().text)
    }

    @Test
    fun rejectsDuplicateIdsInsteadOfOverwriting() {
        val row = """{"id":"same.id","type":"sentence","language":"ja","text":"こんにちは"}"""
        val error = runCatching { ContentRecordParser.parseJsonl("$row\n$row") }.exceptionOrNull()
        assertTrue(error?.message.orEmpty().contains("Duplicate"))
    }

    @Test
    fun rejectsMissingFamilyRequiredFields() {
        val row = """{"id":"ja.word.2","type":"vocabulary","language":"ja","term":"猫"}"""
        val error = runCatching { ContentRecordParser.parseJsonl(row) }.exceptionOrNull()
        assertTrue(error?.message.orEmpty().contains("meaning"))
    }

    @Test
    fun parsesKanjiAndGrammarRecords() {
        val input = listOf(
            """{"id":"kanji.neko","type":"kanji","language":"ja","character":"猫","meanings":["cat"],"onReadings":["ビョウ"],"kunReadings":["ねこ"]}""",
            """{"id":"grammar.te-form","type":"grammar","language":"ja","pattern":"て-form","explanation":"Connects actions."}"""
        ).joinToString("\n")
        val parsed = ContentRecordParser.parseJsonl(input)
        assertTrue(parsed[0] is ContentRecord.Kanji)
        assertTrue(parsed[1] is ContentRecord.Grammar)
    }
}
