package com.example.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.ReminderEntity
import java.util.Calendar

object ReminderScheduler {
  fun schedule(context: Context, reminder: ReminderEntity) {
    ReminderReceiver.ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, reminder)

    if (!reminder.isEnabled) {
      alarmManager.cancel(pendingIntent)
      return
    }

    val calendar = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, reminder.hour)
      set(Calendar.MINUTE, reminder.minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (timeInMillis <= System.currentTimeMillis()) {
        add(Calendar.DAY_OF_YEAR, 1)
      }
    }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      calendar.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  fun cancel(context: Context, reminder: ReminderEntity) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.cancel(buildPendingIntent(context, reminder))
  }

  fun sendImmediatePreview(context: Context, reminder: ReminderEntity) {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      putExtra(ReminderReceiver.EXTRA_ID, reminder.id.toInt())
      putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
      putExtra(ReminderReceiver.EXTRA_MESSAGE, reminder.message)
    }
    context.sendBroadcast(intent)
  }

  private fun buildPendingIntent(context: Context, reminder: ReminderEntity): PendingIntent {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      putExtra(ReminderReceiver.EXTRA_ID, reminder.id.toInt())
      putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
      putExtra(ReminderReceiver.EXTRA_MESSAGE, reminder.message)
    }
    return PendingIntent.getBroadcast(
      context,
      reminder.id.toInt().coerceAtLeast(1),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
