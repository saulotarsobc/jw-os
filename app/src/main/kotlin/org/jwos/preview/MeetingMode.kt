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
import android.service.notification.ZenPolicy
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

    data class Status(val active: Boolean, val until: String? = null)

    fun status(): Status? {
        if (!permitted) return null
        expire()
        if (!active()) return Status(false)
        val time = deadline.takeIf { it > 0 }?.let {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it))
        }
        return Status(true, time)
    }

    // A API pública não oferece um construtor de cópia de ZenPolicy.
    // Preserve as exceções de som e os demais efeitos da regra já configurada.
    private fun withoutStatusIcons(policy: ZenPolicy?): ZenPolicy {
        val builder = ZenPolicy.Builder().showStatusBarIcons(false)
        if (policy != null) {
            fun copy(value: Int, set: (Boolean) -> ZenPolicy.Builder) {
                if (value != ZenPolicy.STATE_UNSET) set(value == ZenPolicy.STATE_ALLOW)
            }
            copy(policy.priorityCategoryAlarms, builder::allowAlarms)
            copy(policy.priorityCategoryMedia, builder::allowMedia)
            copy(policy.priorityCategorySystem, builder::allowSystem)
            copy(policy.priorityCategoryReminders, builder::allowReminders)
            copy(policy.priorityCategoryEvents, builder::allowEvents)
            copy(policy.priorityCategoryRepeatCallers, builder::allowRepeatCallers)
            copy(policy.priorityChannelsAllowed, builder::allowPriorityChannels)
            builder.allowCalls(policy.priorityCallSenders)
            builder.allowMessages(policy.priorityMessageSenders)
            builder.allowConversations(policy.priorityConversationSenders)
            copy(policy.visualEffectAmbient, builder::showInAmbientDisplay)
            copy(policy.visualEffectBadge, builder::showBadges)
            copy(policy.visualEffectFullScreenIntent, builder::showFullScreenIntent)
            copy(policy.visualEffectLights, builder::showLights)
            copy(policy.visualEffectNotificationList, builder::showInNotificationList)
            copy(policy.visualEffectPeek, builder::showPeeking)
        }
        return builder.build()
    }

    fun start(minutes: Int) {
        val existing = ruleId
        val id = existing ?: checkNotNull(manager.addAutomaticZenRule(
            AutomaticZenRule.Builder("Reunião · JW OS", uri)
                .setConfigurationActivity(ComponentName(context, MainActivity::class.java))
                .setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                .setZenPolicy(withoutStatusIcons(null))
                .setEnabled(true)
                .setManualInvocationAllowed(true)
                .build()
        ))
        val rule = manager.getAutomaticZenRule(id)
        check(rule != null && rule.isEnabled) {
            "Habilite a regra Reunião do JW OS nos ajustes do Android."
        }
        if (existing != null && rule.interruptionFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY &&
            rule.zenPolicy?.visualEffectStatusBar != ZenPolicy.STATE_DISALLOW) {
            rule.zenPolicy = withoutStatusIcons(rule.zenPolicy)
            check(manager.updateAutomaticZenRule(id, rule))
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
