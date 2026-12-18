package com.treno.app.data.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.treno.app.MainActivity
import com.treno.app.R
import com.treno.app.TrenoApplication
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.weeklyNutritionSummaryNotificationText
import com.treno.app.data.nutrition.weeklyNutritionSummaryNotificationTitle
import com.treno.app.data.progress.weeklySummaryNotificationText
import com.treno.app.data.progress.weeklySummaryNotificationTitle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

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
    private const val KEY_WEEKLY_NUTRITION = "resumen_semanal_nutricion_activo"
    private const val KEY_MEALS_ENABLED = "comidas_activo"
    private const val KEY_MEALS_SLOTS = "comidas_slots"
    private const val REQUEST_CODE = 4101
    private const val REQUEST_CODE_WEEKLY = 4102
    private const val REQUEST_CODE_MEAL_BASE = 4200
    private const val MAX_MEAL_SLOTS = 6

    const val CHANNEL_DAILY = "recordatorio_diario"
    const val CHANNEL_REST = "descanso_terminado"
    const val CHANNEL_WEEKLY = "resumen_semanal"
    const val CHANNEL_WEEKLY_NUTRITION = "resumen_semanal_nutricion"
    const val CHANNEL_PRS = "records"
    const val CHANNEL_WORKOUT = "entrenamiento"
    const val CHANNEL_WORKOUT_ALERT = "entrenamiento_aviso"
    const val CHANNEL_MEALS = "recordatorio_comidas"
    const val DAILY_NOTIFICATION_ID = 2001
    const val REST_NOTIFICATION_ID = 2002
    const val WEEKLY_NOTIFICATION_ID = 2003
    const val WEEKLY_NUTRITION_NOTIFICATION_ID = 2007
    const val PR_NOTIFICATION_ID = 2004
    const val SESSION_NOTIFICATION_ID = 2005
    const val SESSION_OVERTIME_NOTIFICATION_ID = 2006
    const val MEAL_NOTIFICATION_BASE = 2100
    private const val REQUEST_CODE_FINISH = 4103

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

    /**
     * Activa o desactiva las notificaciones del resumen semanal (entrenamiento y, opcionalmente,
     * nutrición). Comparten el mismo aviso de los domingos por la tarde: si cualquiera está
     * activo se programa la alarma, y el receptor muestra solo las que correspondan.
     */
    fun syncWeekly(context: Context, activo: Boolean, nutricionActivo: Boolean = false) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_WEEKLY, activo)
            .putBoolean(KEY_WEEKLY_NUTRITION, nutricionActivo)
            .apply()
        if (activo || nutricionActivo) scheduleNextWeekly(context) else cancelWeekly(context)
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
        if (prefs.getBoolean(KEY_WEEKLY, false) || prefs.getBoolean(KEY_WEEKLY_NUTRITION, false)) {
            scheduleNextWeekly(context)
        }
    }

    // ---- Recordatorios de comidas (varias franjas al día, con rango horario opcional) ----

    private fun parseSlots(raw: String?): List<MealReminderSlot> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val tipo = runCatching { TipoComida.valueOf(o.optString("tipoComida")) }.getOrNull()
                    ?: return@mapNotNull null
                MealReminderSlot(
                    id = o.optInt("id", i),
                    orden = o.optInt("orden", i),
                    tipoComida = tipo,
                    etiqueta = o.optString("etiqueta", tipo.label),
                    hora = o.optInt("hora", 12),
                    minuto = o.optInt("minuto", 0),
                    horaFin = if (o.isNull("horaFin")) null else o.optInt("horaFin"),
                    minutoFin = if (o.isNull("minutoFin")) null else o.optInt("minutoFin"),
                    activo = o.optBoolean("activo", true),
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun slotsToJson(slots: List<MealReminderSlot>): String {
        val arr = JSONArray()
        slots.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("orden", s.orden)
                put("tipoComida", s.tipoComida.name)
                put("etiqueta", s.etiqueta)
                put("hora", s.hora)
                put("minuto", s.minuto)
                put("horaFin", s.horaFin ?: JSONObject.NULL)
                put("minutoFin", s.minutoFin ?: JSONObject.NULL)
                put("activo", s.activo)
            })
        }
        return arr.toString()
    }

    private fun mealPendingIntent(context: Context, slot: MealReminderSlot): PendingIntent {
        val intent = Intent(context, MealReminderReceiver::class.java).apply {
            putExtra("id", slot.id)
            putExtra("tipo", slot.tipoComida.name)
            putExtra("etiqueta", slot.etiqueta)
            putExtra("hora", slot.hora)
            putExtra("minuto", slot.minuto)
            putExtra("horaFin", slot.horaFin ?: -1)
            putExtra("minutoFin", slot.minutoFin ?: -1)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_MEAL_BASE + slot.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun cancelMealAlarm(context: Context, id: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_MEAL_BASE + id,
            Intent(context, MealReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }

    internal fun scheduleNextMeal(context: Context, slot: MealReminderSlot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = mealPendingIntent(context, slot)
        val triggerAt = nextReminderMillis(System.currentTimeMillis(), slot.hora, slot.minuto)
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

    /** Guarda la configuración de recordatorios de comidas y reprograma las alarmas de cada franja. */
    fun syncMealReminders(context: Context, activo: Boolean, slots: List<MealReminderSlot>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MEALS_ENABLED, activo)
            .putString(KEY_MEALS_SLOTS, slotsToJson(slots))
            .apply()
        for (i in 0 until MAX_MEAL_SLOTS) cancelMealAlarm(context, i)
        if (!activo) return
        slots.filter { it.activo }
            .forEach { slot -> scheduleNextMeal(context, slot.copy(id = slot.id.coerceIn(0, MAX_MEAL_SLOTS - 1))) }
    }

    /** Tras reiniciar o reprogramar: vuelve a poner las alarmas de comidas activas. */
    fun rescheduleMealRemindersFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_MEALS_ENABLED, false)) return
        parseSlots(prefs.getString(KEY_MEALS_SLOTS, null))
            .filter { it.activo && it.id in 0 until MAX_MEAL_SLOTS }
            .forEach { slot -> scheduleNextMeal(context, slot) }
    }

    /** Notificación de una franja de comida (desayuno, almuerzo, cena, snack…). */
    fun showMealReminder(context: Context, slot: MealReminderSlot) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val texto = textoNotificacionComida(slot)
        val notification = NotificationCompat.Builder(context, CHANNEL_MEALS)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle(tituloNotificacionComida(slot))
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFFB7E07A.toInt())
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(MEAL_NOTIFICATION_BASE + slot.id.coerceIn(0, MAX_MEAL_SLOTS - 1), notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones no se muestra.
        }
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
            description = "Resumen opcional de tu semana de entrenamiento (domingos por la tarde)."
        }
        val semanalNutricion = NotificationChannel(
            CHANNEL_WEEKLY_NUTRITION,
            "Resumen semanal de nutrición",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Resumen opcional de tu alimentación (domingos por la tarde): media, adherencia y racha."
        }
        val records = NotificationChannel(
            CHANNEL_PRS,
            "Nuevos récords",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Aviso al terminar una sesión cuando superas un récord."
        }
        val entrenamiento = NotificationChannel(
            CHANNEL_WORKOUT,
            "Entrenamiento en curso",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Muestra el tiempo que llevas entrenando mientras hay una sesión activa."
            setShowBadge(false)
        }
        val avisoEntrenamiento = NotificationChannel(
            CHANNEL_WORKOUT_ALERT,
            "Aviso de sesión larga",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Avisa si la sesión supera tu tiempo promedio para que no olvides finalizarla."
            enableVibration(true)
        }
        val comidas = NotificationChannel(
            CHANNEL_MEALS,
            "Recordatorios de comidas",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Avisos opcionales a la hora de cada comida (desayuno, almuerzo, cena, snacks)."
        }
        manager.createNotificationChannel(diario)
        manager.createNotificationChannel(descanso)
        manager.createNotificationChannel(semanal)
        manager.createNotificationChannel(semanalNutricion)
        manager.createNotificationChannel(records)
        manager.createNotificationChannel(entrenamiento)
        manager.createNotificationChannel(avisoEntrenamiento)
        manager.createNotificationChannel(comidas)
    }

    // ---- Notificación de sesión en curso ----

    /** Abre la app ejecutando la orden de finalizar (muestra el resumen para confirmar). */
    private fun finishWorkoutIntent(context: Context): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("treno://entrenar?comando=finalizar%20entrenamiento")).apply {
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_FINISH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /**
     * Notificación persistente y silenciosa de sesión activa. Muestra el tiempo transcurrido
     * con el cronómetro del sistema (desde [inicioMillis]) y un botón «Finalizar». Si la
     * sesión ya superó el tiempo promedio ([overtime]) se muestra en rojo con aviso.
     */
    fun showWorkoutOngoing(
        context: Context,
        titulo: String,
        inicioMillis: Long,
        overtime: Boolean,
        averageMinutes: Int,
    ) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val texto = if (overtime) {
            "¿Sigues entrenando? Superaste tu tiempo promedio ($averageMinutes min). Toca Finalizar."
        } else {
            "Tiempo de entrenamiento en curso · toca para volver"
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_WORKOUT)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setColor(if (overtime) 0xFFE5484D.toInt() else 0xFFB7E07A.toInt())
            .setUsesChronometer(true)
            .setWhen(inicioMillis)
            .setShowWhen(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentIntent(openAppIntent(context))
            .addAction(0, "Finalizar", finishWorkoutIntent(context))
            .build()
        try {
            NotificationManagerCompat.from(context).notify(SESSION_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones no se muestra.
        }
    }

    /** Aviso puntual cuando la sesión activa supera el tiempo promedio habitual del usuario. */
    fun showWorkoutOvertimeAlert(
        context: Context,
        titulo: String,
        elapsedMinutes: Int,
        averageMinutes: Int,
    ) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val texto = "Llevas $elapsedMinutes min entrenando y tu promedio es $averageMinutes min. " +
            "Finaliza la sesión si ya terminaste para no registrar tiempo de más."
        val notification = NotificationCompat.Builder(context, CHANNEL_WORKOUT_ALERT)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle("¿Sigues entrenando?")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(0xFFE5484D.toInt())
            .setContentIntent(openAppIntent(context))
            .addAction(0, "Finalizar", finishWorkoutIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(SESSION_OVERTIME_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones no se muestra.
        }
    }

    /** Quita la notificación de sesión en curso (al terminar, descartar o borrar la sesión). */
    fun cancelWorkoutNotifications(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(SESSION_NOTIFICATION_ID)
            NotificationManagerCompat.from(context).cancel(SESSION_OVERTIME_NOTIFICATION_ID)
        } catch (_: SecurityException) {
            // Nada que cancelar.
        }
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

    /** Notificación del resumen semanal de nutrición con el texto ya calculado. */
    fun showNutritionWeeklySummary(context: Context, texto: String) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_WEEKLY_NUTRITION)
            .setSmallIcon(R.drawable.ic_stat_treno)
            .setContentTitle(weeklyNutritionSummaryNotificationTitle())
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(WEEKLY_NUTRITION_NOTIFICATION_ID, notification)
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
        val prefs = appContext.getSharedPreferences("treno_recordatorios", Context.MODE_PRIVATE)
        val entrenoActivo = prefs.getBoolean("resumen_semanal_activo", false)
        val nutricionActivo = prefs.getBoolean("resumen_semanal_nutricion_activo", false)
        if (!entrenoActivo && !nutricionActivo) return
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = appContext as TrenoApplication
                if (entrenoActivo) {
                    val resumen = app.repository.weeklySummaryToday()
                    ReminderScheduler.showWeeklySummary(appContext, weeklySummaryNotificationText(resumen))
                }
            } catch (_: Throwable) {
                // Si falla la lectura del entrenamiento, se intenta igualmente la de nutrición.
            }
            try {
                if (nutricionActivo) {
                    val app = appContext as TrenoApplication
                    val resumen = app.repository.weeklyNutritionSummaryToday()
                    ReminderScheduler.showNutritionWeeklySummary(
                        appContext,
                        weeklyNutritionSummaryNotificationText(resumen),
                    )
                }
            } catch (_: Throwable) {
                // Si falla la lectura de nutrición, se reintentará la semana siguiente.
            } finally {
                pendiente.finish()
            }
        }
    }
}

/** Se dispara a la hora de una franja de comida: notifica y reprograma la del día siguiente. */
class MealReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val tipo = runCatching { TipoComida.valueOf(intent?.getStringExtra("tipo").orEmpty()) }.getOrNull() ?: return
        val hora = intent?.getIntExtra("hora", 12) ?: 12
        val minuto = intent?.getIntExtra("minuto", 0) ?: 0
        val horaFin = intent?.getIntExtra("horaFin", -1)?.takeIf { it >= 0 }
        val minutoFin = intent?.getIntExtra("minutoFin", -1)?.takeIf { it >= 0 }
        val id = (intent?.getIntExtra("id", 0) ?: 0).coerceIn(0, 5)
        val slot = MealReminderSlot(
            id = id,
            orden = id,
            tipoComida = tipo,
            etiqueta = intent?.getStringExtra("etiqueta") ?: tipo.label,
            hora = hora,
            minuto = minuto,
            horaFin = if (horaFin != null && minutoFin != null) horaFin else null,
            minutoFin = if (horaFin != null && minutoFin != null) minutoFin else null,
            activo = true,
        )
        ReminderScheduler.showMealReminder(appContext, slot)
        ReminderScheduler.scheduleNextMeal(appContext, slot)
    }
}

/** Tras reiniciar el teléfono, reprograma recordatorio diario y resumen semanal si estaban activos. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleFromPrefs(context.applicationContext)
            ReminderScheduler.rescheduleWeeklyFromPrefs(context.applicationContext)
            ReminderScheduler.rescheduleMealRemindersFromPrefs(context.applicationContext)
        }
    }
}
