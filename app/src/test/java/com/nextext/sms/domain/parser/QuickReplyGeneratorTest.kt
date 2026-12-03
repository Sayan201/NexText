package com.nextext.sms.domain.parser

import com.nextext.sms.ai.LocalLlmManager
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.QuickReplyLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickReplyGeneratorTest {

    private fun msg(
        body: String,
        isIncoming: Boolean = true,
        otpCode: String? = null
    ) = MessageEntity(
        id = 1L,
        threadId = 1L,
        address = "+919876543210",
        normalizedAddress = "+919876543210",
        body = body,
        timestamp = 1_700_000_000_000L,
        isIncoming = isIncoming,
        isRead = true,
        otpCode = otpCode
    )

    @Test
    fun returnsEmptyWhenCannotReply() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("Where are you?")),
            canReply = false
        )
        assertTrue(replies.isEmpty())
    }

    @Test
    fun suggestsLocationRepliesForWhereQuestion() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("Where are you right now?")),
            canReply = true
        )
        assertTrue(replies.contains("On my way"))
        assertTrue(replies.size <= 5)
    }

    @Test
    fun suggestsYesNoRepliesForQuestion() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("Are you coming today?")),
            canReply = true
        )
        assertEquals(listOf("Yes", "No", "Sure!", "Let me check", "Maybe"), replies)
    }

    @Test
    fun suggestsFollowUpsWhenLastMessageWasOutgoing() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("Reached home safely", isIncoming = false)),
            canReply = true
        )
        assertTrue(replies.isNotEmpty())
        assertTrue(replies.contains("Sounds good"))
    }

    @Test
    fun detectsBengaliScriptAndRepliesInBengali() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("তুমি এখন কোথায় আছো?")),
            canReply = true,
            preferredLanguage = QuickReplyLanguage.AUTO
        )
        assertTrue(replies.contains("আসছি"))
    }

    @Test
    fun detectsHindiScriptAndRepliesInHindi() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("आप अभी कहाँ हैं?")),
            canReply = true,
            preferredLanguage = QuickReplyLanguage.AUTO
        )
        assertTrue(replies.contains("आ रहा हूँ"))
    }

    @Test
    fun detectsBanglishAndHinglishInAutoMode() {
        val bn = QuickReplyGenerator.generate(
            messages = listOf(msg("kothay achis bhai?")),
            canReply = true,
            preferredLanguage = QuickReplyLanguage.AUTO
        )
        val hi = QuickReplyGenerator.generate(
            messages = listOf(msg("kahan ho abhi?")),
            canReply = true,
            preferredLanguage = QuickReplyLanguage.AUTO
        )
        assertTrue(bn.contains("আসছি"))
        assertTrue(hi.contains("आ रहा हूँ"))
    }

    @Test
    fun honorsExplicitLanguageOverride() {
        val replies = QuickReplyGenerator.generate(
            messages = listOf(msg("Where are you?")),
            canReply = true,
            preferredLanguage = QuickReplyLanguage.BENGALI
        )
        assertTrue(replies.contains("আসছি"))
    }

    @Test
    fun parsesAndSanitizesLlmQuickReplies() {
        val raw = """
            <think>thinking about SMS context</think>
            Here are 4 replies:
            1. Sure!
            2. "On my way"
            - আসছি
            * ठीक है
            5. Extra fifth reply
            <|im_end|>
        """.trimIndent()
        val parsed = LocalLlmManager.parseReplyLines(raw)
        assertEquals(listOf("Sure!", "On my way", "আসছি", "ठीक है"), parsed)
    }
}
