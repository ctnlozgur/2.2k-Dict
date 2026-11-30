package com.lexilock.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.lexilock.app.data.WordRepository
import com.lexilock.app.service.ScreenMonitorService
import com.lexilock.app.ui.MainScreen
import com.lexilock.app.ui.theme.DictionaryTheme
import com.lexilock.app.widget.WidgetUpdater
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startMonitorService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = WordRepository(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (repository.isServiceEnabled()) {
            startMonitorService()
        }

        setContent {
            DictionaryTheme {
                MainScreen(
                    repository = repository,
                    onToggleService = { enabled ->
                        if (enabled) startMonitorService()
                        else stopService(Intent(this, ScreenMonitorService::class.java))
                    },
                    onSimulateNextWord = {
                        val next = repository.advanceToNextWord()
                        lifecycleScope.launch {
                            WidgetUpdater.updateAllWidgets(this@MainActivity)
                        }
                        next
                    }
                )
            }
        }
    }

    private fun startMonitorService() {
        ContextCompat.startForegroundService(
            this,
            Intent(this, ScreenMonitorService::class.java)
        )
    }
}
