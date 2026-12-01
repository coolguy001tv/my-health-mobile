package com.coolguy.health

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.coolguy.health.data.HealthStore
import com.coolguy.health.reminder.ReminderScheduler
import com.coolguy.health.ui.HealthApp
import com.coolguy.health.ui.theme.HealthTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthTheme {
                HealthApp()
            }
        }
        requestNotificationPermissionOnce()
        ReminderScheduler.scheduleNext(this)
    }

    // Android 13+: ask once on first launch; a denial is final until the user changes system settings.
    private fun requestNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < 33) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        lifecycleScope.launch {
            val store = HealthStore(this@MainActivity)
            if (store.data.first().settings.notificationAsked) return@launch
            store.update { it.copy(settings = it.settings.copy(notificationAsked = true)) }
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
