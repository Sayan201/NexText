package com.nextext.sms.mms

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import com.klinker.android.send_message.Message
import com.klinker.android.send_message.Settings
import com.klinker.android.send_message.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

/**
 * MMS send path.
 *
 * Android has no "send this bitmap" API: an MMS is a WAP PDU that must be composed, written to a
 * content Uri the phone process can read, and handed to `SmsManager.sendMultimediaMessage`. The
 * `android-smsmms` dependency owns that stack (SendReq builder, MmsFileProvider, outbox persist and
 * result receiver); this object only prepares the image and the carrier settings.
 *
 * Two hard requirements, both of which the wrapper reports as a failure instead of swallowing:
 *  - NexText must hold the default-SMS role, because the outbox insert and the MmsService call are
 *    gated on it.
 *  - The platform must expose MMS config for the selected subscription; that comes from the carrier
 *    APN through the library's bundled config, so no app-side MMSC entry is needed.
 */
object MmsSender {

    /** Carrier ceilings cluster around 600 KB–1 MB; 1600 px at q88 lands well under that. */
    private const val MAX_EDGE_PX = 1600
    private const val JPEG_QUALITY = 88
    private const val ATTACHMENT_DIR = "mms_attachments"

    fun isDefaultSmsApp(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
            if (roleManager?.isRoleHeld(android.app.role.RoleManager.ROLE_SMS) == true) {
                return true
            }
        }
        return Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    }

    /**
     * Decodes the picked Uri the way the platform would: `ImageDecoder` on API 28+ so EXIF
     * orientation is applied (a BitmapFactory decode sends sideways photos), sampling down in
     * bounds so a 48 MP camera capture never allocates the full frame.
     */
    suspend fun loadBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    // ImageInfo exposes a Size, not width/height fields.
                    val longest = max(info.size.width, info.size.height)
                    if (longest > MAX_EDGE_PX) {
                        decoder.setTargetSampleSize(
                            max(1, longest / MAX_EDGE_PX)
                        )
                    }
                }
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_EDGE_PX) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } ?: return@withContext null

            val longest = max(decoded.width, decoded.height)
            if (longest <= MAX_EDGE_PX) {
                decoded
            } else {
                val scale = MAX_EDGE_PX.toFloat() / longest
                val scaled = Bitmap.createScaledBitmap(
                    decoded,
                    max(1, (decoded.width * scale).toInt()),
                    max(1, (decoded.height * scale).toInt()),
                    true
                )
                if (scaled !== decoded) decoded.recycle()
                scaled
            }
        }.getOrNull()
    }

    /**
     * Decodes an app-private attachment copy. Bounded sampling keeps a 240 dp bubble from
     * allocating a full-resolution frame.
     */
    suspend fun loadBitmapFromPath(path: String, maxEdge: Int = MAX_EDGE_PX): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(path)
                if (!file.exists()) return@runCatching null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                var sample = 1
                while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxEdge) {
                    sample *= 2
                }
                BitmapFactory.decodeFile(
                    path,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            }.getOrNull()
        }

    /**
     * Copies the picked image into app-private storage and returns the absolute path. The bubble
     * renders from this copy, so the conversation survives the picker's transient grant and the
     * original being moved or deleted.
     */
    suspend fun persistAttachment(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, ATTACHMENT_DIR).apply { mkdirs() }
            val target = File(dir, "mms_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            target.absolutePath
        }.getOrNull()
    }

    fun deleteAttachment(path: String?): Unit {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }

    /**
     * Dispatches the MMS. `sendMultimediaMessage` is asynchronous: `Result.success` means the PDU
     * was composed and accepted by the platform MmsService, and the library's MmsSentReceiver flips
     * the outbox row to sent when the carrier answers.
     */
    fun send(
        context: Context,
        address: String,
        text: String,
        bitmap: Bitmap?,
        subId: Int
    ): Result<Unit> = runCatching {
        check(isDefaultSmsApp(context)) {
            "NexText has to be the default SMS app to send MMS"
        }

        val settings = Settings().apply {
            setSubscriptionId(if (subId >= 0) subId else Settings.DEFAULT_SUBSCRIPTION_ID)
            setUseSystemSending(true)
            setGroup(false)
            setDeliveryReports(false)
            setSplit(true)
            setSendLongAsMms(false)
        }

        val message = Message().apply {
            setText(text)
            setAddresses(arrayOf(address))
            if (bitmap != null) {
                setImage(bitmap)
                setImageNames(arrayOf("nextext_${System.nanoTime()}.jpg"))
            }
            // Persist into content://mms/outbox so the system MMS service can track and retry it.
            setSave(true)
        }

        Transaction(context.applicationContext, settings)
            .sendNewMessage(message, Transaction.NO_THREAD_ID)
    }
}
