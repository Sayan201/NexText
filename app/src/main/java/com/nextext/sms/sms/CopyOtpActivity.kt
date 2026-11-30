package com.nextext.sms.sms

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast

/**
 * Zero-UI trampoline for the notification's "Copy OTP" action.
 *
 * Android 10 clipboard ruling: ClipboardService.setPrimaryClip() first calls
 * clipboardAccessAllowed(OP_WRITE_CLIPBOARD, ...), which returns false unless the calling
 * uid owns the focused window (or is the default IME). A manifest BroadcastReceiver never
 * owns focus, so NotificationActionReceiver's write is silently discarded — the toast
 * fires, the clipboard stays unchanged. That is exactly the reported symptom.
 *
 * An activity does own a focusable window, and with showWhenLocked it keeps that focus
 * over the keyguard too. So the copy action is a PendingIntent.getActivity pointing here:
 * we write the code on the first focus gain, hand dismissal + mark-as-read back to the
 * broadcast receiver (which is already correct), then finish without ever drawing.
 */
class CopyOtpActivity : Activity() {

    private var handled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Invisible, click-through window: no layout, no theme flash.
        window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || handled) return
        handled = true
        copyOtpToClipboard()
        handOffDismissAndMarkRead()
        finish()
    }

    private fun copyOtpToClipboard() {
        val otp = intent?.getStringExtra(NotificationHelper.EXTRA_OTP_CODE)
            ?.takeIf { it.isNotBlank() } ?: return
        val clipboard = getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("OTP", otp))
        // Android 13+ renders its own clipboard confirmation; toast only below that.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, "OTP $otp copied", Toast.LENGTH_SHORT).show()
        }
    }

    /** Dismiss the notification and mark the thread read — the receiver already does both. */
    private fun handOffDismissAndMarkRead() {
        val threadId = intent?.getLongExtra(NotificationHelper.EXTRA_THREAD_ID, -1L) ?: -1L
        val notificationId = intent?.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1) ?: -1
        if (threadId == -1L && notificationId == -1) return
        sendBroadcast(
            Intent(this, NotificationActionReceiver::class.java).apply {
                action = NotificationHelper.ACTION_MARK_READ
                putExtra(NotificationHelper.EXTRA_THREAD_ID, threadId)
                putExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, notificationId)
            }
        )
    }
}
