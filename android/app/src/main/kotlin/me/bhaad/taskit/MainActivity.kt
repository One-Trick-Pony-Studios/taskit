package me.bhaad.taskit

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bhaad.taskit.ui.screens.HomeScreen
import me.bhaad.taskit.ui.screens.OnboardingScreen
import me.bhaad.taskit.ui.theme.TaskItTheme

class MainActivity : ComponentActivity() {
    private var showOnboarding by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            showOnboarding = savedInstanceState.getBoolean(KEY_SHOW_ONBOARDING, false)
        }

        val isShareOrProcessLaunch = handleIntent(intent)
        if (isShareOrProcessLaunch) {
            return
        }

        enableEdgeToEdge()
        if (savedInstanceState == null) {
            checkFirstRun()
        }

        setContent {
            TaskItTheme {
                if (showOnboarding) {
                    BackHandler {
                        showOnboarding = false
                    }
                    OnboardingScreen(
                        onRequestAddTile = { onResult -> requestAddTileService(onResult) },
                        onExit = { showOnboarding = false }
                    )
                } else {
                    HomeScreen(
                        onCreateFromText = { text ->
                            val (title, startTime, endTime) = CalendarHelper.parseTextForEventDetails(text)
                            Log.i("TaskItParser", "Processed -> Title: '$title', Start: $startTime")
                            redirectToCalendar(title, startTime, endTime, text, finishAfter = false)
                        },
                        onRequestAddTile = { onResult -> requestAddTileService(onResult) },
                        onOpenOnboarding = { showOnboarding = true }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SHOW_ONBOARDING, showOnboarding)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent): Boolean {
        val action = intent.action
        val type = intent.type
        val textToProcess = when {
            Intent.ACTION_PROCESS_TEXT == action && type == "text/plain" -> {
                intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT).also {
                    Log.d(TAG, "Received 'Create Task' text: $it")
                }
            }
            Intent.ACTION_SEND == action && type == "text/plain" -> {
                intent.getStringExtra(Intent.EXTRA_TEXT).also {
                    Log.d(TAG, "Received 'Share' text: $it")
                }
            }
            else -> null
        }

        if (!textToProcess.isNullOrBlank()) {
            Log.d(TAG, "Scheduling redirect for text: $textToProcess")
            val (title, startTime, endTime) = CalendarHelper.parseTextForEventDetails(textToProcess)
            window.decorView.post {
                redirectToCalendar(title, startTime, endTime, textToProcess, finishAfter = true)
            }
            return true
        }
        return false
    }

    private fun checkFirstRun() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasSeenOnboarding = prefs.getBoolean(KEY_HAS_SEEN_ONBOARDING, false)
        if (!hasSeenOnboarding) {
            prefs.edit().putBoolean(KEY_HAS_SEEN_ONBOARDING, true).apply()
            showOnboarding = true
        }
    }

    private fun redirectToCalendar(
        title: String?,
        startTime: Long? = null,
        endTime: Long? = null,
        fullText: String? = null,
        finishAfter: Boolean = true
    ) {
        if (title.isNullOrBlank()) {
            Log.w(TAG, "Title is null or blank, skipping redirect")
            return
        }

        val success = CalendarHelper.dispatchCalendarIntent(
            this,
            title,
            startTime,
            endTime,
            fullText ?: title
        )
        if (!success) {
            Toast.makeText(this, getString(R.string.calendar_launch_failed), Toast.LENGTH_LONG).show()
        }
        if (finishAfter) {
            finish()
        }
    }

    private fun requestAddTileService(onResult: (Int) -> Unit = {}) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(Context.STATUS_BAR_SERVICE) as StatusBarManager
            val componentName = ComponentName(this, TaskitTileService::class.java)
            statusBarManager.requestAddTileService(
                componentName,
                "TaskIt",
                Icon.createWithResource(this, R.mipmap.ic_launcher),
                mainExecutor
            ) { statusCode ->
                Log.d("TaskItTile", "Tile addition request status code: $statusCode")
                onResult(statusCode)
            }
        }
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val PREFS_NAME = "taskit_prefs"
        private const val KEY_HAS_SEEN_ONBOARDING = "hasSeenOnboarding"
        private const val KEY_SHOW_ONBOARDING = "showOnboarding"
    }
}
