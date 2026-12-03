package com.nextext.sms.domain.parser

import com.nextext.sms.data.local.MessageEntity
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
}
