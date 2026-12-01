package com.nextext.sms.sms

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Sends a scheduled SMS message at the requested time via WorkManager.
 */
class ScheduledSmsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val address = inputData.getString(KEY_ADDRESS) ?: return Result.failure()
        val body = inputData.getString(KEY_BODY) ?: return Result.failure()
        val subId = inputData.getInt(KEY_SUB_ID, -1)

        return try {
            SmsSender.sendSms(
                context = applicationContext,
                address = address,
                body = body,
                subId = subId
            )
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_ADDRESS = "address"
        const val KEY_BODY = "body"
        const val KEY_SUB_ID = "sub_id"
    }
}
