package com.nextext.sms.domain.parser

import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.QuickReplyLanguage

/**
 * Layer 1 (instant, zero-model) quick reply generator supporting English, Bengali, and Hindi
 * (including Banglish / Hinglish intent & script detection).
 */
object QuickReplyGenerator {

    private const val MAX_REPLIES = 5

    enum class ReplyIntent {
        OTP,
        LOCATION,
        ETA,
        CALL,
        PLANS,
        THANKS,
        SORRY,
        PAYMENT,
        GREETING,
        QUESTION,
        ACK,
        DEFAULT_INCOMING,
        FOLLOW_UP
    }

    private val locationRegex = Regex(
        """\b(where|reached|reach|location|home|office|station|airport|address|nearby|kothay|bari|kahan|kidhar|ghar)\b|কোথায়|বাড়ি|কখন পৌছ|পৌঁছেছ|कहाँ|कहां|घर|लोकेशन"""
    )
    private val etaRegex = Regex(
        """\b(when|what time|eta|how long|late|waiting|kokhon|kotokkhon|deri|kab|kitna time|der)\b|কখন|কতক্ষণ|দেরি|कब|कितनी देर|टाइम"""
    )
    private val callRegex = Regex(
        """\b(call|talk|free|busy|available|speak|ring|phn|phone|kotha|baat)\b|ফোন|কল|কথা|ব্যস্ত|फ्री|কল|कॉल|बात|व्यस्त"""
    )
    private val plansRegex = Regex(
        """\b(meet|dinner|lunch|coffee|movie|plan|plans|tonight|tomorrow|weekend|join|dekha|kal|aaj|chalo|milte)\b|দেখা|আড্ডা|কালকে|প্ল্যান|मिलते|प्लान|कल|आज"""
    )
    private val thanksRegex = Regex(
        """\b(thanks|thank you|thx|ty|appreciated|dhonnobad|shukriya|dhanyawad|tnx)\b|ধন্যবাদ|থ্যাংকস|शुक्रिया|धन्यवाद|थैंक्स"""
    )
    private val sorryRegex = Regex(
        """\b(sorry|my bad|apologies|apologize|maaf|khoma)\b|সরি|দুঃখিত|ক্ষমা|माफ़|सॉरी"""
    )
    private val paymentRegex = Regex(
        """\b(send|pay|upi|gpay|phonepe|paytm|transfer|amount|bill|share|split|taka|pathao|paise|bhej)\b|টাকা|পাঠাও|বিল|পেমেন্ট|पैसे|भेज|बिल|पेमेंट"""
    )
    private val greetingRegex = Regex(
        """^(hi+|hey+|hello+|yo|good\s+(morning|afternoon|evening|night)|nomoshkar|namaste|kemon\s+ach|kaise\s+ho|kya\s+haal)\b.*|^(হাই|হ্যালো|নমস্কার|কেমন আছ|শুভ সকাল|শুভ রাত্রি|नमस्ते|हैलो|कैसे हो|सुप्रभात).*"""
    )
    private val yesNoRegex = Regex(
        """\b(are you|can you|could you|will you|would you|did you|do you|have you|is it|was it|should we|shall we|parbe|korbe|jabe|achis|acho|karoge|jaoge|hoga|kya)\b"""
    )
    private val ackRegex = Regex(
        """^(ok|okay|k|kk|sure|cool|great|nice|done|alright|fine|thik\s*ache|bhalo|theek\s*hai|accha|haan|hm+)[.!]*$|^(ঠিক আছে|আচ্ছা|ভালো|ওকে|হ্যাঁ|ठीक है|अच्छा|बढ़िया|ओके|हाँ)[.।!]*$"""
    )

    private val banglishMarkerRegex = Regex(
        """\b(kothay|kemon|korcho|korchis|ascho|aschis|aschi|jabo|jabe|achho|acho|achis|bhalo|dhonnobad|bari|ektu|pore|tomar|tumi|amar|taka|pathao|parbe|kokhon|thik\s*ache|bolchi)\b"""
    )
    private val hinglishMarkerRegex = Regex(
        """\b(kahan|kidhar|kaise|kaisa|kaisi|kar\s+rahe|kya|theek|thik\s*hai|shukriya|dhanyawad|ghar|abhi|baad\s+mein|haan|nahi|batao|bhej|paise|kitna|kab|milte|aao|aa\s+raha|karoge|jaoge|accha)\b"""
    )

    fun generate(
        messages: List<MessageEntity>,
        canReply: Boolean,
        preferredLanguage: QuickReplyLanguage = QuickReplyLanguage.AUTO
    ): List<String> {
        if (!canReply) return emptyList()

        val lastMessage = messages.lastOrNull()
        val language = resolveLanguage(messages, preferredLanguage)

        if (lastMessage == null || !lastMessage.isIncoming) {
            return repliesFor(ReplyIntent.FOLLOW_UP, language, rawLower = "").take(MAX_REPLIES)
        }

        val raw = lastMessage.body.trim()
        val lower = raw.lowercase()
        if (lower.isBlank()) {
            return repliesFor(ReplyIntent.DEFAULT_INCOMING, language, rawLower = "").take(MAX_REPLIES)
        }

        val intent = detectIntent(raw, lower, lastMessage.otpCode != null)
        return repliesFor(intent, language, lower).distinct().take(MAX_REPLIES)
    }

    internal fun resolveLanguage(
        messages: List<MessageEntity>,
        preferredLanguage: QuickReplyLanguage
    ): QuickReplyLanguage {
        if (preferredLanguage != QuickReplyLanguage.AUTO) return preferredLanguage

        val sampleText = messages.lastOrNull { it.isIncoming }?.body
            ?: messages.lastOrNull()?.body
            ?: return QuickReplyLanguage.ENGLISH

        if (containsBengaliScript(sampleText)) return QuickReplyLanguage.BENGALI
        if (containsDevanagariScript(sampleText)) return QuickReplyLanguage.HINDI

        val lower = sampleText.lowercase()
        if (banglishMarkerRegex.containsMatchIn(lower)) return QuickReplyLanguage.BENGALI
        if (hinglishMarkerRegex.containsMatchIn(lower)) return QuickReplyLanguage.HINDI
        return QuickReplyLanguage.ENGLISH
    }

    private fun containsBengaliScript(text: String): Boolean =
        text.any { it in '\u0980'..'\u09FF' }

    private fun containsDevanagariScript(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun detectIntent(raw: String, lower: String, hasOtp: Boolean): ReplyIntent = when {
        hasOtp -> ReplyIntent.OTP
        locationRegex.containsMatchIn(lower) -> ReplyIntent.LOCATION
        etaRegex.containsMatchIn(lower) -> ReplyIntent.ETA
        callRegex.containsMatchIn(lower) -> ReplyIntent.CALL
        plansRegex.containsMatchIn(lower) -> ReplyIntent.PLANS
        thanksRegex.containsMatchIn(lower) -> ReplyIntent.THANKS
        sorryRegex.containsMatchIn(lower) -> ReplyIntent.SORRY
        paymentRegex.containsMatchIn(lower) -> ReplyIntent.PAYMENT
        greetingRegex.matches(lower) -> ReplyIntent.GREETING
        raw.endsWith("?") || raw.endsWith("।") && yesNoRegex.containsMatchIn(lower) || yesNoRegex.containsMatchIn(lower) ->
            ReplyIntent.QUESTION
        ackRegex.matches(lower) -> ReplyIntent.ACK
        else -> ReplyIntent.DEFAULT_INCOMING
    }

    private fun repliesFor(
        intent: ReplyIntent,
        language: QuickReplyLanguage,
        rawLower: String
    ): List<String> = when (language) {
        QuickReplyLanguage.BENGALI -> bengaliReplies(intent, rawLower)
        QuickReplyLanguage.HINDI -> hindiReplies(intent, rawLower)
        QuickReplyLanguage.ENGLISH, QuickReplyLanguage.AUTO -> englishReplies(intent, rawLower)
    }

    private fun englishReplies(intent: ReplyIntent, rawLower: String): List<String> = when (intent) {
        ReplyIntent.OTP -> listOf("Got it", "Thanks!", "Done")
        ReplyIntent.LOCATION -> listOf("On my way", "Almost there", "At home", "Just reached")
        ReplyIntent.ETA -> listOf("In 10 mins", "In 30 mins", "On my way", "Running a bit late")
        ReplyIntent.CALL -> listOf("Call you soon", "I'm free now", "Can't talk right now", "Text me instead")
        ReplyIntent.PLANS -> listOf("Sounds good", "I'm in!", "Let's do it", "Maybe later")
        ReplyIntent.THANKS -> listOf("You're welcome!", "No problem", "Anytime!", "Glad to help")
        ReplyIntent.SORRY -> listOf("No worries", "It's all good", "Totally fine!")
        ReplyIntent.PAYMENT -> listOf("Sending now", "Done", "On it", "Let me check")
        ReplyIntent.GREETING -> {
            val greet = when {
                "morning" in rawLower -> "Good morning!"
                "afternoon" in rawLower -> "Good afternoon!"
                "evening" in rawLower -> "Good evening!"
                "night" in rawLower -> "Good night!"
                else -> "Hey!"
            }
            listOf(greet, "Hi, how are you?", "Doing well, you?", "What's up?")
        }
        ReplyIntent.QUESTION -> listOf("Yes", "No", "Sure!", "Let me check", "Maybe")
        ReplyIntent.ACK -> listOf("👍", "Sounds good", "Thanks!", "Let me know")
        ReplyIntent.DEFAULT_INCOMING -> listOf("Okay", "Got it", "Thanks!", "Sounds good", "Call you soon")
        ReplyIntent.FOLLOW_UP -> listOf("Sounds good", "On my way", "Let me know", "Call you soon", "Thanks!")
    }

    private fun bengaliReplies(intent: ReplyIntent, rawLower: String): List<String> = when (intent) {
        ReplyIntent.OTP -> listOf("পেয়েছি", "ধন্যবাদ!", "হয়ে গেছে")
        ReplyIntent.LOCATION -> listOf("আসছি", "প্রায় পৌঁছে গেছি", "বাড়িতে আছি", "এইমাত্র পৌঁছালাম")
        ReplyIntent.ETA -> listOf("১০ মিনিটে", "৩০ মিনিটে", "আসছি", "একটু দেরি হবে")
        ReplyIntent.CALL -> listOf("একটু পরে কল করছি", "এখন ফ্রি আছি", "এখন কথা বলতে পারছি না", "মেসেজ করো")
        ReplyIntent.PLANS -> listOf("দারুণ আইডিয়া", "আমি আছি!", "ঠিক আছে চলো", "পরে দেখা যাবে")
        ReplyIntent.THANKS -> listOf("স্বাগতম!", "কোনো সমস্যা নেই", "যেকোনো সময়!")
        ReplyIntent.SORRY -> listOf("কোনো ব্যাপার না", "একদম ঠিক আছে", "চিন্তা কোরো না")
        ReplyIntent.PAYMENT -> listOf("এখনই পাঠাচ্ছি", "পাঠিয়ে দিয়েছি", "দেখছি এক মিনিট")
        ReplyIntent.GREETING -> {
            val greet = when {
                "সকাল" in rawLower || "morning" in rawLower -> "শুভ সকাল!"
                "রাত্রি" in rawLower || "night" in rawLower -> "শুভ রাত্রি!"
                else -> "হাই! কেমন আছো?"
            }
            listOf(greet, "ভালো আছি, তুমি?", "কী খবর?", "বলো")
        }
        ReplyIntent.QUESTION -> listOf("হ্যাঁ", "না", "অবশ্যই!", "দেখে জানাচ্ছি", "হতে পারে")
        ReplyIntent.ACK -> listOf("👍", "ঠিক আছে", "ধন্যবাদ!", "জানিও")
        ReplyIntent.DEFAULT_INCOMING -> listOf("ঠিক আছে", "বুঝেছি", "ধন্যবাদ!", "আসছি", "একটু পরে কল করছি")
        ReplyIntent.FOLLOW_UP -> listOf("ঠিক আছে", "আসছি", "জানিও", "একটু পরে কল করছি", "ধন্যবাদ!")
    }

    private fun hindiReplies(intent: ReplyIntent, rawLower: String): List<String> = when (intent) {
        ReplyIntent.OTP -> listOf("मिल गया", "धन्यवाद!", "हो गया")
        ReplyIntent.LOCATION -> listOf("आ रहा हूँ", "बस पहुँचने वाला हूँ", "घर पर हूँ", "अभी पहुँचा")
        ReplyIntent.ETA -> listOf("10 मिनट में", "30 मिनट में", "आ रहा हूँ", "थोड़ी देर होगी")
        ReplyIntent.CALL -> listOf("थोड़ी देर में कॉल करता हूँ", "अभी फ्री हूँ", "अभी बात नहीं कर सकता", "मैसेज कर दो")
        ReplyIntent.PLANS -> listOf("अच्छा आइडिया है", "मैं तैयार हूँ!", "चलो करते हैं", "बाद में देखते हैं")
        ReplyIntent.THANKS -> listOf("कोई बात नहीं!", "स्वागत है", "कभी भी!")
        ReplyIntent.SORRY -> listOf("कोई बात नहीं", "सब ठीक है", "चिंता मत करो")
        ReplyIntent.PAYMENT -> listOf("अभी भेज रहा हूँ", "भेज दिया", "देखकर बताता हूँ")
        ReplyIntent.GREETING -> {
            val greet = when {
                "सुप्रभात" in rawLower || "morning" in rawLower -> "सुप्रभात!"
                "night" in rawLower -> "शुभ रात्रि!"
                else -> "नमस्ते! कैसे हो?"
            }
            listOf(greet, "मैं ठीक हूँ, आप?", "क्या हाल है?", "बताइए")
        }
        ReplyIntent.QUESTION -> listOf("हाँ", "नहीं", "बिल्कुल!", "देखकर बताता हूँ", "शायद")
        ReplyIntent.ACK -> listOf("👍", "ठीक है", "धन्यवाद!", "बता देना")
        ReplyIntent.DEFAULT_INCOMING -> listOf("ठीक है", "समझ गया", "धन्यवाद!", "आ रहा हूँ", "थोड़ी देर में कॉल करता हूँ")
        ReplyIntent.FOLLOW_UP -> listOf("ठीक है", "आ रहा हूँ", "बता देना", "थोड़ी देर में कॉल करता हूँ", "धन्यवाद!")
    }
}
