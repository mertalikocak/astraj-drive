package com.astraj.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.astraj.launcher.platform.AppRepositoryImpl
import com.astraj.launcher.ui.main.MainScreen
import com.astraj.launcher.ui.main.MainViewModel
import com.astraj.launcher.ui.theme.AstraJLauncherTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    private val screenOnReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON && ::viewModel.isInitialized) {
                viewModel.resetDisplayModeToAuto(context.applicationContext)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT), 101)
            }
        }

        val repository = AppRepositoryImpl(applicationContext)

        // GPS'i sıcak tut ve başlangıç durumunu senkron hesapla
        com.astraj.launcher.service.SpeedProvider.init(applicationContext)
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            com.astraj.launcher.service.SpeedProvider.startListening(applicationContext)
        }

        // Initialize and start background Topway Bluetooth Logcat Service
        com.astraj.launcher.service.TopwayBtLogcatWatcher.start(applicationContext)
        try {
            startService(android.content.Intent(this, com.astraj.launcher.service.TopwayBtLogcatService::class.java))
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "Could not start TopwayBtLogcatService", e)
        }

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository) as T
            }
        }

        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
        viewModel.resetDisplayModeToAutoOnLaunch(applicationContext)

        ContextCompat.registerReceiver(
            this,
            screenOnReceiver,
            IntentFilter(Intent.ACTION_SCREEN_ON),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (viewModel.editingSlot.value != null) {
                    viewModel.closeSlotEditor()
                } else if (viewModel.isCenterSelectorVisible.value) {
                    viewModel.closeCenterSelector()
                } else if (viewModel.isThemeSettingsVisible.value) {
                    viewModel.closeThemeSettings()
                } else if (viewModel.isAppDrawerVisible.value) {
                    viewModel.closeAppDrawer()
                }
            }
        })

        setContent {
            AstraJLauncherTheme {
                MainScreen(viewModel = viewModel)
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                try {
                    reportFullyDrawn()
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::viewModel.isInitialized) {
            viewModel.returnToHome()
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        viewModel.refreshApps()
        com.astraj.launcher.service.MediaHub.checkNotificationAccess(this)
        com.astraj.launcher.service.TopwayBtLogcatWatcher.start(applicationContext)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(screenOnReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
