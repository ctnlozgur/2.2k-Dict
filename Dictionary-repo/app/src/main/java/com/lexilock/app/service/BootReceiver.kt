package com.lexilock.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.lexilock.app.data.WordRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val repo = WordRepository(context)
            if (repo.isServiceEnabled()) {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, ScreenMonitorService::class.java)
                )
            }
        }
    }
}
