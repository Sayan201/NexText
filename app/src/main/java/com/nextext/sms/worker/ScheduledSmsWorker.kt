package com.nextext.sms.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.nextext.sms.NexTextApplication
import com.nextext.sms.sms.NotificationHelper
import java.util.concurrent.TimeUnit

/**
 * Sends one queued message at its scheduled time.
 *
 * WorkManager owns the delay, so the send survives process death and reboots without an exact
 * alarm permission (targetSdk 35 makes SCHEDULE_EXACT_ALARM a user grant, which this app does not
 * ask for). Delivery can therefore be a few minutes late if the device is deep in Doze, which is
 * acceptable for a text message and is stated in the scheduling sheet.
 *
 * The row is deleted before the notification is posted, so a failed send is never retried behind
 * the user's back. That matters: SmsManager gives no delivery receipt here, and a blind retry
 * after a partial send would duplicate the message.
 */
class ScheduledSmsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NexTextApplication ?: return Result.success()
        val container = app.container
        val dao = container.database.scheduledMessageDao()

        val id = inputData.getLong(KEY_ID, -1L)
        if (id <= 0L) return Result.success()

        val scheduled = dao.findById(id) ?: return Result.success()

        // A clock change (or a restored queue) can fire this early; wait it out instead of
        // sending before the time the user picked.
        val remaining = scheduled.sendAt - System.currentTimeMillis()
        if (remaining > 60_000L && runAttemptCount < 5) {
            return Result.retry()
        }

        val outcome = container.smsRepository.sendSms(
            address = scheduled.address,
            body = scheduled.body,
            subId = scheduled.subId
        )
        dao.deleteById(id)

        NotificationHelper.showScheduledMessageNotification(
            context = applicationContext,
            notificationId = id,
            address = scheduled.address,
            body = scheduled.body,
            sent = outcome.isSuccess
        )
        return Result.success()
    }

    companion object {
        private const val KEY_ID = "scheduled_message_id"

        private fun workName(id: Long) = "nextext_scheduled_sms_$id"

        fun enqueue(context: Context, id: Long, sendAt: Long) {
            val delay = (sendAt - System.currentTimeMillis()).coerceAtLeast(0L)
            val request = OneTimeWorkRequestBuilder<ScheduledSmsWorker>()
                .setInputData(workDataOf(KEY_ID to id))
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                workName(id),
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancel(context: Context, id: Long) {
            WorkManager.getInstance(context).cancelUniqueWork(workName(id))
        }
    }
}
