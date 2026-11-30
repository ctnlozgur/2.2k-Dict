package com.lexilock.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lexilock.app.MainActivity
import com.lexilock.app.R
import com.lexilock.app.data.WordRepository
import com.lexilock.app.model.WordFormat
import com.lexilock.app.model.WordItem
import com.lexilock.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ScreenMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: WordRepository

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF, Intent.ACTION_USER_PRESENT -> {
                    val nextWord = repository.advanceToNextWord()
                    updateLockScreenNotification(nextWord)
                    serviceScope.launch {
                        WidgetUpdater.updateAllWidgets(context)
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = WordRepository(this)
        createNotificationChannel()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }

        val current = repository.getCurrentWord()
        startForeground(NOTIFICATION_ID, buildNotification(current))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_NEXT_WORD) {
            val next = repository.advanceToNextWord()
            updateLockScreenNotification(next)
            serviceScope.launch {
                WidgetUpdater.updateAllWidgets(this@ScreenMonitorService)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterReceiver(screenReceiver)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Dictionary Kelime Kartı",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Ekran her açılıp kapandığında yeni İngilizce kelime gösterir"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun updateLockScreenNotification(word: WordItem) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(word))
    }

    private fun buildNotification(item: WordItem): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val nextWordIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ScreenMonitorService::class.java).apply { action = ACTION_NEXT_WORD },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = "[${item.level}]  " + WordFormat.headline(item) + "    •  👁 ${item.seenCount}x"
        val pronounce = "🔊 \"${item.readTr}\"  ·  ${item.ipa}"
        val body = pronounce + "\n" +
            "🔊 EN: \"${item.readEn}\"" + "\n\n" +
            "\"${item.exampleEn}\"" + "\n" +
            item.exampleTr

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_dictionary)
            .setContentTitle(title)
            .setContentText(pronounce)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .addAction(android.R.drawable.ic_media_next, "Sonraki Kelime", nextWordIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "lexilock_lockscreen_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_NEXT_WORD = "com.lexilock.app.ACTION_NEXT_WORD"
    }
}
