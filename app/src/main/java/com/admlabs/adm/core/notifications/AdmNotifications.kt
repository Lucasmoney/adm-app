package com.admlabs.adm.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.admlabs.adm.AdmApplication
import com.admlabs.adm.MainActivity
import com.admlabs.adm.core.domain.AdmPersonality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.TimeUnit

const val ADM_CHANNEL_ID = "adm_quest_reminders"
const val ACTION_COMPLETE_QUEST = "com.admlabs.adm.ACTION_COMPLETE_QUEST"
const val ACTION_SNOOZE_QUEST = "com.admlabs.adm.ACTION_SNOOZE_QUEST"
const val EXTRA_QUEST_ID = "extra_quest_id"

object AdmNotificationHelper {
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ADM_CHANNEL_ID,
                "Cobranças e Quests do ADM",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Lembretes proativos e cobranças do assistente ADM"
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun showQuestReminder(context: Context, questId: Long, questTitle: String, nudgeAttempt: Int) {
        ensureChannel(context)
        val body = AdmPersonality.nextLine(AdmPersonality.overdueContextForAttempts(nudgeAttempt))
        val openIntent = PendingIntent.getActivity(
            context, questId.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val completeIntent = PendingIntent.getBroadcast(
            context, (questId * 10 + 1).toInt(),
            Intent(context, QuestActionReceiver::class.java).apply {
                action = ACTION_COMPLETE_QUEST
                putExtra(EXTRA_QUEST_ID, questId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context, (questId * 10 + 2).toInt(),
            Intent(context, QuestActionReceiver::class.java).apply {
                action = ACTION_SNOOZE_QUEST
                putExtra(EXTRA_QUEST_ID, questId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, ADM_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("ADM • $questTitle")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Concluir Quest", completeIntent)
            .addAction(0, "Adiar 15 min", snoozeIntent)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(questId.toInt(), notif) }
    }

    fun schedulePeriodicAudit(context: Context) {
        val request = PeriodicWorkRequestBuilder<OverdueCheckWorker>(2, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "adm_overdue_audit",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

class OverdueCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? AdmApplication ?: return Result.success()
        val repo = app.container.repository
        val player = repo.playerFlow.first()
        if (player?.notificationsEnabled == false) return Result.success()
        val pending = repo.questsFlow.first().firstOrNull { !it.isCompleted } ?: return Result.success()
        AdmNotificationHelper.showQuestReminder(
            applicationContext,
            pending.id,
            pending.title,
            (pending.nudgeAttempts + 1).coerceAtMost(5)
        )
        return Result.success()
    }
}

class QuestActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val questId = intent.getLongExtra(EXTRA_QUEST_ID, -1L)
        if (questId <= 0L) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(questId.toInt())

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? AdmApplication ?: return@launch
                val repo = app.container.repository
                val quest = repo.questsFlow.first().firstOrNull { it.id == questId } ?: return@launch
                if (intent.action == ACTION_COMPLETE_QUEST && !quest.isCompleted) {
                    repo.toggleQuestCompletion(quest)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Native Android Text-to-Speech voice engine for ADM (zero external API cost).
 */
class AdmVoiceSpeaker(context: Context) {
    private var ready = false
    private val tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
        }
    }

    fun speak(text: String) {
        if (!ready) return
        tts.language = Locale("pt", "BR")
        tts.setSpeechRate(1.06f)
        tts.speak(text.replace(Regex("[\\p{So}\\p{Cn}]"), ""), TextToSpeech.QUEUE_FLUSH, null, "adm_tts")
    }

    fun shutdown() = runCatching { tts.shutdown() }
}
