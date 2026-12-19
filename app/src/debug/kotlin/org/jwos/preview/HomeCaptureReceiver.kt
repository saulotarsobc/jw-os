package org.jwos.preview

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.notification.Condition
import android.util.Log

/** Alterna apenas a regra do JW OS durante a captura, sem depender do cabo para voltar. */
class HomeCaptureReceiver : BroadcastReceiver() {
    private companion object {
        var capturing = false
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT < 35 || capturing || intent.action != "org.jwos.preview.CAPTURE") return
        val mode = MeetingMode(context)
        if (!mode.permitted) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val active = mode.active()
        if (!active && manager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return
        val rule = manager.automaticZenRules.entries.firstOrNull {
            it.value.conditionId.toString() == "condition://${context.packageName}/meeting"
        }
        val prefs = context.getSharedPreferences("meeting", Context.MODE_PRIVATE)
        val end = prefs.getLong("deadline", 0)
        if (active && (rule == null || end in 1..(System.currentTimeMillis() + 15000))) return

        fun signal(state: Int) {
            val entry = checkNotNull(rule)
            manager.setAutomaticZenRuleState(entry.key, Condition(entry.value.conditionId,
                "Reunião", state, Condition.SOURCE_USER_ACTION))
        }

        capturing = true
        val pending = goAsync()
        val handler = Handler(Looper.getMainLooper())
        val restore = Runnable {
            try {
                if (active) {
                    if (prefs.getLong("deadline", 0) == end && (end == 0L || end > System.currentTimeMillis())) {
                        signal(Condition.STATE_TRUE)
                    }
                } else {
                    mode.stop()
                }
            } catch (e: Exception) {
                Log.e("JW OS", "Falha ao restaurar o modo após a captura", e)
            } finally {
                capturing = false
                pending.finish()
            }
        }
        try {
            if (active) signal(Condition.STATE_FALSE) else mode.start(60)
            handler.postDelayed(restore, 7000)
        } catch (e: Exception) {
            Log.e("JW OS", "Falha ao preparar captura", e)
            restore.run()
        }
    }
}
