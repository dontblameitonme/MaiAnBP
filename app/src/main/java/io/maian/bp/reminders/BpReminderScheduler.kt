package io.maian.bp.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.maian.bp.MainActivity
import java.util.Calendar
import java.util.concurrent.TimeUnit

class BpReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val label = inputData.getString(KEY_LABEL) ?: "测量血压"
        val id = inputData.getInt(KEY_NOTIFY_ID, 1001)
        if (ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            ensureChannel(applicationContext)
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_ENTRY, true)
            }
            val pi = PendingIntent.getActivity(
                applicationContext,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_myplaces)
                .setContentTitle(label)
                .setContentText("静坐 5 分钟后记录今日血压")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build()
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(id, notification)
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "bp_reminders"
        const val EXTRA_OPEN_ENTRY = "open_entry"
        const val KEY_LABEL = "label"
        const val KEY_NOTIFY_ID = "notify_id"

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                "血压测量提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(ch)
        }
    }
}

object BpReminderScheduler {
    private const val WORK_AM = "maian_reminder_am"
    private const val WORK_PM = "maian_reminder_pm"

    fun updateMorning(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        update(context, WORK_AM, enabled, hour, minute, "晨起测血压", 1001)
    }

    fun updateEvening(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        update(context, WORK_PM, enabled, hour, minute, "晚间测血压", 1002)
    }

    private fun update(
        context: Context,
        uniqueName: String,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        label: String,
        notifyId: Int
    ) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(uniqueName)
            return
        }
        BpReminderWorker.ensureChannel(context)
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delayMs = (next.timeInMillis - now.timeInMillis).coerceAtLeast(1000L)
        val req = PeriodicWorkRequestBuilder<BpReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    BpReminderWorker.KEY_LABEL to label,
                    BpReminderWorker.KEY_NOTIFY_ID to notifyId
                )
            )
            .build()
        wm.enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}
