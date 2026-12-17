package com.treno.app.data.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.treno.app.MainActivity
import com.treno.app.R
import com.treno.app.TrenoApplication
import com.treno.app.data.progress.weeklySummaryNotificationText
import com.treno.app.data.progress.weeklySummaryNotificationTitle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Programa el recordatorio diario (AlarmManager + receptor) y las notificaciones locales de
 * Treno. La configuración se guarda también en SharedPreferences para que los receptores
 * (reinicio del teléfono, aviso ya disparado) puedan reprogramar sin abrir la base de datos.
 */
object ReminderScheduler {
    private const val PREFS = "treno_recordatorios"
    private const val KEY_ENABLED = "recordatorio_activo"
    private const val KEY_HOUR = "recordatorio_hora"
    private const val KEY_MINUTE = "recordatorio_minuto"
    private const val KEY_WEEKLY = "resumen_semanal_activo"
    private const val REQUEST_CODE = 4101
    private const val REQUEST_CODE_WEEKLY = 4102

    const val CHANNEL_DAILY = "recordatorio_diario"
    const val CHANNEL_REST = "descanso_terminado"
    const val CHANNEL_WEEKLY = "resumen_semanal"
    const val CHANNEL_PRS = "records"
    const val DAILY_NOTIFICATION_ID = 2001
    const val REST_NOTIFICATION_ID = 2002
    const val WEEKLY_NOTIFICATION_ID = 2003
    const val PR_NOTIFICATION_ID = 2004

    /** Sincroniza preferencias del recordatorio con la alarma programada. */
    fun sync(context: Context, activo: Boolean, hora: Int, minuto: Int) {
        val h = hora.coerceIn(0, 23)
        val m = minuto.coerceIn(0, 59)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, activo)
            .putInt(KEY_HOUR, h)
            .putInt(KEY_MINUTE, m)
            .apply()
        if (activo) scheduleNext(context, h, m) else cancel(context)
    }

    /** Programa el próximo aviso diario a partir de ahora (o de la hora guardada). */
    fun rescheduleFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_ENABLED, false)) {
            scheduleNext(
                context,
                prefs.getInt(KEY_HOUR, 20),
                prefs.getInt(KEY_MINUTE, 0),
            )
        }
    }

    fun scheduleNext(context: Context, hora: Int, minuto: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = nextReminderMillis(System.currentTimeMillis(), hora, minuto)
        try {
            val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (exact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }

    // ---- Resumen semanal (domingos por la tarde) ----

    /** Activa o desactiva la notificación del resumen semanal. */
    fun syncWeekly(context: Context, activo: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_WEEKLY, activo)
            .apply()
        if (activo) scheduleNextWeekly(context) else cancelWeekly(context)
    }

    private fun weeklyPendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_WEEKLY,
        Intent(context, WeeklySummaryReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun scheduleNextWeekly(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = weeklyPendingIntent(context)
        val triggerAt = nextWeeklySummaryMillis(System.currentTimeMillis())
        try {
            val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (exact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancelWeekly(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = weeklyPendingIntent(context)
        alarmManager.cancel(pending)
        pending.cancel()
    }

    fun rescheduleWeeklyFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_WEEKLY, false)) scheduleNextWeekly(context)
    }

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val diario = NotificationChannel(
            CHANNEL_DAILY,
            "Recordatorio diario",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Aviso opcional a la hora elegida para entrenar."
        }
        val descanso = NotificationChannel(
            CHANNEL_REST,
            "Descanso terminado",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Aviso cuando acaba el descanso entre series."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 150, 350)
        }
        val semanal = NotificationChannel(
            CHANNEL_WEEKLY,
            "Resumen semanal",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Resumen opcional de tu semana (domingos por la tarde)."
        }
        val records = NotificationChannel(
            CHANNEL_PRS,
            "Nuevos récords",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Aviso al terminar una sesión cuando superas un récord."
        }
        manager.createNotificationChannel(diario)
        manager.createNotificationChannel(descanso)
        manager.createNotificationChannel(semanal)
        manager.createNotificationChannel(records)
    }

    /** Notificación de nuevo récord al finalizar una sesión. */
    fun showPrNotification(context: Context, texto: String) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_PRS)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle("¡Nuevo récord en Treno!")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(PR_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones no se muestra.
        }
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** Notificación del recordatorio diario. */
    fun showDailyReminder(context: Context) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle("Treno")
            .setContentText("Es tu hora de entrenar. Abre Treno y sigue tu plan de hoy.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(DAILY_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones: el recordatorio visual no se muestra.
        }
    }

    /** Notificación del resumen semanal con el texto ya calculado. */
    fun showWeeklySummary(context: Context, texto: String) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_WEEKLY)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle(weeklySummaryNotificationTitle())
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(WEEKLY_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones: no se muestra.
        }
    }

    /** Aviso de fin de descanso: suena, vibra y muestra una notificación local. */
    fun notifyRestFinished(context: Context, ejercicio: String) {
        ensureChannels(context)
        try {
            val tono = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(context.applicationContext, tono)?.play()
        } catch (_: Throwable) {
            // Si no se puede sonar, al menos vibra y notifica.
        }
        vibrate(context)
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_REST)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle("Descanso terminado")
            .setContentText("Ya puedes seguir con «$ejercicio».")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(REST_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones: queda el sonido y la vibración.
        }
    }

    private fun vibrate(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(550L, 200))
            }
        } catch (_: Throwable) {
            // Algunos dispositivos/emuladores no tienen vibrador.
        }
    }
}

/** Se dispara a la hora elegida: muestra la notificación y programa el día siguiente. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderScheduler.showDailyReminder(context.applicationContext)
        ReminderScheduler.rescheduleFromPrefs(context.applicationContext)
    }
}

/** Se dispara el domingo por la tarde: calcula el resumen de la semana y notifica. */
class WeeklySummaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        ReminderScheduler.rescheduleWeeklyFromPrefs(appContext)
        val activo = appContext.getSharedPreferences("treno_recordatorios", Context.MODE_PRIVATE)
            .getBoolean("resumen_semanal_activo", false)
        if (!activo) return
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = appContext as TrenoApplication
                val resumen = app.repository.weeklySummaryToday()
                ReminderScheduler.showWeeklySummary(appContext, weeklySummaryNotificationText(resumen))
            } catch (_: Throwable) {
                // Si falla la lectura, no se muestra notificación; se reintentará la semana siguiente.
            } finally {
                pendiente.finish()
            }
        }
    }
}

/** Tras reiniciar el teléfono, reprograma recordatorio diario y resumen semanal si estaban activos. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleFromPrefs(context.applicationContext)
            ReminderScheduler.rescheduleWeeklyFromPrefs(context.applicationContext)
        }
    }
}
