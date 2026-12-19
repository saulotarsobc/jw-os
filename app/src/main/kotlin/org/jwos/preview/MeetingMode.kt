package org.jwos.preview

import android.annotation.TargetApi
import android.app.AlarmManager
import android.app.AutomaticZenRule
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.service.notification.Condition
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

/** A regra é independente do Não Perturbe manual e das regras dos outros apps. */
@TargetApi(35)
internal class MeetingMode(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)!!
    private val alarms = context.getSystemService(AlarmManager::class.java)!!
    private val prefs = context.getSharedPreferences("meeting", Context.MODE_PRIVATE)
    private val uri = Uri.parse("condition://${context.packageName}/meeting")
    val permitted get() = manager.isNotificationPolicyAccessGranted
    private val deadline get() = prefs.getLong("deadline", 0L)
    private val ruleId get() = manager.automaticZenRules.entries.firstOrNull { it.value.conditionId == uri }?.key
    private val alarm get() = PendingIntent.getBroadcast(context, 1,
        Intent(context, MeetingEndReceiver::class.java), PendingIntent.FLAG_IMMUTABLE)

    private fun signal(id: String, active: Boolean, source: Int) {
        val state = if (active) Condition.STATE_TRUE else Condition.STATE_FALSE
        manager.setAutomaticZenRuleState(id, Condition(uri, "Reunião", state, source))
    }

    fun active(): Boolean {
        if (!permitted) return false
        val id = ruleId ?: return false
        return manager.getAutomaticZenRuleState(id) == Condition.STATE_TRUE
    }

    fun status(): Pair<Boolean, String> {
        if (!permitted) return false to "Configurar Não perturbe"
        expire()
        if (!active()) return false to "Ativar Não perturbe"
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(deadline))
        return true to if (deadline > 0) "Não perturbe até $time" else "Não perturbe ativo"
    }

    fun start(minutes: Int) {
        val id = ruleId ?: checkNotNull(manager.addAutomaticZenRule(
            AutomaticZenRule.Builder("Reunião · JW OS", uri)
                .setConfigurationActivity(ComponentName(context, MainActivity::class.java))
                .setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                .setEnabled(true)
                .setManualInvocationAllowed(true)
                .build()
        ))
        check(manager.getAutomaticZenRule(id)?.isEnabled == true) {
            "Habilite a regra Reunião do JW OS nos ajustes do Android."
        }
        val end = System.currentTimeMillis() + minutes * 60_000L
        prefs.edit().putLong("deadline", end).apply()
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end, alarm)
        signal(id, true, Condition.SOURCE_USER_ACTION)
    }

    fun stop(source: Int = Condition.SOURCE_USER_ACTION) {
        ruleId?.let { signal(it, false, source) }
        alarms.cancel(alarm)
        prefs.edit().remove("deadline").apply()
    }

    fun expire() {
        if (deadline in 1..System.currentTimeMillis() && permitted) stop(Condition.SOURCE_SCHEDULE)
    }
}

class MeetingEndReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= 35) {
            runCatching { MeetingMode(context).expire() }
                .onFailure { Log.w("JW OS", "Falha ao encerrar a reunião", it) }
        }
    }
}
