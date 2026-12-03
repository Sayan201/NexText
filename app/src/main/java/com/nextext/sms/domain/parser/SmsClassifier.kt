package com.nextext.sms.domain.parser

import com.nextext.sms.domain.model.MessageCategory
import com.nextext.sms.domain.model.ParsedSmsResult

object SmsParsingEngine {

    private val spamKeywordsRegex = Regex(
        pattern = """\b(congratulations\s+you\s+(?:have\s+)?won|you\s+(?:have\s+)?won\s+(?:rs\.?|inr|₹|\$)?\s*\d+|lottery|lucky\s+(?:draw|winner)|bumper\s+draw|selected\s+as\s+(?:a\s+)?winner|claim\s+your\s+(?:prize|reward|gift|voucher)|unclaimed\s+(?:prize|reward|bonus)|(?:kyc|pan\s*card|aadhaa?r|sim\s*card|electricity|power\s+supply|bank\s+a/?c|net\s*banking|account)\s+.*(?:will\s+be\s+)?(?:blocked|suspended|deactivated|disconnected|terminated|frozen)|(?:update|verify|complete)\s+(?:your\s+)?(?:kyc|pan|aadhaa?r)\s+(?:now|today|immediately|within)|click\s+(?:the\s+)?link\s+to\s+avoid\s+block|pre[- ]?approved\s+(?:personal\s+)?loan|instant\s+(?:personal\s+)?loan|zero\s+cibil|low\s+cibil|bad\s+cibil|loan\s+without\s+(?:docs|documents|cibil|paperwork)|rummy|teen\s*patti|poker|casino|aviator|satta|matka|betting|bet\s+now|welcome\s+bonus|deposit\s+bonus|free\s+spins|play\s*(?:&|and)\s*win|spin\s*(?:&|and)\s*win|jackpot|win\s+cash\s+now|work\s+from\s+home|part[- ]?time\s+job|daily\s+(?:income|earning|payout)|earn\s+(?:rs\.?|inr|₹|\$)?\s*\d+[\d,]*\s*(?:per\s*day|daily|/\s*day|weekly|per\s+month)|(?:parcel|package|courier).*(?:customs|held|incomplete\s+address))\b""",
        option = RegexOption.IGNORE_CASE
    )

    private val shortUrlRegex = Regex(
        pattern = """(?:https?://)?(?:bit\.ly|tinyurl\.com|cutt\.ly|rb\.gy|shorturl\.at|is\.gd|ow\.ly|tiny\.cc|rebrand\.ly|gg\.gg|t\.ly|wa\.me|t\.me)/\S+""",
        option = RegexOption.IGNORE_CASE
    )

    private val phishingUrgencyRegex = Regex(
        pattern = """\b(claim|win|won|bonus|loan|kyc|urgent|expire|blocked|suspend|verify|prize|lottery|earn|cash|job|click\s+here)\b""",
        option = RegexOption.IGNORE_CASE
    )

    private val genericUrlRegex = Regex(
        pattern = """https?://\S+""",
        option = RegexOption.IGNORE_CASE
    )

    private val promoKeywordsRegex = Regex(
        pattern = """\b(flat\s+\d+%|up\s*to\s+\d+%\s*off|\buse\s+code\b|coupon|promo\s*code|sale\s+(?:is\s+)?live|limited\s+period\s+offer|shop\s+now|order\s+now|book\s+now|special\s+offer|festive\s+offer|cashback\s+upto|free\s+delivery|subscribe\s+now|unsubscribe|opt[\s-]?out|t&c\s+apply)\b""",
        option = RegexOption.IGNORE_CASE
    )

    private val transactionalContextRegex = Regex(
        pattern = """\b(debited|credited|a/c|account|balance|avl\s*bal|upi|otp|verification\s+code|passcode|pnr|order|shipped|delivered|out\s+for\s+delivery|due\s+on|bill|emi|statement|recharge\s+successful|invoice)\b""",
        option = RegexOption.IGNORE_CASE
    )

    fun parse(
        address: String,
        body: String,
        timestamp: Long,
        isKnownContact: Boolean = false,
        isBlockedSender: Boolean = false,
        categoryOverride: MessageCategory? = null
    ): ParsedSmsResult {
        val otp = OtpExtractor.extract(address, body)
        val transaction = TransactionExtractor.extract(address, body)
        val reminder = ReminderExtractor.extract(address, body, timestamp)
        val transitOrder = TransitOrderExtractor.extract(address, body, timestamp)

        val category = when {
            isBlockedSender -> MessageCategory.SPAM
            categoryOverride != null -> categoryOverride
            else -> classify(
                address = address,
                body = body,
                isKnownContact = isKnownContact,
                hasOtp = otp != null,
                hasTransaction = transaction != null,
                hasReminder = reminder != null,
                hasTransitOrder = transitOrder != null
            )
        }

        return ParsedSmsResult(
            category = category,
            otp = otp,
            transaction = transaction,
            reminder = reminder,
            transitOrder = transitOrder
        )
    }

    private fun classify(
        address: String,
        body: String,
        isKnownContact: Boolean,
        hasOtp: Boolean,
        hasTransaction: Boolean,
        hasReminder: Boolean,
        hasTransitOrder: Boolean
    ): MessageCategory {
        // Spam signals (only when not a known contact)
        if (!isKnownContact && isLikelySpam(address, body, hasOtp, hasTransaction, hasTransitOrder)) {
            return MessageCategory.SPAM
        }

        // High-confidence transactional signals (Banks, OTPs, Bills, Transit/Delivery)
        if (hasOtp || hasTransaction || hasReminder || hasTransitOrder) {
            return MessageCategory.TRANSACTIONS
        }

        // DLT explicit tag (-P = Promotional, -T / -S / -G = Service/Transactional)
        val dltTag = SenderIdUtils.extractDltTag(address)
        if (dltTag == "P") {
            return MessageCategory.PROMOTIONS
        }

        // Promotional keywords from non-contact senders
        if (!isKnownContact && promoKeywordsRegex.containsMatchIn(body)) {
            return MessageCategory.PROMOTIONS
        }

        // Known contact or personal phone number without commercial content
        if (isKnownContact || SenderIdUtils.isPersonalPhoneNumber(address)) {
            return MessageCategory.PERSONAL
        }

        // Short codes / alphanumeric headers
        if (SenderIdUtils.isShortCodeOrAlphanumericSender(address)) {
            return if (transactionalContextRegex.containsMatchIn(body)) {
                MessageCategory.TRANSACTIONS
            } else {
                MessageCategory.PROMOTIONS
            }
        }

        return MessageCategory.PERSONAL
    }

    private fun isLikelySpam(
        address: String,
        body: String,
        hasOtp: Boolean,
        hasTransaction: Boolean,
        hasTransitOrder: Boolean
    ): Boolean {
        if (spamKeywordsRegex.containsMatchIn(body)) return true
        if (hasOtp || hasTransaction || hasTransitOrder) return false

        // Shortened link + urgent/claim/loan/scam hook from unknown sender
        if (shortUrlRegex.containsMatchIn(body) && phishingUrgencyRegex.containsMatchIn(body)) {
            return true
        }

        // Unsolicited unknown 10-digit mobile number sending promo + URL
        if (SenderIdUtils.isPersonalPhoneNumber(address) &&
            promoKeywordsRegex.containsMatchIn(body) &&
            genericUrlRegex.containsMatchIn(body)
        ) {
            return true
        }
        return false
    }
}
