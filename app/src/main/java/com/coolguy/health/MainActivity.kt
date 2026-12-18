package com.coolguy.health

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.coolguy.health.data.HealthStore
import com.coolguy.health.reminder.MicroBreakNotifier
import com.coolguy.health.reminder.ReminderScheduler
import com.coolguy.health.ui.AppScreen
import com.coolguy.health.ui.GuideNavState
import com.coolguy.health.ui.HealthApp
import com.coolguy.health.ui.theme.HealthTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var navState by mutableStateOf(GuideNavState())

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreScreen(savedInstanceState)
        if (consumeGuideRequest(intent)) {
            navState = navState.openGuide()
        }
        enableEdgeToEdge()
        setContent {
            HealthTheme {
                HealthApp(
                    navState = navState,
                    onOpenGuide = { navState = navState.openGuide() },
                    onBack = { navState = navState.back() },
                )
            }
        }
        requestNotificationPermissionOnce()
        ReminderScheduler.scheduleNext(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        when {
            consumeGuideRequest(intent) -> navState = navState.openGuide()
            intent.action == Intent.ACTION_MAIN -> navState = navState.openHome()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SCREEN, navState.screen.name)
    }

    private fun restoreScreen(savedInstanceState: Bundle?) {
        val saved = savedInstanceState?.getString(KEY_SCREEN) ?: return
        val screen = AppScreen.entries.firstOrNull { it.name == saved } ?: return
        navState = navState.copy(screen = screen)
    }

    private fun consumeGuideRequest(intent: Intent?): Boolean {
        if (intent?.action != MicroBreakNotifier.ACTION_OPEN_GUIDE) return false
        // Consume the action so a configuration change or a later launch from recents
        // does not unexpectedly reopen the guide after the user has navigated away.
        intent.action = null
        setIntent(intent)
        return true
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

    private companion object {
        const val KEY_SCREEN = "health_screen"
    }
}
