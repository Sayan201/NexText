package com.nextext.sms.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The platform delivers WAP pushes to the default SMS app and expects this component to
        // exist. Downloading a notification PDU (fetch from the MMSC, persist RetrieveConf, insert
        // the parts) is the missing half: sending is implemented in `mms/MmsSender`, receive is
        // not wired yet, so the push is acknowledged and dropped instead of half-parsed.
    }
}
