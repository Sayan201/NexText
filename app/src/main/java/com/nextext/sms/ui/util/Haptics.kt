package com.nextext.sms.ui.util

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Haptic vocabulary for NexText.
 *
 * Everything routes through [View.performHapticFeedback]: it needs no VIBRATE permission, honours
 * the system "touch feedback" switch, and uses the device's own intensity calibration, so a buzz
 * feels native instead of a canned waveform. `CONFIRM` / `REJECT` only exist on API 30+, so older
 * builds fall back to the long-press click rather than going silent.
 */
object Haptics {

    /** Something landed: a tab snapped in, a threshold was crossed. */
    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** A plain button press. */
    fun tap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }

    /** Opening a press-and-hold surface. */
    fun longPress(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    /** The action committed: swipe fired, message sent. */
    fun confirm(view: View) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(type)
    }

    /** The gesture was cancelled or hit a wall. */
    fun reject(view: View) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(type)
    }
}
