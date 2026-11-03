package com.astraj.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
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

    override fun onCreate(savedInstanceState: Bundle?) {
        val processStart = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            android.os.Process.getStartElapsedRealtime()
        } else {
            android.os.SystemClock.elapsedRealtime()
        }
        val onCreateElapsed = android.os.SystemClock.elapsedRealtime() - processStart
        val startupMsg = "onCreate start: ${onCreateElapsed}ms from process start"
        android.util.Log.i("STARTUP", startupMsg)
        com.astraj.launcher.diagnostic.DiagLog.log(applicationContext, "[STARTUP] $startupMsg")

        super.onCreate(savedInstanceState)
        hideSystemBars()

        com.astraj.launcher.service.MediaControlBridge.init(applicationContext)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT), 101)
            }
        }

        val repository = AppRepositoryImpl(applicationContext)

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

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (viewModel.editingSlot.value != null) {
                    viewModel.closeSlotEditor()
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
                val fullyDrawnElapsed = android.os.SystemClock.elapsedRealtime() - processStart
                val fullyDrawnMsg = "First composition complete (fully drawn): ${fullyDrawnElapsed}ms from process start"
                android.util.Log.i("STARTUP", fullyDrawnMsg)
                com.astraj.launcher.diagnostic.DiagLog.log(applicationContext, "[STARTUP] $fullyDrawnMsg")
                try {
                    reportFullyDrawn()
                } catch (e: Exception) {
                    // ignore
                }
            }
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

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
