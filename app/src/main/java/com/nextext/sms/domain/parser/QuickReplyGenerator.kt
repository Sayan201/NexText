package com.nextext.sms.domain.parser

import com.nextext.sms.data.local.MessageEntity

/**
 * Generates up to [MAX_REPLIES] fast, 100% on-device quick reply suggestions for a conversation
 * without network calls or heavy allocations.
 */
object QuickReplyGenerator {

    private const val MAX_REPLIES = 5

    private val defaultIncomingReplies = listOf(
        "Okay",
        "Got it",
        "Thanks!",
        "Sounds good",
        "Call you soon"
    )

    private val followUpReplies = listOf(
        "Sounds good",
        "On my way",
        "Let me know",
        "Call you soon",
        "Thanks!"
    )

    private val locationRegex = Regex("""\b(where|reached|reach|location|home|office|station|airport|address|nearby)\b""")
    private val etaRegex = Regex("""\b(when|what time|eta|how long|late|waiting|reach by)\b""")
    private val callRegex = Regex("""\b(call|talk|free|busy|available|speak|ring)\b""")
    private val plansRegex = Regex("""\b(meet|dinner|lunch|coffee|movie|plan|plans|tonight|tomorrow|weekend|join)\b""")
    private val thanksRegex = Regex("""\b(thanks|thank you|thx|ty|appreciated)\b""")
    private val sorryRegex = Regex("""\b(sorry|my bad|apologies|apologize)\b""")
    private val paymentRegex = Regex("""\b(send|pay|upi|gpay|transfer|amount|bill|share|split)\b""")
    private val greetingRegex = Regex("""^(hi+|hey+|hello+|yo|good\s+(morning|afternoon|evening|night))\b.*""")
    private val yesNoRegex = Regex("""\b(are you|can you|could you|will you|would you|did you|do you|have you|is it|was it|should we|shall we)\b""")
    private val ackRegex = Regex("""^(ok|okay|k|kk|sure|cool|great|nice|done|alright|fine)[.!]*$""")

    fun generate(messages: List<MessageEntity>, canReply: Boolean): List<String> {
        if (!canReply) return emptyList()

        val lastMessage = messages.lastOrNull() ?: return followUpReplies.take(MAX_REPLIES)
        if (!lastMessage.isIncoming) {
            return followUpReplies.take(MAX_REPLIES)
        }

        val raw = lastMessage.body.trim()
        val lower = raw.lowercase()
        if (lower.isBlank()) return defaultIncomingReplies

        val replies = when {
            lastMessage.otpCode != null -> listOf("Got it", "Thanks!", "Done")
            locationRegex.containsMatchIn(lower) -> listOf("On my way", "Almost there", "At home", "Just reached")
            etaRegex.containsMatchIn(lower) -> listOf("In 10 mins", "In 30 mins", "On my way", "Running a bit late")
            callRegex.containsMatchIn(lower) -> listOf("Call you soon", "I'm free now", "Can't talk right now", "Text me instead")
            plansRegex.containsMatchIn(lower) -> listOf("Sounds good", "I'm in!", "Let's do it", "Maybe later")
            thanksRegex.containsMatchIn(lower) -> listOf("You're welcome!", "No problem", "Anytime!", "Glad to help")
            sorryRegex.containsMatchIn(lower) -> listOf("No worries", "It's all good", "Totally fine!")
            paymentRegex.containsMatchIn(lower) -> listOf("Sending now", "Done", "On it", "Let me check")
            greetingRegex.matches(lower) -> {
                val greet = when {
                    "morning" in lower -> "Good morning!"
                    "afternoon" in lower -> "Good afternoon!"
                    "evening" in lower -> "Good evening!"
                    "night" in lower -> "Good night!"
                    else -> "Hey!"
                }
                listOf(greet, "Hi, how are you?", "Doing well, you?", "What's up?")
            }
            raw.endsWith("?") || yesNoRegex.containsMatchIn(lower) ->
                listOf("Yes", "No", "Sure!", "Let me check", "Maybe")
            ackRegex.matches(lower) ->
                listOf("👍", "Sounds good", "Thanks!", "Let me know")
            else -> defaultIncomingReplies
        }

        return replies.distinct().take(MAX_REPLIES)
    }
}
