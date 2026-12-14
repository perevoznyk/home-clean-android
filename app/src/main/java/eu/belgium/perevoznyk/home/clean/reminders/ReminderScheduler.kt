package eu.belgium.perevoznyk.home.clean.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import eu.belgium.perevoznyk.home.clean.MainActivity
import eu.belgium.perevoznyk.home.clean.R
import eu.belgium.perevoznyk.home.clean.data.HomeCleanDatabase
import eu.belgium.perevoznyk.home.clean.data.ReminderMode
import eu.belgium.perevoznyk.home.clean.data.ScheduleEngine
import eu.belgium.perevoznyk.home.clean.data.TaskEntity
import eu.belgium.perevoznyk.home.clean.data.VacationSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

const val CHANNEL_ID_REMINDERS = "home_clean_reminders"
private const val SUMMARY_NOTIFICATION_ID = 1_000_001
private const val PERIODIC_WORK = "home_clean_periodic_reminders"
private const val IMMEDIATE_WORK = "home_clean_check_now"

fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID_REMINDERS,
            "Home Clean reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recurring home maintenance and cleaning reminders"
        }
        manager.createNotificationChannel(channel)
    }
}

fun loadVacationSettings(context: Context): VacationSettings {
    val prefs = context.getSharedPreferences("home_clean_prefs", Context.MODE_PRIVATE)
    return VacationSettings(
        enabled = prefs.getBoolean("vac_enabled", false),
        startEpochDay = if (prefs.contains("vac_start")) prefs.getLong("vac_start", 0L) else null,
        endEpochDay = if (prefs.contains("vac_end")) prefs.getLong("vac_end", 0L) else null,
        globalReminderHour = prefs.getInt("global_hour", 9),
        globalReminderMinute = prefs.getInt("global_minute", 0)
    )
}

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val context = applicationContext
        val dao = HomeCleanDatabase.getInstance(context).dao()
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val vacation = loadVacationSettings(context)

        // Keep the schedule up to date even when the app is closed (skips, vacation, archive).
        val before = dao.getAllTasksOnce().filter { !it.isArchived }
        val after = ScheduleEngine.applyAutomatedRules(before, today, vacation)
        after.forEachIndexed { index, task ->
            if (task != before[index]) dao.updateTask(task)
        }

        // No notifications during vacation mode.
        if (ScheduleEngine.isInVacation(today, vacation)) return@withContext Result.success()

        ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!manager.areNotificationsEnabled()) return@withContext Result.success()

        val now = LocalTime.now()
        val nowMinutes = now.hour * 60 + now.minute
        val globalMinutes = vacation.globalReminderHour * 60 + vacation.globalReminderMinute

        val dueNow = after.filter { task ->
            if (task.isArchived || !task.reminder.enabled) return@filter false
            val r = task.reminder
            if (r.lastReminderEpochDay == todayEpoch) return@filter false
            val eligible = when (r.mode) {
                ReminderMode.DUE_DATE_ONLY ->
                    task.dueDateEpochDay == todayEpoch && r.remindersSentCount == 0
                ReminderMode.UNTIL_DONE_MAX_TIMES ->
                    task.dueDateEpochDay <= todayEpoch && r.remindersSentCount < r.maxReminders
            }
            if (!eligible) return@filter false
            val reminderMinutes = if (r.useGlobalDailyTime) globalMinutes else r.hour * 60 + r.minute
            nowMinutes >= reminderMinutes
        }

        val (shared, individual) = dueNow.partition { it.reminder.useGlobalDailyTime }

        for (task in individual) {
            notify(manager, context, task.id.toInt(), task.name, taskText(task))
        }

        if (shared.isNotEmpty()) {
            if (shared.size == 1) {
                val task = shared.first()
                notify(manager, context, SUMMARY_NOTIFICATION_ID, task.name, taskText(task))
            } else {
                val inbox = NotificationCompat.InboxStyle()
                shared.take(7).forEach { inbox.addLine(it.name) }
                if (shared.size > 7) inbox.setSummaryText("+${shared.size - 7} more")
                val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDERS)
                    .setSmallIcon(R.drawable.ic_stat_home)
                    .setContentTitle("${shared.size} tasks for today")
                    .setContentText(shared.joinToString(", ") { it.name })
                    .setStyle(inbox)
                    .setContentIntent(openAppIntent(context))
                    .setAutoCancel(true)
                    .build()
                manager.notify(SUMMARY_NOTIFICATION_ID, notification)
            }
        }

        for (task in dueNow) {
            dao.updateTask(
                task.copy(
                    reminder = task.reminder.copy(
                        remindersSentCount = task.reminder.remindersSentCount + 1,
                        lastReminderEpochDay = todayEpoch
                    )
                )
            )
        }
        Result.success()
    }

    private fun taskText(task: TaskEntity): String {
        val due = LocalDate.ofEpochDay(task.dueDateEpochDay)
        return task.note.ifBlank { if (due.isBefore(LocalDate.now())) "Overdue since $due" else "Planned for today" }
    }

    private fun notify(manager: NotificationManager, context: Context, id: Int, title: String, text: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_home)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        manager.notify(id, notification)
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        scheduleReminderWork(context)
    }
}

/** Checks every 15 minutes (the Android minimum) whether a reminder time has been reached. */
fun scheduleReminderWork(context: Context) {
    ensureNotificationChannel(context)
    val request = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        PERIODIC_WORK,
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

/** Runs one check right away, e.g. when the app is opened or settings change. */
fun runReminderCheckNow(context: Context) {
    val request = OneTimeWorkRequestBuilder<ReminderWorker>().build()
    WorkManager.getInstance(context).enqueueUniqueWork(IMMEDIATE_WORK, ExistingWorkPolicy.REPLACE, request)
}
